package com.asritha.api.client;

import com.asritha.api.config.Config;
import com.asritha.api.config.LoggerConfig;
import io.restassured.RestAssured;
import io.restassured.specification.RequestSpecification;
import org.slf4j.Logger;

public class ApiClient {
    private static final Logger logger = LoggerConfig.getLogger(ApiClient.class);

    public static RequestSpecification getRequest() {
        logger.info("Building request with base URL: {}", Config.BASE_URL);
        return RestAssured.given()
                .baseUri(Config.BASE_URL)
                .header("Content-Type", "application/json");
    }
}


