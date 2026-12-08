package com.vera.styling.domain;

import java.util.Locale;

/**
 * Why a candidate item scored well for the user.
 */
public enum Reason {
    BODY,
    FIT,
    TONE;

    public String code() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static Reason fromCode(String code, Reason fallback) {
        if (code == null) {
            return fallback;
        }
        for (Reason value : values()) {
            if (value.code().equalsIgnoreCase(code.trim())) {
                return value;
            }
        }
        return fallback;
    }
}
