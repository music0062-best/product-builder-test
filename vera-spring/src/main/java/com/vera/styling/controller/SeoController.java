package com.vera.styling.controller;

import com.vera.styling.service.SeoService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

/**
 * Crawler endpoints: robots.txt and sitemap.xml, built from the configured public base URL.
 */
@RestController
public class SeoController {

    private final SeoService seoService;
    private final LocalDate lastModified = LocalDate.now();

    public SeoController(SeoService seoService) {
        this.seoService = seoService;
    }

    @GetMapping(value = "/robots.txt", produces = MediaType.TEXT_PLAIN_VALUE)
    public String robotsTxt() {
        return seoService.robotsTxt();
    }

    @GetMapping(value = "/sitemap.xml", produces = MediaType.APPLICATION_XML_VALUE)
    public String sitemapXml() {
        return seoService.sitemapXml(lastModified);
    }
}
