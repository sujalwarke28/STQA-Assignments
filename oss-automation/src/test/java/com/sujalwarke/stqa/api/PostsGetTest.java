package com.sujalwarke.stqa.api;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.lessThan;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;

import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class PostsGetTest {

    private RequestSpecification spec;

    @BeforeClass(alwaysRun = true)
    public void setUpSpec() {
        RestAssured.baseURI = System.getProperty(
            "api.base.url", "https://jsonplaceholder.typicode.com");

        spec = new RequestSpecBuilder()
                .setBaseUri(RestAssured.baseURI)
                .setAccept(ContentType.JSON)
                .build();
    }

    @Test(groups = { "api", "smoke" })
    public void getSinglePostReturnsDocumentedContract() {
        given()
            .spec(spec)
        .when()
            .get("/posts/1")
        .then()
            .statusCode(200)
            .contentType(ContentType.JSON)
            .body("id",     equalTo(1))
            .body("userId", equalTo(1))
            .body("title",  notNullValue())
            .body("title",  instanceOf(String.class))
            .body("title",  not(equalTo("")))
            .body("body",   notNullValue())
            .time(lessThan(3000L));
    }

    @Test(groups = { "api" })
    public void getAllPostsReturnsOneHundredItems() {
        given()
            .spec(spec)
        .when()
            .get("/posts")
        .then()
            .statusCode(200)
            .contentType(ContentType.JSON)
            .body("$",      hasSize(100))
            .body("[0].id", equalTo(1))
            // against an array, a bare field name yields that field from
            // every element - one assertion covers all 100 records
            .body("userId", everyItem(greaterThan(0)));
    }
}
