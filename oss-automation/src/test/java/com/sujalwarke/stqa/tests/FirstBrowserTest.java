package com.sujalwarke.stqa.tests;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Day 15 - the first browser test.
 *
 * Deliberately standalone: it does not extend BaseTest and it creates its
 * own driver, because Day 15's point is to show the bare mechanics of
 * starting a browser, asserting one documented fact and shutting down
 * cleanly. The framework that removes this duplication arrives on Day 18.
 */
public class FirstBrowserTest {

    private static final String BASE_URL = "https://the-internet.herokuapp.com/";
    private static final String EXPECTED_TITLE = "The Internet";

    @Test(groups = { "smoke", "ui" })
    public void homePageTitleMatchesDocumentedValue() {
        WebDriver driver = new ChromeDriver();
        try {
            driver.get(BASE_URL);

            String actualTitle = driver.getTitle();

            Assert.assertEquals(
                actualTitle,
                EXPECTED_TITLE,
                "Home page title did not match the documented value"
            );
        } finally {
            driver.quit();      // runs even if the assertion fails
        }
    }
}
