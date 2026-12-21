package com.vera.styling.security;

import com.vera.styling.controller.StylingController;
import com.vera.styling.service.ProfileService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.security.web.context.DelegatingSecurityContextRepository;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.RequestAttributeSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

import java.util.Arrays;
import java.util.UUID;

/**
 * Email + password login kept in the HTTP session. Every page stays public: signing in only links the visitor's
 * saved profile to their account. Login is {@code POST /login} (fields {@code email}, {@code password}),
 * logout is {@code POST /logout}; both need the CSRF token, as do all other state-changing requests.
 */
@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /** Shared with {@link AuthController} so signup can sign the new user in the same way login does. */
    @Bean
    public SecurityContextRepository securityContextRepository() {
        return new DelegatingSecurityContextRepository(
                new RequestAttributeSecurityContextRepository(),
                new HttpSessionSecurityContextRepository());
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   SecurityContextRepository securityContextRepository,
                                                   ProfileService profileService) throws Exception {
        var h2Console = new AntPathRequestMatcher("/h2-console/**");
        http
                .authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
                .securityContext(ctx -> ctx.securityContextRepository(securityContextRepository))
                .formLogin(form -> form
                        .loginPage("/login")
                        .usernameParameter("email")
                        .passwordParameter("password")
                        .successHandler(claimProfileThenRedirect(profileService))
                        .failureUrl("/login?error"))
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/")
                        // Forget this browser's profile too, so the next person on a shared device starts fresh
                        .deleteCookies("JSESSIONID", StylingController.PROFILE_COOKIE))
                // The H2 console (local only, off by default) posts its own forms and renders in frames
                .csrf(csrf -> csrf.ignoringRequestMatchers(h2Console))
                .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()));
        return http.build();
    }

    private static AuthenticationSuccessHandler claimProfileThenRedirect(ProfileService profileService) {
        var redirect = new SimpleUrlAuthenticationSuccessHandler("/");
        return (request, response, authentication) -> {
            if (authentication.getPrincipal() instanceof VeraUserDetails user) {
                profileService.claim(user.getId(), profileCookie(request));
            }
            redirect.onAuthenticationSuccess(request, response, authentication);
        };
    }

    static UUID profileCookie(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return null;
        }
        return Arrays.stream(cookies)
                .filter(c -> StylingController.PROFILE_COOKIE.equals(c.getName()))
                .map(c -> StylingController.parseId(c.getValue()))
                .findFirst()
                .orElse(null);
    }
}
