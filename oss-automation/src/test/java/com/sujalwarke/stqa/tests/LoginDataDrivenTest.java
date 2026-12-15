package com.sujalwarke.stqa.tests;

import com.sujalwarke.stqa.core.BaseTest;
import com.sujalwarke.stqa.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class LoginDataDrivenTest extends BaseTest {

    /**
     * Each row is a distinct partition, not a variation of the same one:
     *   1. valid credentials            - the positive path
     *   2. valid user, wrong password   - most common real failure
     *   3. unknown user                 - a different rejection branch
     *   4. empty input                  - the minimum-input boundary
     */
    @DataProvider(name = "loginScenarios")
    public Object[][] loginScenarios() {
        return new Object[][] {
            { "tomsmith",  "SuperSecretPassword!", "You logged into a secure area" },
            { "tomsmith",  "WrongPassword",        "Your password is invalid!"     },
            { "wronguser", "SuperSecretPassword!", "Your username is invalid!"     },
            { "",          "",                     "Your username is invalid!"     }
        };
    }

    @Test(dataProvider = "loginScenarios", groups = { "ui" })
    public void loginScenarioProducesExpectedMessage(
            String username, String password, String expectedFragment) {

        String actual = new LoginPage(driver)
            .loginAs(username, password)
            .getFlashMessage();

        Assert.assertTrue(
            actual.contains(expectedFragment),
            String.format("For user '%s' expected a message containing '%s' but found '%s'",
                          username, expectedFragment, actual)
        );
    }
}
