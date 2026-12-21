package com.vera.styling.security;

import com.vera.styling.domain.Lang;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Locale;

/**
 * Account recovery: "find my ID" ({@code /find-id}: emails registered under a name, masked) and password reset
 * ({@code /forgot-password} sends a one-time link, {@code /reset-password?token=} sets the new password).
 */
@Controller
public class RecoveryController {

    private final AccountService accountService;
    private final PasswordResetService resetService;
    private final String appBaseUrl;

    /**
     * @param appBaseUrl public URL of this app (e.g. {@code https://vera.example.com}) for links in emails. Set it in
     *                   production: otherwise the link is built from the request's Host header, which a client controls.
     */
    public RecoveryController(AccountService accountService,
                              PasswordResetService resetService,
                              @Value("${vera.app.base-url:}") String appBaseUrl) {
        this.accountService = accountService;
        this.resetService = resetService;
        this.appBaseUrl = appBaseUrl.endsWith("/") ? appBaseUrl.substring(0, appBaseUrl.length() - 1) : appBaseUrl;
    }

    // ---------- Find ID ----------

    @GetMapping("/find-id")
    public String findIdPage(Locale locale, Model model) {
        pageModel(model, locale, "/find-id");
        return "find-id";
    }

    @PostMapping("/find-id")
    public String findId(@RequestParam(name = "displayName", defaultValue = "") String displayName,
                         Locale locale, Model model) {
        pageModel(model, locale, "/find-id");
        model.addAttribute("displayName", displayName.strip());
        model.addAttribute("emails", accountService.maskedEmailsFor(displayName));
        model.addAttribute("searched", true);
        return "find-id";
    }

    // ---------- Forgot password: request a link ----------

    @GetMapping("/forgot-password")
    public String forgotPage(Locale locale, Model model) {
        pageModel(model, locale, "/forgot-password");
        return "forgot-password";
    }

    /** Same answer whether or not the email is registered. */
    @PostMapping("/forgot-password")
    public String forgot(@RequestParam(name = "email", defaultValue = "") String email, Locale locale, Model model) {
        resetService.requestReset(email, resetPageUrl(), locale);
        pageModel(model, locale, "/forgot-password");
        model.addAttribute("sent", true);
        model.addAttribute("email", email.strip());
        return "forgot-password";
    }

    // ---------- Reset password: choose a new one ----------

    @GetMapping("/reset-password")
    public String resetPage(@RequestParam(name = "token", defaultValue = "") String token, Locale locale, Model model) {
        pageModel(model, locale, resetPath(token));
        var form = new ResetPasswordForm();
        form.setToken(token);
        model.addAttribute("form", form);
        model.addAttribute("validToken", resetService.isValid(token));
        return "reset-password";
    }

    @PostMapping("/reset-password")
    public String reset(@ModelAttribute("form") ResetPasswordForm form, BindingResult errors, Locale locale, Model model) {
        AccountService.validateNewPassword(form.getPassword(), form.getPasswordConfirm(), errors);
        if (!errors.hasErrors() && resetService.resetPassword(form.getToken(), form.getPassword())) {
            return "redirect:/login?reset";
        }
        pageModel(model, locale, resetPath(form.getToken()));
        form.setPassword("");
        form.setPasswordConfirm("");
        model.addAttribute("validToken", resetService.isValid(form.getToken()));
        return "reset-password";
    }

    /** The reset page with its token, so switching language keeps the link working. */
    private static String resetPath(String token) {
        return UriComponentsBuilder.fromPath("/reset-password").queryParam("token", token).encode().build().toUriString();
    }

    private String resetPageUrl() {
        String base = appBaseUrl.isEmpty()
                ? ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString()
                : appBaseUrl;
        return base + "/reset-password";
    }

    private static void pageModel(Model model, Locale locale, String path) {
        model.addAttribute("lang", Lang.from(locale).code());
        model.addAttribute("authPath", path);
    }
}
