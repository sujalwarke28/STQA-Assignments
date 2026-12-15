package com.sujalwarke.stqa.pages;

import com.sujalwarke.stqa.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/**
 * Page object for the login page.
 *
 * Contains locators and actions only - no assertions. The test decides
 * what is correct; a page object that asserts can only serve tests that
 * want that exact verdict.
 */
public class LoginPage {

    private final WebDriver driver;

    private static final By USERNAME_FIELD = By.id("username");
    private static final By PASSWORD_FIELD = By.id("password");
    private static final By SUBMIT_BUTTON  = By.cssSelector("button[type='submit']");
    private static final By FLASH_MESSAGE  = By.id("flash");

    public LoginPage(WebDriver driver) {
        this.driver = driver;
    }

    public LoginPage loginAs(String username, String password) {
        WebElement user = WaitUtils.waitForVisible(driver, USERNAME_FIELD);
        user.clear();
        user.sendKeys(username);

        WebElement pass = driver.findElement(PASSWORD_FIELD);
        pass.clear();
        pass.sendKeys(password);

        WaitUtils.waitForClickable(driver, SUBMIT_BUTTON).click();
        return this;
    }

    public String getFlashMessage() {
        return WaitUtils.waitForVisible(driver, FLASH_MESSAGE).getText().trim();
    }
}
