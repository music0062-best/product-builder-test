package com.vera.styling.model;

import java.util.List;

/**
 * Request parameters for a recommendation. Every field is optional; missing or invalid values fall back to defaults.
 *
 * @param gender {@code women} (default) or {@code men}; selects the catalog, height classes and demo profile
 * @param name   display name; absent means the localized demo name, blank means the localized fallback name
 * @param avoid  avoided categories (ones the gender's catalog lacks are dropped), as repeated params or a comma-separated list
 * @param budget maximum outfit total in KRW; 0 or absent means no limit
 */
public record RecommendationQuery(
        String gender,
        String name,
        Integer height,
        Integer weight,
        String fit,
        String tone,
        List<String> avoid,
        Integer budget
) {

    public static RecommendationQuery empty() {
        return new RecommendationQuery(null, null, null, null, null, null, null, null);
    }
}
