package com.example.demo;

import io.restassured.RestAssured;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.when;
import static org.hamcrest.Matchers.containsString;

public class GreetingControllerIT {

    @Test
    public void greetShouldReturnHelloMessage() {
        when().get("/greet/world").then().statusCode(200).body(containsString("hello world"));
    }

    @Test
    public void currentTimeShouldReturnFormattedTime() {
        when().get("/current-time").then().statusCode(200);
    }

    @Test
    @Tag("WARN")
    public void thisTestIsExpectedToFail() {
        when().get("/non-existent-endpoint").then().statusCode(200);
    }
}
