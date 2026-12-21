package com.vera.styling.controller;

import com.vera.styling.persistence.AppUserEntity;
import com.vera.styling.persistence.AppUserRepository;
import com.vera.styling.persistence.UserProfileEntity;
import com.vera.styling.persistence.UserProfileRepository;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Signup, login, logout, and how a signed-in user's profile is kept with their account. */
@SpringBootTest
@AutoConfigureMockMvc
class AuthTest {

    private static final String COOKIE = StylingController.PROFILE_COOKIE;
    private static final AtomicInteger SEQ = new AtomicInteger();

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AppUserRepository users;

    @Autowired
    private UserProfileRepository profiles;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void loginAndSignupPagesRender() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("name=\"email\"")))
                .andExpect(content().string(containsString("name=\"_csrf\"")))
                .andExpect(content().string(containsString("noindex")));
        mockMvc.perform(get("/signup").param("lang", "en"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Create account")));
        mockMvc.perform(get("/"))
                .andExpect(content().string(containsString("href=\"/login\"")))
                .andExpect(content().string(containsString("name=\"_csrf\"")));
    }

    @Test
    void signupCreatesHashedAccountSignsInAndKeepsTheBrowsersProfile() throws Exception {
        String anonId = mockMvc.perform(post("/api/profile").with(csrf()).param("height", "158").param("name", "하나"))
                .andReturn().getResponse().getCookie(COOKIE).getValue();
        String email = uniqueEmail();

        MockHttpSession session = (MockHttpSession) mockMvc.perform(post("/signup").with(csrf())
                        .param("email", "  " + email.toUpperCase() + " ")
                        .param("displayName", "하나")
                        .param("password", "secret-pass")
                        .param("passwordConfirm", "secret-pass")
                        .cookie(new Cookie(COOKIE, anonId)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"))
                .andExpect(authenticated().withUsername(email))
                .andReturn().getRequest().getSession(false);

        AppUserEntity user = users.findByEmail(email).orElseThrow();
        assertThat(user.getPasswordHash()).isNotEqualTo("secret-pass").startsWith("$2");
        assertThat(profiles.findById(UUID.fromString(anonId)).orElseThrow().getUserId()).isEqualTo(user.getId());

        // Signed in: header greets the user, page starts from the account's profile without any cookie
        mockMvc.perform(get("/").session(session))
                .andExpect(content().string(containsString("하나님")))
                .andExpect(content().string(containsString("action=\"/logout\"")))
                .andExpect(content().string(containsString("하나님의 체형 분석")));
    }

    @Test
    void signupRejectsBadInputAndDuplicateEmail() throws Exception {
        String email = uniqueEmail();
        users.save(new AppUserEntity(email, passwordEncoder.encode("whatever1"), "기존", java.time.Instant.now()));
        long before = users.count();

        mockMvc.perform(post("/signup").with(csrf())
                        .param("email", email).param("displayName", "")
                        .param("password", "short").param("passwordConfirm", "other"))
                .andExpect(status().isOk())
                .andExpect(unauthenticated())
                .andExpect(content().string(containsString("이미 가입된 이메일입니다.")))
                .andExpect(content().string(containsString("이름은 1~30자로 입력해 주세요.")))
                .andExpect(content().string(containsString("비밀번호는 8자 이상이어야")))
                .andExpect(content().string(containsString("비밀번호가 일치하지 않습니다.")))
                .andExpect(content().string(not(containsString("value=\"short\""))));
        mockMvc.perform(post("/signup").with(csrf()).param("email", "not-an-email")
                        .param("displayName", "a").param("password", "longenough").param("passwordConfirm", "longenough"))
                .andExpect(content().string(containsString("올바른 이메일 주소를 입력해 주세요.")));
        assertThat(users.count()).isEqualTo(before);
    }

    @Test
    void signupWithoutCsrfTokenIsRejected() throws Exception {
        mockMvc.perform(post("/signup").param("email", uniqueEmail()).param("displayName", "a")
                        .param("password", "longenough").param("passwordConfirm", "longenough"))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/profile").param("height", "160"))
                .andExpect(status().isForbidden());
    }

    @Test
    void loginSucceedsWithCorrectPasswordAndFailsOtherwise() throws Exception {
        String email = uniqueEmail();
        users.save(new AppUserEntity(email, passwordEncoder.encode("correct-horse"), "민수", java.time.Instant.now()));

        mockMvc.perform(post("/login").with(csrf()).param("email", email).param("password", "wrong-horse"))
                .andExpect(redirectedUrl("/login?error"))
                .andExpect(unauthenticated());
        mockMvc.perform(get("/login").param("error", ""))
                .andExpect(content().string(containsString("이메일 또는 비밀번호가 올바르지 않습니다.")));

        mockMvc.perform(post("/login").with(csrf()).param("email", " " + email.toUpperCase()).param("password", "correct-horse"))
                .andExpect(redirectedUrl("/"))
                .andExpect(authenticated().withUsername(email));
    }

    @Test
    void signedInProfileBelongsToTheAccountAndLogoutForgetsTheBrowser() throws Exception {
        String email = uniqueEmail();
        users.save(new AppUserEntity(email, passwordEncoder.encode("correct-horse"), "민수", java.time.Instant.now()));
        MockHttpSession session = (MockHttpSession) mockMvc.perform(post("/login").with(csrf())
                        .param("email", email).param("password", "correct-horse"))
                .andReturn().getRequest().getSession(false);
        Long userId = users.findByEmail(email).orElseThrow().getId();

        // Saving while signed in goes to the account's profile and sets no cookie
        mockMvc.perform(post("/api/profile").with(csrf()).session(session).param("gender", "men").param("height", "183"))
                .andExpect(status().isNoContent())
                .andExpect(cookie().doesNotExist(COOKIE));
        UserProfileEntity owned = profiles.findByUserId(userId).orElseThrow();
        assertThat(owned.getHeightCm()).isEqualTo(183);

        // A cookie naming an account's profile is not honoured for anonymous visitors
        mockMvc.perform(get("/").cookie(new Cookie(COOKIE, owned.getId().toString())))
                .andExpect(content().string(containsString("김서연님의 체형 분석")));

        mockMvc.perform(post("/logout").with(csrf()).session(session))
                .andExpect(redirectedUrl("/"))
                .andExpect(cookie().maxAge(COOKIE, 0))
                .andExpect(unauthenticated());
    }

    @Test
    void signedInUsersAreSentHomeFromLoginAndSignup() throws Exception {
        String email = uniqueEmail();
        users.save(new AppUserEntity(email, passwordEncoder.encode("correct-horse"), "민수", java.time.Instant.now()));
        MockHttpSession session = (MockHttpSession) mockMvc.perform(post("/login").with(csrf())
                        .param("email", email).param("password", "correct-horse"))
                .andReturn().getRequest().getSession(false);
        mockMvc.perform(get("/login").session(session)).andExpect(redirectedUrl("/"));
        mockMvc.perform(get("/signup").session(session)).andExpect(redirectedUrl("/"));
    }

    private static String uniqueEmail() {
        return "user" + SEQ.incrementAndGet() + "-" + UUID.randomUUID().toString().substring(0, 8) + "@example.com";
    }
}
