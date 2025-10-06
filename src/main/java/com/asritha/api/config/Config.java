package com.asritha.api.config;

import io.restassured.RestAssured;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Config {

    private static final Logger logger = LoggerFactory.getLogger(Config.class);

    // Base URL for API
    public static final String BASE_URL = "https://jsonplaceholder.typicode.com";

    // Endpoints
    public static final String POSTS = "/posts";
    public static final String USERS = "/users";

    // Optional: default timeout in milliseconds
    public static final int TIMEOUT = 5000;

    static {
        // Initialize RestAssured global settings
        RestAssured.baseURI = BASE_URL;

        // Optional: default request logging
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();

        logger.info("Config initialized with BASE_URL = {}", BASE_URL);
    }
}
