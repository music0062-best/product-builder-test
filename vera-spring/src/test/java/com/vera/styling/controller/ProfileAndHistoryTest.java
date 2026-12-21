package com.vera.styling.controller;

import com.vera.styling.domain.Fit;
import com.vera.styling.domain.Gender;
import com.vera.styling.domain.Tone;
import com.vera.styling.persistence.RecommendationLogEntity;
import com.vera.styling.persistence.RecommendationLogEntity.Channel;
import com.vera.styling.persistence.RecommendationLogRepository;
import com.vera.styling.persistence.UserProfileEntity;
import com.vera.styling.persistence.UserProfileRepository;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Comparator;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Saved profiles and recommendation history, against the in-memory test database. */
@SpringBootTest
@AutoConfigureMockMvc
class ProfileAndHistoryTest {

    private static final String COOKIE = StylingController.PROFILE_COOKIE;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserProfileRepository profiles;

    @Autowired
    private RecommendationLogRepository logs;

    @Test
    void savedProfileIsStoredNormalizedAndRestoredOnNextVisit() throws Exception {
        String id = mockMvc.perform(post("/api/profile").with(csrf())
                        .param("gender", "men").param("name", "  민수  ")
                        .param("height", "181").param("weight", "999")
                        .param("tone", "dark").param("avoid", "knit", "skirt"))
                .andExpect(status().isNoContent())
                .andExpect(cookie().httpOnly(COOKIE, true))
                .andExpect(cookie().maxAge(COOKIE, 365 * 24 * 3600))
                .andReturn().getResponse().getCookie(COOKIE).getValue();

        UserProfileEntity saved = profiles.findById(UUID.fromString(id)).orElseThrow();
        assertThat(saved.getName()).isEqualTo("민수");
        assertThat(saved.getGender()).isEqualTo(Gender.MEN);
        assertThat(saved.getHeightCm()).isEqualTo(181);
        assertThat(saved.getWeightKg()).isEqualTo(180);  // clamped
        assertThat(saved.getFit()).isEqualTo(Fit.REGULAR);
        assertThat(saved.getTone()).isEqualTo(Tone.DARK);
        assertThat(saved.getAvoid()).isEqualTo("knit");  // skirt is not in the men's catalog

        // No parameters: the page starts from the saved profile
        mockMvc.perform(get("/").cookie(new Cookie(COOKIE, id)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("name=\"gender\" value=\"men\" class=\"sr-only\" checked=\"checked\"")))
                .andExpect(content().string(containsString("민수님의 체형 분석")));

        // Explicit parameters win over the saved profile
        mockMvc.perform(get("/").param("name", "지아").cookie(new Cookie(COOKIE, id)))
                .andExpect(content().string(containsString("지아님의 체형 분석")));

        // Saving again with the cookie updates the same profile
        mockMvc.perform(post("/api/profile").with(csrf()).param("height", "165").cookie(new Cookie(COOKIE, id)))
                .andExpect(status().isNoContent())
                .andExpect(cookie().value(COOKIE, id));
        assertThat(profiles.findById(UUID.fromString(id)).orElseThrow().getHeightCm()).isEqualTo(165);
    }

    @Test
    void recommendationsAreRecordedWithTheVisitorsProfile() throws Exception {
        String id = mockMvc.perform(post("/api/profile").with(csrf()).param("height", "160"))
                .andReturn().getResponse().getCookie(COOKIE).getValue();
        long before = logs.count();

        mockMvc.perform(get("/api/recommendations")
                        .param("height", "155").param("weight", "62").param("avoid", "skirt,heels")
                        .param("tone", "dark").param("budget", "300000")
                        .cookie(new Cookie(COOKIE, id)))
                .andExpect(status().isOk());

        assertThat(logs.count()).isEqualTo(before + 1);
        RecommendationLogEntity row = latestLog();
        assertThat(row.getChannel()).isEqualTo(Channel.API);
        assertThat(row.getProfileId()).isEqualTo(UUID.fromString(id));
        assertThat(row.getGender()).isEqualTo("women");
        assertThat(row.getHeightClass()).isEqualTo("petite");
        assertThat(row.getFrameClass()).isEqualTo("curvy");
        assertThat(row.getAvoid()).isEqualTo("heels,skirt");
        assertThat(row.getBudget()).isEqualTo(300000);
        assertThat(row.getBestLookIndex()).isEqualTo(2);
        assertThat(row.getBestMatch()).isEqualTo(93);
    }

    @Test
    void plainPageVisitsAreNotRecordedButExplicitOnesAre() throws Exception {
        long before = logs.count();
        mockMvc.perform(get("/")).andExpect(status().isOk());
        mockMvc.perform(get("/").param("lang", "en").param("look", "1")).andExpect(status().isOk());
        assertThat(logs.count()).isEqualTo(before);

        mockMvc.perform(get("/").param("gender", "men")).andExpect(status().isOk());
        assertThat(logs.count()).isEqualTo(before + 1);
        assertThat(latestLog().getChannel()).isEqualTo(Channel.PAGE);
        assertThat(latestLog().getProfileId()).isNull();
    }

    @Test
    void deletingTheProfileClearsCookieAndKeepsHistoryAnonymously() throws Exception {
        String id = mockMvc.perform(post("/api/profile").with(csrf()).param("height", "170"))
                .andReturn().getResponse().getCookie(COOKIE).getValue();
        mockMvc.perform(get("/api/recommendations").param("height", "170").cookie(new Cookie(COOKIE, id)));
        Long logId = latestLog().getId();

        mockMvc.perform(delete("/api/profile").with(csrf()).cookie(new Cookie(COOKIE, id)))
                .andExpect(status().isNoContent())
                .andExpect(cookie().maxAge(COOKIE, 0));

        assertThat(profiles.existsById(UUID.fromString(id))).isFalse();
        assertThat(logs.findById(logId).orElseThrow().getProfileId()).isNull();
    }

    @Test
    void unknownOrMalformedProfileCookiesAreIgnored() throws Exception {
        mockMvc.perform(get("/").cookie(new Cookie(COOKIE, "not-a-uuid")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("김서연님의 체형 분석")));
        mockMvc.perform(get("/api/recommendations").param("height", "160")
                        .cookie(new Cookie(COOKIE, UUID.randomUUID().toString())))
                .andExpect(status().isOk());
        assertThat(latestLog().getProfileId()).isNull();
    }

    private RecommendationLogEntity latestLog() {
        return logs.findAll().stream().max(Comparator.comparing(RecommendationLogEntity::getId)).orElseThrow();
    }
}
