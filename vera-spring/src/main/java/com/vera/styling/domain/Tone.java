package com.vera.styling.domain;

import java.util.Locale;

/**
 * Preferred color tone family.
 */
public enum Tone {
    WARM,
    COOL,
    DARK,
    SOFT;

    public String code() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static Tone fromCode(String code, Tone fallback) {
        if (code == null) {
            return fallback;
        }
        for (Tone value : values()) {
            if (value.code().equalsIgnoreCase(code.trim())) {
                return value;
            }
        }
        return fallback;
    }
}
