package com.vera.styling.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class StylingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void indexRendersModularizedFragmentsAndAdSenseScript() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("VÉRA — AI 퍼스널 스타일리스트 | 체형·취향 맞춤 코디 추천")))
                .andExpect(content().string(containsString("ca-pub-8171672622704920")))
                .andExpect(content().string(containsString("Tailored Oatmeal &amp; Espresso")))
                .andExpect(content().string(containsString("id=\"style-preferences\"")))
                .andExpect(content().string(containsString("평균 키 · 균형형 실루엣 · 웜 뉴트럴 톤")))
                .andExpect(content().string(containsString("/js/app.js")))
                .andExpect(content().string(containsString("/css/styles.css")))
                .andExpect(content().string(containsString("/favicon.svg")));
    }

    @Test
    void staticFaviconSvgIsServed() throws Exception {
        mockMvc.perform(get("/favicon.svg"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("<svg")))
                .andExpect(content().string(containsString("viewBox=\"0 0 64 64\"")));
    }

    @Test
    void indexSupportsLookQueryParam() throws Exception {
        mockMvc.perform(get("/").param("look", "1"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Relaxed Sand Beige &amp; Camel")));
    }

    @Test
    void apiLooksReturnsThreeCuratedLooks() throws Exception {
        mockMvc.perform(get("/api/looks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[0].occasionLabel").value("모던 오피스"))
                .andExpect(jsonPath("$[1].occasionLabel").value("위켄드 미니멀"))
                .andExpect(jsonPath("$[2].occasionLabel").value("이브닝 데이트"));
    }

    @Test
    void apiRecommendationsPersonalizesForBodyAndPreferences() throws Exception {
        mockMvc.perform(get("/api/recommendations")
                        .param("height", "155").param("weight", "62")
                        .param("avoid", "skirt", "heels"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.body.heightClass").value("petite"))
                .andExpect(jsonPath("$.body.frameClass").value("curvy"))
                .andExpect(jsonPath("$.profile.bodyAnalysisSummary").value("아담한 키 · 곡선형 실루엣 · 웜 뉴트럴 톤"))
                .andExpect(jsonPath("$.looks[0].items[0].name").value("크롭 테일러드 재킷"))
                .andExpect(jsonPath("$.looks[2].items[*].name", everyItem(not(containsString("스커트")))))
                .andExpect(jsonPath("$.looks[2].items[2].name").value("블랙 포인티드 플랫"))
                .andExpect(jsonPath("$.preferences.avoid", hasSize(2)));
    }

    @Test
    void apiRecommendationsFlagsBudgetAndPicksBestLook() throws Exception {
        mockMvc.perform(get("/api/recommendations")
                        .param("height", "155").param("weight", "62")
                        .param("avoid", "skirt,heels")
                        .param("tone", "dark").param("budget", "300000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bestIndex").value(2))
                .andExpect(jsonPath("$.looks[2].best").value(true))
                .andExpect(jsonPath("$.looks[2].title").value("Evening Tonal Black"))
                .andExpect(jsonPath("$.looks[2].matchPercent").value("93%"))
                .andExpect(jsonPath("$.looks[2].overBudget").value(false));
    }

    @Test
    void apiRecommendationsIgnoresInvalidParams() throws Exception {
        mockMvc.perform(get("/api/recommendations")
                        .param("height", "abc").param("weight", "999")
                        .param("fit", "unknown").param("avoid", "nonsense"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.profile.heightCm").value(168))
                .andExpect(jsonPath("$.profile.weightKg").value(180))
                .andExpect(jsonPath("$.preferences.fit").value("regular"))
                .andExpect(jsonPath("$.preferences.avoid", hasSize(0)));
    }

    @Test
    void langParamSwitchesToEnglishAndSetsCookie() throws Exception {
        mockMvc.perform(get("/").param("lang", "en"))
                .andExpect(status().isOk())
                .andExpect(cookie().value("vera-lang", "en"))
                .andExpect(content().string(containsString("<html lang=\"en\"")))
                .andExpect(content().string(containsString("VÉRA — AI Personal Stylist | Outfits for Your Body &amp; Style")))
                .andExpect(content().string(containsString("Seoyeon Kim&#39;s Body Analysis")))
                .andExpect(content().string(containsString("Average height · Balanced Silhouette · Warm Neutral Tone")));

        mockMvc.perform(get("/api/recommendations").param("lang", "en").param("name", "Jamie"))
                .andExpect(jsonPath("$.lang").value("en"))
                .andExpect(jsonPath("$.profile.summaryTitle").value("Jamie's Body Analysis"))
                .andExpect(jsonPath("$.looks[0].occasionLabel").value("Modern Office"));
    }

    @Test
    void apiRecommendationsServesMenCatalogForGenderParam() throws Exception {
        mockMvc.perform(get("/api/recommendations").param("gender", "men"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.gender").value("men"))
                .andExpect(jsonPath("$.profile.name").value("이준호"))
                .andExpect(jsonPath("$.profile.heightCm").value(176))
                .andExpect(jsonPath("$.profile.weightKg").value(70))
                .andExpect(jsonPath("$.looks", hasSize(3)))
                .andExpect(jsonPath("$.looks[0].image").value("/images/men/look-01-modern-office.svg"))
                .andExpect(jsonPath("$.looks[*].items[*].name", everyItem(not(containsString("스커트")))));

        // 172cm / 75kg: average height for men; BMI 25.4 is the curvy class, labelled "탄탄형" for men
        mockMvc.perform(get("/api/recommendations").param("gender", "men")
                        .param("height", "172").param("weight", "75")
                        .param("avoid", "skirt", "heels", "wide"))
                .andExpect(jsonPath("$.body.heightClass").value("average"))
                .andExpect(jsonPath("$.body.frameClass").value("curvy"))
                .andExpect(jsonPath("$.profile.bodyAnalysisSummary").value("평균 키 · 탄탄형 실루엣 · 웜 뉴트럴 톤"))
                .andExpect(jsonPath("$.preferences.avoid", hasSize(1)))
                .andExpect(jsonPath("$.preferences.avoid[0]").value("wide"));
    }

    @Test
    void unknownGenderFallsBackToWomen() throws Exception {
        mockMvc.perform(get("/api/recommendations").param("gender", "other"))
                .andExpect(jsonPath("$.gender").value("women"))
                .andExpect(jsonPath("$.profile.heightCm").value(168));
    }

    @Test
    void indexRendersGenderToggleAndMenAvoidOptions() throws Exception {
        mockMvc.perform(get("/").param("gender", "men"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("name=\"gender\" value=\"men\" class=\"sr-only\" checked=\"checked\"")))
                .andExpect(content().string(containsString("Relaxed Sand Beige &amp; Light Blue")))
                .andExpect(content().string(not(containsString("value=\"skirt\""))))
                .andExpect(content().string(containsString("이준호님의 체형 분석")));

        mockMvc.perform(get("/api/looks").param("gender", "men").param("lang", "en"))
                .andExpect(jsonPath("$[0].items[0].name").value("Semi-Oversized Wool Blazer"));
    }

    @Test
    void staticAdsTxtIsServed() throws Exception {
        mockMvc.perform(get("/ads.txt"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("google.com, pub-8171672622704920, DIRECT, f08c47fec0942fa0")));
    }

    @Test
    void staticLookbookAndReferenceImagesAreServed() throws Exception {
        for (String path : new String[]{
                "/images/user-reference.jpg",
                "/images/look-01-modern-office.jpg",
                "/images/look-02-weekend-minimal.jpg",
                "/images/look-03-evening-date.jpg",
                "/images/men/user-reference.svg",
                "/images/men/look-01-modern-office.svg",
                "/images/men/look-02-weekend-minimal.svg",
                "/images/men/look-03-evening-date.svg"
        }) {
            mockMvc.perform(get(path))
                    .andExpect(status().isOk());
        }
    }
}
