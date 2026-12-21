package com.vera.styling.security;

import com.vera.styling.domain.Lang;
import com.vera.styling.service.ProfileService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.context.SecurityContextHolderStrategy;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.Locale;

/** Login and signup pages. The login form itself is processed by Spring Security (see {@link SecurityConfig}). */
@Controller
public class AuthController {

    private final AccountService accountService;
    private final ProfileService profileService;
    private final SecurityContextRepository securityContextRepository;
    private final SecurityContextHolderStrategy contextHolder = SecurityContextHolder.getContextHolderStrategy();

    public AuthController(AccountService accountService,
                          ProfileService profileService,
                          SecurityContextRepository securityContextRepository) {
        this.accountService = accountService;
        this.profileService = profileService;
        this.securityContextRepository = securityContextRepository;
    }

    @GetMapping("/login")
    public String loginPage(@AuthenticationPrincipal VeraUserDetails user, Locale locale, Model model) {
        if (user != null) {
            return "redirect:/";
        }
        pageModel(model, locale, "/login");
        return "login";
    }

    @GetMapping("/signup")
    public String signupPage(@AuthenticationPrincipal VeraUserDetails user, Locale locale, Model model) {
        if (user != null) {
            return "redirect:/";
        }
        model.addAttribute("form", new SignupForm());
        pageModel(model, locale, "/signup");
        return "signup";
    }

    /** Creates the account, signs the new user in and keeps the profile this browser already saved. */
    @PostMapping("/signup")
    public String signup(@ModelAttribute("form") SignupForm form,
                         BindingResult errors,
                         Locale locale,
                         Model model,
                         HttpServletRequest request,
                         HttpServletResponse response) {
        accountService.validate(form, errors);
        VeraUserDetails user = null;
        if (!errors.hasErrors()) {
            try {
                user = accountService.register(form);
            } catch (AccountService.EmailTakenException e) {
                errors.rejectValue("email", "signup.error.emailTaken");
            }
        }
        if (user == null) {
            form.setPassword("");
            form.setPasswordConfirm("");
            pageModel(model, locale, "/signup");
            return "signup";
        }

        // Sign in: new session id (no fixation), then store the context the way form login does
        request.getSession(true);
        request.changeSessionId();
        user.eraseCredentials();
        SecurityContext context = contextHolder.createEmptyContext();
        context.setAuthentication(UsernamePasswordAuthenticationToken.authenticated(user, null, user.getAuthorities()));
        contextHolder.setContext(context);
        securityContextRepository.saveContext(context, request, response);

        profileService.claim(user.getId(), SecurityConfig.profileCookie(request));
        return "redirect:/";
    }

    /** Language for {@code <html lang>} and the path the language links reload. */
    private static void pageModel(Model model, Locale locale, String path) {
        model.addAttribute("lang", Lang.from(locale).code());
        model.addAttribute("authPath", path);
    }
}
