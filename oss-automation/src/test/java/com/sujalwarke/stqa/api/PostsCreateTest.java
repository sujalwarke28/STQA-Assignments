package com.sujalwarke.stqa.api;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.notNullValue;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import java.util.HashMap;
import java.util.Map;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class PostsCreateTest {

    @BeforeClass(alwaysRun = true)
    public void setUp() {
        RestAssured.baseURI = System.getProperty(
            "api.base.url", "https://jsonplaceholder.typicode.com");
    }

    @Test(groups = { "api" })
    public void createPostReturnsCreatedWithEchoedFields() {

        // A Map serialised by Jackson, not a hand-written JSON string:
        // a concatenated string is easy to break and the compiler cannot help.
        Map<String, Object> payload = new HashMap<>();
        payload.put("title",  "STQA Day 20 practice post");
        payload.put("body",   "Created by an automated REST Assured test.");
        payload.put("userId", 1);

        given()
            .contentType(ContentType.JSON)
            .body(payload)
        .when()
            .post("/posts")
        .then()
            .statusCode(201)
            .contentType(ContentType.JSON)
            .body("title",  equalTo("STQA Day 20 practice post"))
            .body("userId", equalTo(1))
            // id is server-generated: assert the contract, not the value
            .body("id",     notNullValue())
            .body("id",     instanceOf(Integer.class));
    }
}
