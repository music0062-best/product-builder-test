package com.vera.styling.model;

/**
 * Page-level SEO metadata rendered into the document head.
 *
 * @param canonicalUrl self-referencing canonical for the current language (personalization params stripped)
 * @param jsonLd       schema.org structured data, already serialized and safe to embed in a script tag
 */
public record SeoMetadata(
        String title,
        String description,
        String canonicalUrl,
        String koUrl,
        String enUrl,
        String ogImage,
        String ogImageAlt,
        String ogLocale,
        String ogLocaleAlternate,
        String googleVerification,
        String naverVerification,
        String jsonLd
) {
}
