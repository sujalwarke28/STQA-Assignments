package com.sujalwarke.stqa.pages;

import com.sujalwarke.stqa.utils.WaitUtils;
import java.util.List;
import java.util.stream.Collectors;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class CatalogPage {

    private final WebDriver driver;

    private static final By PAGE_HEADING = By.cssSelector("h1.heading");
    private static final By ITEM_LIST    = By.cssSelector("#content ul li a");

    public CatalogPage(WebDriver driver) {
        this.driver = driver;
    }

    public String getHeading() {
        return WaitUtils.waitForVisible(driver, PAGE_HEADING).getText().trim();
    }

    public int getItemCount() {
        WaitUtils.waitForVisible(driver, ITEM_LIST);
        return driver.findElements(ITEM_LIST).size();
    }

    public List<String> getItemNames() {
        WaitUtils.waitForVisible(driver, ITEM_LIST);
        return driver.findElements(ITEM_LIST).stream()
                     .map(WebElement::getText)
                     .map(String::trim)
                     .collect(Collectors.toList());
    }

    /**
     * Returns the next page object, so the navigation is visible in the
     * type system rather than only in a comment.
     */
    public ItemDetailPage openItem(String itemName) {
        List<WebElement> items = driver.findElements(ITEM_LIST);
        for (WebElement item : items) {
            if (item.getText().trim().equalsIgnoreCase(itemName)) {
                item.click();
                return new ItemDetailPage(driver);
            }
        }
        throw new IllegalArgumentException(
            "No catalogue item named '" + itemName + "'. Available items: "
            + getItemNames());
    }
}
