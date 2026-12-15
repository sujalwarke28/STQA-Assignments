package com.sujalwarke.stqa.api;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class PostsNegativeTest {

    @BeforeClass(alwaysRun = true)
    public void setUp() {
        RestAssured.baseURI = System.getProperty(
            "api.base.url", "https://jsonplaceholder.typicode.com");
    }

    @Test(groups = { "api", "negative" })
    public void nonExistentPostReturnsNotFoundWithoutLeakingDetail() {

        Response response =
            given()
                .accept(ContentType.JSON)
            .when()
                .get("/posts/99999")
            .then()
                .statusCode(404)
                .extract().response();

        String bodyText = response.asString().toLowerCase();

        Assert.assertFalse(bodyText.contains("exception"),
            "Error body must not expose an exception name");
        Assert.assertFalse(bodyText.contains("sql"),
            "Error body must not expose database detail");
        Assert.assertFalse(bodyText.contains("at com."),
            "Error body must not expose a stack trace");
    }

    @Test(groups = { "api", "boundary" })
    public void idAtTheUpperBoundaryIsValid() {
        given().accept(ContentType.JSON)
        .when().get("/posts/100")
        .then().statusCode(200).body("id", equalTo(100));
    }

    @Test(groups = { "api", "boundary" })
    public void idJustPastTheUpperBoundaryIsNotFound() {
        given().accept(ContentType.JSON)
        .when().get("/posts/101")
        .then().statusCode(404);
    }
}
