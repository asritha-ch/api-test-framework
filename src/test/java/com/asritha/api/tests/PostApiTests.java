package com.asritha.api.tests;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.asritha.api.client.ApiClient;
import com.asritha.api.dto.Post;
import com.asritha.api.config.Config;
import com.asritha.api.config.LoggerConfig;
import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import org.slf4j.Logger;

import java.io.File;
import java.util.Arrays;
import java.util.List;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

@Epic("API Testing")
@Feature("Posts API")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class PostApiTests {

    private static final Logger logger = LoggerConfig.getLogger(PostApiTests.class);
    private static List<Post> testPosts;

    @BeforeAll
    static void setup() throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        testPosts = Arrays.asList(mapper.readValue(
                new File("src/test/resources/testdata.json"), Post[].class));
    }

    // ======================
    // GET Tests (3)
    // ======================
    @Test
    @Order(1)
    @Story("GET all posts")
    void getAllPosts() {
        logger.info("GET all posts");
        var response = given()
                .when()
                .get(Config.BASE_URL + "/posts")
                .then()
                .statusCode(200)
                .extract().body().jsonPath().getList("$");
        assertThat(response.size()).isGreaterThan(0);
    }

    @Test
    @Order(2)
    @Story("GET post by ID")
    void getPostById() {
        logger.info("GET post with ID 1");
        var response = given()
                .when()
                .get(Config.BASE_URL + "/posts/1")
                .then()
                .statusCode(200)
                .extract().as(Post.class);
        assertThat(response.getUserId()).isGreaterThan(0);
    }

    @Test
    @Order(3)
    @Story("GET post invalid ID (negative)")
    void getPostInvalidId() {
        logger.info("GET invalid post");
        given()
            .when()
            .get(Config.BASE_URL + "/posts/999999")
            .then()
            .statusCode(404);
    }

    // ======================
    // POST Tests (3)
    // ======================
    @Test
    @Order(4)
    @Story("Create posts from JSON data")
    void createPostsFromJson() {
        for (Post post : testPosts) {
            var response = ApiClient.getRequest()
                    .body(post)
                    .when()
                    .post("/posts")
                    .then()
                    .statusCode(201)
                    .extract().as(Post.class);
            assertThat(response.getTitle()).isEqualTo(post.getTitle());
        }
    }

    @Test
    @Order(5)
    @Story("POST invalid data (negative)")
    void createPostInvalid() {
        var invalidPost = new Post();
        invalidPost.setTitle(""); // missing body & userId
        ApiClient.getRequest()
                .body(invalidPost)
                .when()
                .post("/posts")
                .then()
                .statusCode(201); // JSONPlaceholder returns 201 even for invalid, just example
    }

    @Test
    @Order(6)
    @Story("POST empty body (negative)")
    void createPostEmptyBody() {
        ApiClient.getRequest()
                .body("{}")
                .when()
                .post("/posts")
                .then()
                .statusCode(201); // JSONPlaceholder behavior
    }

    // ======================
    // PUT Tests (3)
    // ======================
    @Test
    @Order(7)
    @Story("Update post by ID")
    void updatePost() {
        Post postToUpdate = testPosts.get(0);
        postToUpdate.setTitle("Updated Title");
        var response = ApiClient.getRequest()
                .body(postToUpdate)
                .when()
                .put("/posts/1")
                .then()
                .statusCode(200)
                .extract().as(Post.class);
        assertThat(response.getTitle()).isEqualTo("Updated Title");
    }

    @Test
    @Order(8)
    @Story("PUT invalid ID (negative)")
    void updateInvalidPost() {
        Post postToUpdate = testPosts.get(0);
        ApiClient.getRequest()
        	.body(postToUpdate)
        	.when()
        	.put("/posts/99999")
        	.then()
        	.statusCode(500);
    }

    @Test
    @Order(9)
    @Story("PUT empty body (negative)")
    void updateEmptyBody() {
        ApiClient.getRequest()
            .body("{}")
        .when()
            .put("/posts/1")
        .then()
            .statusCode(200); // JSONPlaceholder behavior
    }

    // ======================
    // DELETE Tests (3)
    // ======================
    @Test
    @Order(10)
    @Story("DELETE post by ID")
    void deletePost() {
        ApiClient.getRequest()
                .when()
                .delete("/posts/1")
                .then()
                .statusCode(200);
    }

    @Test
    @Order(11)
    @Story("DELETE invalid post ID (negative)")
    void deleteInvalidPost() {
        ApiClient.getRequest()
                .when()
                .delete("/posts/999999")
                .then()
                .statusCode(200);
    }

    @Test
    @Order(12)
    @Story("DELETE without ID (negative)")
    void deleteWithoutId() {
        ApiClient.getRequest()
                .when()
                .delete("/posts/")
                .then()
                .statusCode(404);
    }
}

