package com.vera.styling.controller;

import com.vera.styling.persistence.AppUserEntity;
import com.vera.styling.persistence.AppUserRepository;
import com.vera.styling.persistence.PasswordResetTokenRepository;
import com.vera.styling.security.PasswordResetService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Find ID and password reset. */
@SpringBootTest
@AutoConfigureMockMvc
class RecoveryTest {

    private static final String RESET_URL = "http://localhost/reset-password";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AppUserRepository users;

    @Autowired
    private PasswordResetTokenRepository tokens;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private PasswordResetService resetService;

    @Test
    void loginPageLinksToRecoveryPages() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(content().string(containsString("href=\"/find-id\"")))
                .andExpect(content().string(containsString("href=\"/forgot-password\"")));
        mockMvc.perform(get("/find-id")).andExpect(status().isOk());
        mockMvc.perform(get("/forgot-password")).andExpect(status().isOk());
    }

    @Test
    void findIdShowsMaskedEmailsForTheName() throws Exception {
        String name = "찾기" + UUID.randomUUID().toString().substring(0, 6);
        newUser("findme-" + UUID.randomUUID().toString().substring(0, 6) + "@example.com", name);

        mockMvc.perform(post("/find-id").with(csrf()).param("displayName", " " + name + " "))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("fi")))
                .andExpect(content().string(containsString("****@example.com")))
                .andExpect(content().string(not(containsString("findme-"))));
        mockMvc.perform(post("/find-id").with(csrf()).param("displayName", "없는이름" + UUID.randomUUID()))
                .andExpect(content().string(containsString("이 이름으로 가입된 계정이 없어요")));
    }

    @Test
    void forgotPasswordAnswersTheSameForUnknownEmails() throws Exception {
        String email = newUser(uniqueEmail(), "리셋").getEmail();
        String known = mockMvc.perform(post("/forgot-password").with(csrf()).param("email", email))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String unknown = mockMvc.perform(post("/forgot-password").with(csrf()).param("email", "nobody-" + email))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertThat(known).contains("재설정 링크를 보냈어요");
        assertThat(unknown).contains("재설정 링크를 보냈어요");
        assertThat(tokens.findAll()).anyMatch(t -> t.getUserId().equals(users.findByEmail(email).orElseThrow().getId()));
    }

    @Test
    void resetLinkSetsANewPasswordOnceAndOnlyStoresItsHash() throws Exception {
        AppUserEntity user = newUser(uniqueEmail(), "리셋");
        String token = resetService.requestReset(user.getEmail(), RESET_URL, Locale.KOREAN).orElseThrow();
        assertThat(tokens.findAll()).noneMatch(t -> t.getTokenHash().equals(token));

        mockMvc.perform(get("/reset-password").param("token", token))
                .andExpect(content().string(containsString("name=\"password\"")))
                .andExpect(content().string(containsString("/reset-password?token=" + token + "&amp;lang=en")))
                .andExpect(content().string(not(containsString("reset-invalid"))));

        // Rules apply: too short and mismatched
        mockMvc.perform(post("/reset-password").with(csrf()).param("token", token)
                        .param("password", "short").param("passwordConfirm", "other"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("비밀번호는 8자 이상이어야")))
                .andExpect(content().string(containsString("비밀번호가 일치하지 않습니다.")));

        mockMvc.perform(post("/reset-password").with(csrf()).param("token", token)
                        .param("password", "brand-new-pass").param("passwordConfirm", "brand-new-pass"))
                .andExpect(redirectedUrl("/login?reset"));
        mockMvc.perform(get("/login").param("reset", ""))
                .andExpect(content().string(containsString("비밀번호가 변경되었어요")));

        // New password works, old one does not
        mockMvc.perform(post("/login").with(csrf()).param("email", user.getEmail()).param("password", "old-password-1"))
                .andExpect(unauthenticated());
        mockMvc.perform(post("/login").with(csrf()).param("email", user.getEmail()).param("password", "brand-new-pass"))
                .andExpect(authenticated());

        // The link is spent
        mockMvc.perform(get("/reset-password").param("token", token))
                .andExpect(content().string(containsString("reset-invalid")));
        mockMvc.perform(post("/reset-password").with(csrf()).param("token", token)
                        .param("password", "another-pass-1").param("passwordConfirm", "another-pass-1"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("reset-invalid")));
    }

    @Test
    void unknownTokensAreRejectedAndRepeatRequestsAreThrottled() throws Exception {
        mockMvc.perform(get("/reset-password").param("token", "made-up"))
                .andExpect(content().string(containsString("reset-invalid")));
        mockMvc.perform(get("/reset-password"))
                .andExpect(content().string(containsString("reset-invalid")));

        AppUserEntity user = newUser(uniqueEmail(), "스팸");
        assertThat(resetService.requestReset(user.getEmail(), RESET_URL, Locale.KOREAN)).isPresent();
        assertThat(resetService.requestReset(user.getEmail(), RESET_URL, Locale.KOREAN)).isEmpty();
    }

    @Test
    void resetPagesNeedTheCsrfToken() throws Exception {
        mockMvc.perform(post("/forgot-password").param("email", uniqueEmail())).andExpect(status().isForbidden());
        mockMvc.perform(post("/reset-password").param("token", "x")).andExpect(status().isForbidden());
    }

    private AppUserEntity newUser(String email, String name) {
        return users.save(new AppUserEntity(email, passwordEncoder.encode("old-password-1"), name, Instant.now()));
    }

    private static String uniqueEmail() {
        return "reset-" + UUID.randomUUID().toString().substring(0, 8) + "@example.com";
    }
}
