package com.vera.styling.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vera.styling.domain.Lang;
import com.vera.styling.model.SeoMetadata;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Builds SEO metadata, robots.txt and sitemap.xml from the configured public base URL,
 * following Google Search Central and Naver Search Advisor guidance.
 */
@Service
public class SeoService {

    static final String OG_IMAGE_PATH = "images/look-01-modern-office.jpg";

    private final MessageSource messages;
    private final ObjectMapper objectMapper;
    private final String baseUrl;
    private final String googleVerification;
    private final String naverVerification;

    public SeoService(MessageSource messages,
                      ObjectMapper objectMapper,
                      @Value("${vera.site.base-url}") String baseUrl,
                      @Value("${vera.seo.google-verification:}") String googleVerification,
                      @Value("${vera.seo.naver-verification:}") String naverVerification) {
        this.messages = messages;
        this.objectMapper = objectMapper;
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl : baseUrl + "/";
        this.googleVerification = googleVerification;
        this.naverVerification = naverVerification;
    }

    public String baseUrl() {
        return baseUrl;
    }

    public String urlFor(Lang lang) {
        return lang == Lang.EN ? baseUrl + "?lang=en" : baseUrl;
    }

    public SeoMetadata metadata(Lang lang) {
        String title = messages.getMessage("page.title", null, lang.locale());
        String description = messages.getMessage("seo.description", null, lang.locale());
        String ogImage = baseUrl + OG_IMAGE_PATH;
        return new SeoMetadata( 
                title,
                description,
                urlFor(lang),
                urlFor(Lang.KO),
                urlFor(Lang.EN),
                ogImage,
                messages.getMessage("seo.ogImageAlt", null, lang.locale()),
                lang == Lang.EN ? "en_US" : "ko_KR",
                lang == Lang.EN ? "ko_KR" : "en_US",
                googleVerification,
                naverVerification,
                jsonLd(title, description, ogImage, lang));
    }

    public String robotsTxt() {
        return """
                User-agent: *
                Allow: /
                Disallow: /api/

                Sitemap: %ssitemap.xml
                """.formatted(baseUrl);
    }

    public String sitemapXml(LocalDate lastModified) {
        StringBuilder xml = new StringBuilder("""
                <?xml version="1.0" encoding="UTF-8"?>
                <urlset xmlns="http://www.sitemaps.org/schemas/sitemap/0.9"
                        xmlns:xhtml="http://www.w3.org/1999/xhtml">
                """);
        for (Lang lang : Lang.values()) {
            xml.append("  <url>\n")
                    .append("    <loc>").append(escapeXml(urlFor(lang))).append("</loc>\n")
                    .append("    <lastmod>").append(lastModified).append("</lastmod>\n");
            for (Lang alternate : Lang.values()) {
                xml.append("    <xhtml:link rel=\"alternate\" hreflang=\"").append(alternate.code())
                        .append("\" href=\"").append(escapeXml(urlFor(alternate))).append("\"/>\n");
            }
            xml.append("    <xhtml:link rel=\"alternate\" hreflang=\"x-default\" href=\"")
                    .append(escapeXml(urlFor(Lang.KO))).append("\"/>\n")
                    .append("  </url>\n");
        }
        return xml.append("</urlset>\n").toString();
    }

    private String jsonLd(String title, String description, String ogImage, Lang lang) {
        Map<String, Object> website = new LinkedHashMap<>();
        website.put("@type", "WebSite");
        website.put("@id", baseUrl + "#website");
        website.put("url", baseUrl);
        website.put("name", "VÉRA");
        website.put("alternateName", messages.getMessage("brand.subtitle", null, lang.locale()));
        website.put("inLanguage", List.of("ko", "en"));

        Map<String, Object> app = new LinkedHashMap<>();
        app.put("@type", "WebApplication");
        app.put("@id", baseUrl + "#app");
        app.put("name", title);
        app.put("url", urlFor(lang));
        app.put("description", description);
        app.put("applicationCategory", "LifestyleApplication");
        app.put("operatingSystem", "Web");
        app.put("inLanguage", lang.code());
        app.put("isAccessibleForFree", true);
        app.put("image", ogImage);
        app.put("offers", Map.of("@type", "Offer", "price", "0", "priceCurrency", "KRW"));
        app.put("isPartOf", Map.of("@id", baseUrl + "#website"));

        Map<String, Object> root = new LinkedHashMap<>();
        root.put("@context", "https://schema.org");
        root.put("@graph", List.of(website, app));
        try {
            // Escape '<' so the JSON can never close the surrounding <script> element
            return objectMapper.writeValueAsString(root).replace("<", "\\u003c");
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Could not serialize JSON-LD", e);
        }
    }

    private static String escapeXml(String value) {
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
}
