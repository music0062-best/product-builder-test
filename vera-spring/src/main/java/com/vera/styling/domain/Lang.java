package com.vera.styling.domain;

import java.util.Locale;

/**
 * Languages supported by the styling copy. Anything other than English falls back to Korean.
 */
public enum Lang {
    KO(Locale.KOREAN),
    EN(Locale.ENGLISH);

    private final Locale locale;

    Lang(Locale locale) {
        this.locale = locale;
    }

    public Locale locale() {
        return locale;
    }

    public String code() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static Lang from(Locale locale) {
        return locale != null && "en".equalsIgnoreCase(locale.getLanguage()) ? EN : KO;
    }
}
