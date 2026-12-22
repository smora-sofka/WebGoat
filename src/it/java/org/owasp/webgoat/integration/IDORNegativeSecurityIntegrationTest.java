/*
 * SPDX-FileCopyrightText: Copyright © 2026 WebGoat authors
 * SPDX-License-Identifier: GPL-2.0-or-later
 */
package org.owasp.webgoat.integration;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;

import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** HTTP checks of the lesson identity, ownership, path validation and safe error response. */
class IDORNegativeSecurityIntegrationTest extends IntegrationTest {
  @BeforeEach
  void resetLesson() {
    startLesson("IDOR", true);
  }

  private void authenticateLesson() {
    checkAssignment(webGoatUrlConfig.url("IDOR/login"), Map.of("username", "tom", "password", "cat"), true);
  }

  private io.restassured.response.ValidatableResponse request(String path) {
    return given().cookie("JSESSIONID", getWebGoatCookie()).formParam("url", path)
        .post(webGoatUrlConfig.url("IDOR/profile/alt-path")).then().statusCode(200);
  }

  @Test
  void rejectsUnauthenticatedLessonIdentity() {
    request("WebGoat/IDOR/profile/2342384").body("lessonCompleted", is(false))
        .body("output", not(containsString("2342384")));
  }

  @Test
  void rejectsAnotherUsersProfile() {
    authenticateLesson();
    request("WebGoat/IDOR/profile/2342388").body("lessonCompleted", is(false))
        .body("output", not(containsString("2342388")));
  }

  @Test
  void rejectsInvalidPathStructure() {
    authenticateLesson();
    request("WrongApp/WrongLesson/WrongResource/2342384").body("lessonCompleted", is(false));
  }

  @Test
  void truncatedPathDoesNotExposeException() {
    authenticateLesson();
    request("WebGoat/IDOR/profile").body("lessonCompleted", is(false))
        .body("output", is("an error occurred with your request"))
        .body("output", not(containsString("ArrayIndexOutOfBoundsException")));
  }

  @Test
  void acceptsOwnValidProfile() {
    authenticateLesson();
    request("WebGoat/IDOR/profile/2342384").body("lessonCompleted", is(true))
        .body("output", containsString("2342384"));
  }
}
