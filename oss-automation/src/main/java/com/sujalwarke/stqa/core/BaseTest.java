package com.sujalwarke.stqa.core;

import com.sujalwarke.stqa.utils.ScreenshotUtils;
import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

/**
 * Shared lifecycle for every UI test.
 *
 * @BeforeMethod rather than @BeforeClass: a fresh driver per test keeps
 * tests independent, so a failure cannot leave the next test on an
 * unexpected page.
 */
public abstract class BaseTest {

    protected WebDriver driver;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        driver = DriverFactory.createDriver();
        driver.manage().window().maximize();
        driver.get(ConfigReader.baseUrl() + ConfigReader.get("login.path"));
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        try {
            if (result.getStatus() == ITestResult.FAILURE) {
                // Capture BEFORE quitting: a closed browser cannot be screenshotted
                ScreenshotUtils.capture(driver, result.getName());
            }
        } finally {
            DriverFactory.quitDriver();
        }
    }
}
