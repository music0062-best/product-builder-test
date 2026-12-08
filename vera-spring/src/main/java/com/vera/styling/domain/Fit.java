package com.vera.styling.domain;

import java.util.Locale;

/**
 * Preferred garment fit.
 */
public enum Fit {
    SLIM,
    REGULAR,
    RELAXED;

    public String code() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static Fit fromCode(String code, Fit fallback) {
        if (code == null) {
            return fallback;
        }
        for (Fit value : values()) {
            if (value.code().equalsIgnoreCase(code.trim())) {
                return value;
            }
        }
        return fallback;
    }
}
