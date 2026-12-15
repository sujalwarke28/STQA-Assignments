package com.sujalwarke.stqa.tests;

import com.sujalwarke.stqa.core.BaseTest;
import com.sujalwarke.stqa.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class LoginTest extends BaseTest {

    @Test(groups = { "smoke", "ui" })
    public void validCredentialsShowSuccessMessage() {
        String message = new LoginPage(driver)
            .loginAs("tomsmith", "SuperSecretPassword!")
            .getFlashMessage();

        Assert.assertTrue(
            message.contains("You logged into a secure area"),
            "Expected the success message after valid login, but found: " + message
        );
    }
}
