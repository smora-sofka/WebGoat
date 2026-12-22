/*
 * SPDX-FileCopyrightText: Copyright © 2026 WebGoat authors
 * SPDX-License-Identifier: GPL-2.0-or-later
 */
package org.owasp.webgoat.lessons.idor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.owasp.webgoat.container.session.LessonSession;

/** Negative controls for POST /IDOR/profile/alt-path, using the lesson's own identity. */
class IDORNegativeSecurityTest {
  private LessonSession session;
  private IDORViewOwnProfileAltUrl endpoint;

  @BeforeEach
  void setUp() {
    session = new LessonSession();
    session.setValue("idor-authenticated-as", "tom");
    session.setValue("idor-authenticated-user-id", "2342384");
    endpoint = new IDORViewOwnProfileAltUrl(session);
  }

  @Test
  void rejectsUnauthenticatedLessonIdentity() {
    session.setValue("idor-authenticated-as", "anonymous");
    var result = endpoint.completed("WebGoat/IDOR/profile/2342384");
    assertThat(result.assignmentSolved()).isFalse();
    assertThat(result.getFeedback()).isEqualTo("idor.view.own.profile.failure2");
    assertThat(result.getOutput()).isNull();
  }

  @Test
  void rejectsAnotherUsersProfile() {
    var result = endpoint.completed("WebGoat/IDOR/profile/2342388");
    assertThat(result.assignmentSolved()).isFalse();
    assertThat(result.getFeedback()).isEqualTo("idor.view.own.profile.failure1");
    assertThat(result.getOutput()).isNull();
  }

  @Test
  void rejectsInvalidPathStructure() {
    var result = endpoint.completed("WrongApp/WrongLesson/WrongResource/2342384");
    assertThat(result.assignmentSolved()).isFalse();
    assertThat(result.getFeedback()).isEqualTo("idor.view.own.profile.failure1");
    assertThat(result.getOutput()).isNull();
  }

  @Test
  void internalErrorDoesNotExposeDetails() {
    var brokenSession = mock(LessonSession.class);
    when(brokenSession.getValue("idor-authenticated-as"))
        .thenThrow(new IllegalStateException("internal-database-detail-marker"));
    var result = new IDORViewOwnProfileAltUrl(brokenSession).completed("WebGoat/IDOR/profile/2342384");
    assertThat(result.assignmentSolved()).isFalse();
    assertThat(result.getOutput()).isEqualTo("an error occurred with your request");
    assertThat(result.getOutput()).doesNotContain("IllegalStateException", "internal-database-detail-marker");
  }

  @Test
  void acceptsOwnValidProfileAsPositiveControl() {
    var result = endpoint.completed("WebGoat/IDOR/profile/2342384");
    assertThat(result.assignmentSolved()).isTrue();
    assertThat(result.getOutput()).contains("2342384");
  }
}
