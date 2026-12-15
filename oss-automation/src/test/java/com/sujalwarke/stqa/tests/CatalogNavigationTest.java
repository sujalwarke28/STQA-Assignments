package com.sujalwarke.stqa.tests;

import com.sujalwarke.stqa.core.BaseTest;
import com.sujalwarke.stqa.core.ConfigReader;
import com.sujalwarke.stqa.pages.CatalogPage;
import com.sujalwarke.stqa.pages.ItemDetailPage;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

public class CatalogNavigationTest extends BaseTest {

    private static final String DOCUMENTED_CATALOG_HEADING = "Welcome to the-internet";
    private static final String DOCUMENTED_PAGE_TITLE      = "The Internet";

    /** This class works from the catalogue root, not the login path. */
    @BeforeMethod(alwaysRun = true, dependsOnMethods = "setUp")
    public void goToCatalogue() {
        driver.get(ConfigReader.baseUrl() + "/");
    }

    @Test(groups = { "smoke", "ui" })
    public void catalogPageShowsDocumentedHeadingAndTitle() {
        CatalogPage catalog = new CatalogPage(driver);

        SoftAssert soft = new SoftAssert();
        soft.assertEquals(catalog.getHeading(), DOCUMENTED_CATALOG_HEADING,
            "Catalogue heading did not match the documented value");
        soft.assertEquals(driver.getTitle(), DOCUMENTED_PAGE_TITLE,
            "Page title did not match the documented value");
        soft.assertTrue(catalog.getItemCount() > 0,
            "Catalogue listed no items at all");
        soft.assertAll();   // without this, nothing is reported
    }

    @Test(groups = { "ui" })
    public void openingAnItemNavigatesToItsDetailPage() {
        ItemDetailPage detail = new CatalogPage(driver).openItem("Checkboxes");

        Assert.assertEquals(detail.getCurrentPath(), "/checkboxes",
            "Did not navigate to the expected detail path");
        Assert.assertEquals(detail.getHeading(), "Checkboxes",
            "Detail page heading did not match the item that was opened");
    }
}
