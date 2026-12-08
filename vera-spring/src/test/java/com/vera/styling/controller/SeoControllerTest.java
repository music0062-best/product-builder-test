package com.vera.styling.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class SeoControllerTest {

    private static final String BASE = "https://music0062-best.github.io/product-builder-test/";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void indexRendersSeoHeadForKorean() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("<meta name=\"description\" content=\"키·몸무게로 체형을 분석하고")))
                .andExpect(content().string(containsString("<link rel=\"canonical\" href=\"" + BASE + "\">")))
                .andExpect(content().string(containsString("<link rel=\"alternate\" hreflang=\"en\" href=\"" + BASE + "?lang=en\">")))
                .andExpect(content().string(containsString("<meta property=\"og:image\" content=\"" + BASE + "images/look-01-modern-office.jpg\">")))
                .andExpect(content().string(containsString("<meta property=\"og:locale\" content=\"ko_KR\">")))
                // verification tags are omitted until codes are configured
                .andExpect(content().string(not(containsString("site-verification"))));
    }

    @Test
    void canonicalStripsPersonalizationParamsAndFollowsLanguage() throws Exception {
        mockMvc.perform(get("/").param("height", "155").param("tone", "dark").param("lang", "en"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("<link rel=\"canonical\" href=\"" + BASE + "?lang=en\">")))
                .andExpect(content().string(containsString("<meta property=\"og:locale\" content=\"en_US\">")));
    }

    @Test
    void jsonLdIsValidStructuredData() throws Exception {
        String html = mockMvc.perform(get("/")).andReturn().getResponse().getContentAsString();
        Matcher matcher = Pattern.compile("<script type=\"application/ld\\+json\">(.*?)</script>", Pattern.DOTALL).matcher(html);
        assertThat(matcher.find()).isTrue();

        JsonNode root = objectMapper.readTree(matcher.group(1));
        assertThat(root.path("@context").asText()).isEqualTo("https://schema.org");
        assertThat(root.path("@graph").get(0).path("@type").asText()).isEqualTo("WebSite");
        assertThat(root.path("@graph").get(1).path("@type").asText()).isEqualTo("WebApplication");
        assertThat(root.path("@graph").get(1).path("url").asText()).isEqualTo(BASE);
    }

    @Test
    void robotsTxtAllowsSiteBlocksApiAndPointsToSitemap() throws Exception {
        mockMvc.perform(get("/robots.txt"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Allow: /")))
                .andExpect(content().string(containsString("Disallow: /api/")))
                .andExpect(content().string(containsString("Sitemap: " + BASE + "sitemap.xml")));
    }

    @Test
    void sitemapListsBothLanguagesWithHreflang() throws Exception {
        mockMvc.perform(get("/sitemap.xml"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/xml"))
                .andExpect(content().string(containsString("<loc>" + BASE + "</loc>")))
                .andExpect(content().string(containsString("<loc>" + BASE + "?lang=en</loc>")))
                .andExpect(content().string(containsString("hreflang=\"x-default\"")));
    }
}
