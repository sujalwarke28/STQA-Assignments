package com.sujalwarke.stqa.utils;

import com.sujalwarke.stqa.core.ConfigReader;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

/**
 * Captures a screenshot on failure, with sensitive fields masked first.
 *
 * A screenshot is an unfiltered copy of whatever the page was showing.
 * If masking cannot be applied the capture is ABANDONED rather than taken
 * unmasked - losing evidence is preferable to leaking data.
 */
public final class ScreenshotUtils {

    private static final DateTimeFormatter STAMP =
        DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

    private ScreenshotUtils() { }

    public static void capture(WebDriver driver, String testName) {
        if (!Boolean.parseBoolean(ConfigReader.get("screenshot.on.failure"))) {
            return;
        }
        try {
            maskSensitiveElements(driver);

            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Path dir = Paths.get(ConfigReader.get("screenshot.dir"));
            Files.createDirectories(dir);

            String safeName = testName.replaceAll("[^A-Za-z0-9._-]", "_");
            Path target = dir.resolve(
                safeName + "-" + LocalDateTime.now().format(STAMP) + ".png");

            Files.copy(src.toPath(), target);
            System.out.println("Screenshot saved: " + target.toAbsolutePath());

        } catch (Exception e) {
            // Never let evidence capture replace the real failure
            System.err.println("Could not capture screenshot: " + e.getMessage());
        }
    }

    private static void maskSensitiveElements(WebDriver driver) {
        String css =
            "[data-sensitive='true'], input[type='password'], "
          + ".card-number, .cvv, .account-number "
          + "{ filter: blur(8px) !important; }";
        try {
            ((JavascriptExecutor) driver).executeScript(
                "var s=document.createElement('style');"
              + "s.setAttribute('data-test-mask','1');"
              + "s.innerHTML=arguments[0];"
              + "document.head.appendChild(s);", css);
            Thread.sleep(120);
        } catch (Exception e) {
            throw new IllegalStateException("Masking failed; capture aborted", e);
        }
    }
}
