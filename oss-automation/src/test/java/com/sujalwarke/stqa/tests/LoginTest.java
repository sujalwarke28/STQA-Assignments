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
            // DELIBERATE CONTROLLED FAILURE - Day 28 red-run demonstration only.
            // This branch exists to prove the CI pipeline blocks on a failing
            // test and still uploads its reports. Never merge it.
            message.contains("You have entered the administrator control panel"),
            "Expected the success message after valid login, but found: " + message
        );
    }
}
