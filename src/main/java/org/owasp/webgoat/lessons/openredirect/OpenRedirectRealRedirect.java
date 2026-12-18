/*
 * SPDX-FileCopyrightText: Copyright © 2025 WebGoat authors
 * SPDX-License-Identifier: GPL-2.0-or-later
 */
package org.owasp.webgoat.lessons.openredirect;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.view.RedirectView;

/**
 * Provides an allowlisted 302 redirect for the secure-development lab, separate from assignment scoring.
 */
@Controller
public class OpenRedirectRealRedirect {

  @GetMapping("/OpenRedirect/realRedirect")
  public ModelAndView real(@RequestParam("url") String url) {
    // Return server-controlled values; never concatenate an untrusted redirect destination.
    RedirectView redirect = new RedirectView("/welcome.mvc", true, true, false);
    if ("https://example.com".equals(url)) {
      redirect.setUrl("https://example.com");
    }
    return new ModelAndView(redirect);
  }
}
