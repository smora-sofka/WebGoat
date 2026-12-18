/*
 * SPDX-FileCopyrightText: Copyright © 2025 WebGoat authors
 * SPDX-License-Identifier: GPL-2.0-or-later
 */
package org.owasp.webgoat.lessons.openredirect;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.owasp.webgoat.container.lessons.Category;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.view.RedirectView;

class OpenRedirectLessonMetadataTest {

  private final OpenRedirect lesson = new OpenRedirect();
  private final OpenRedirectSecureController secureController = new OpenRedirectSecureController();
  private final OpenRedirectRealRedirect realRedirect = new OpenRedirectRealRedirect();

  @Test
  void lessonMetadataMatchesRegistration() {
    assertThat(lesson.getDefaultCategory()).isEqualTo(Category.GENERAL);
    assertThat(lesson.getTitle()).isEqualTo("openredirect.title");
  }

  @Test
  void safeRedirectUsesMappedDestinationWhenKnown() {
    ModelAndView response = secureController.safe(3);

    assertThat(response.getViewName()).isEqualTo("redirect:/logout");
  }

  @Test
  void safeRedirectFallsBackToWelcomeWhenUnknownId() {
    ModelAndView response = secureController.safe(99);

    assertThat(response.getViewName()).isEqualTo("redirect:/welcome.mvc");
  }

  @Test
  void realRedirectAllowsExactApprovedDestination() {
    ModelAndView response = realRedirect.real("https://example.com");

    assertThat(((RedirectView) response.getView()).getUrl()).isEqualTo("https://example.com");
  }

  @ParameterizedTest
  @ValueSource(strings = {
    "https://attacker.example",
    "//attacker.example",
    "https://example.com.attacker.example",
    "https://example.com@attacker.example",
    "https://example.com/%0d%0aLocation:https://attacker.example",
    "javascript:alert(1)",
    ""
  })
  void realRedirectFallsBackForUnapprovedDestinations(String url) {
    assertThat(((RedirectView) realRedirect.real(url).getView()).getUrl())
        .isEqualTo("/welcome.mvc");
  }
}
