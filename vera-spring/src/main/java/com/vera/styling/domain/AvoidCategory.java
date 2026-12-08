package com.vera.styling.domain;

import java.util.Locale;

/**
 * Garment categories a user can choose to exclude.
 */
public enum AvoidCategory {
    SKIRT,
    WIDE,
    HEELS,
    KNIT,
    DENIM;

    public String code() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static AvoidCategory fromCode(String code, AvoidCategory fallback) {
        if (code == null) {
            return fallback;
        }
        for (AvoidCategory value : values()) {
            if (value.code().equalsIgnoreCase(code.trim())) {
                return value;
            }
        }
        return fallback;
    }
}
