package com.sujalwarke.stqa.pages;

import com.sujalwarke.stqa.utils.WaitUtils;
import java.net.URI;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class ItemDetailPage {

    private final WebDriver driver;

    private static final By DETAIL_HEADING = By.cssSelector("#content h3, #content h2");

    public ItemDetailPage(WebDriver driver) {
        this.driver = driver;
    }

    public String getHeading() {
        return WaitUtils.waitForVisible(driver, DETAIL_HEADING).getText().trim();
    }

    public String getPageTitle() {
        return driver.getTitle();
    }

    /** Path only - assertions stay stable across environments. */
    public String getCurrentPath() {
        return URI.create(driver.getCurrentUrl()).getPath();
    }
}
