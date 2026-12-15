package com.sujalwarke.stqa.utils;

import com.sujalwarke.stqa.core.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Explicit waits only. No implicit wait is configured anywhere in this
 * framework: mixing the two produces compounded, unpredictable timeouts.
 */
public final class WaitUtils {

    private WaitUtils() { }

    private static WebDriverWait waiter(WebDriver driver) {
        return new WebDriverWait(driver, ConfigReader.waitTimeout());
    }

    public static WebElement waitForVisible(WebDriver driver, By locator) {
        return waiter(driver)
            .until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public static WebElement waitForClickable(WebDriver driver, By locator) {
        return waiter(driver)
            .until(ExpectedConditions.elementToBeClickable(locator));
    }

    public static boolean waitForTextIn(WebDriver driver, By locator, String text) {
        return waiter(driver)
            .until(ExpectedConditions.textToBePresentInElementLocated(locator, text));
    }
}
