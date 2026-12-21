package com.vera.styling.security;

import com.vera.styling.controller.StylingController;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/** Exposes the signed-in account (or {@code null}) to page templates as {@code currentUser}. */
@ControllerAdvice(assignableTypes = {StylingController.class, AuthController.class, RecoveryController.class})
public class CurrentUserAdvice {

    @ModelAttribute("currentUser")
    public VeraUserDetails currentUser(@AuthenticationPrincipal VeraUserDetails user) {
        return user;
    }
}
