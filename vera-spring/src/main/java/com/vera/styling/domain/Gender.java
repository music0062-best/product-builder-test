package com.vera.styling.domain;

import java.util.List;
import java.util.Locale;

/**
 * Whose wardrobe to recommend from. Each gender has its own catalog, height classes, demo profile and
 * avoidable categories; anything unrecognized falls back to {@link #WOMEN}.
 *
 * @param petiteBelow heights under this (cm) are PETITE
 * @param tallFrom    heights at or above this (cm) are TALL
 */
public enum Gender {
    WOMEN(158, 170, 168, 54, List.of(AvoidCategory.SKIRT, AvoidCategory.WIDE, AvoidCategory.HEELS,
            AvoidCategory.KNIT, AvoidCategory.DENIM)),
    MEN(168, 180, 176, 70, List.of(AvoidCategory.WIDE, AvoidCategory.KNIT, AvoidCategory.DENIM));

    private final int petiteBelow;
    private final int tallFrom;
    private final int defaultHeight;
    private final int defaultWeight;
    private final List<AvoidCategory> avoidable;

    Gender(int petiteBelow, int tallFrom, int defaultHeight, int defaultWeight, List<AvoidCategory> avoidable) {
        this.petiteBelow = petiteBelow;
        this.tallFrom = tallFrom;
        this.defaultHeight = defaultHeight;
        this.defaultWeight = defaultWeight;
        this.avoidable = avoidable;
    }

    public int petiteBelow() {
        return petiteBelow;
    }

    public int tallFrom() {
        return tallFrom;
    }

    public int defaultHeight() {
        return defaultHeight;
    }

    public int defaultWeight() {
        return defaultWeight;
    }

    /** Categories that exist in this gender's catalog, in display order. */
    public List<AvoidCategory> avoidable() {
        return avoidable;
    }

    public String code() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static Gender fromCode(String code, Gender fallback) {
        if (code == null) {
            return fallback;
        }
        for (Gender value : values()) {
            if (value.code().equalsIgnoreCase(code.trim())) {
                return value;
            }
        }
        return fallback;
    }
}
