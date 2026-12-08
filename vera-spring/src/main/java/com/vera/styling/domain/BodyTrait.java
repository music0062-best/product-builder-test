package com.vera.styling.domain;

import java.util.Locale;

/**
 * Height class (PETITE / AVERAGE / TALL) or frame class (SLIM / BALANCED / CURVY / FULL)
 * derived from the user's measurements. Catalog items declare which traits they flatter.
 */
public enum BodyTrait {
    PETITE,
    AVERAGE,
    TALL,
    SLIM,
    BALANCED,
    CURVY,
    FULL;

    public String code() {
        return name().toLowerCase(Locale.ROOT);
    }
}
