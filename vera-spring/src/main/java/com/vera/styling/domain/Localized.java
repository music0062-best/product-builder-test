package com.vera.styling.domain;

/**
 * A piece of catalog copy in Korean and English.
 */
public record Localized(String ko, String en) {

    public String get(Lang lang) {
        return lang == Lang.EN ? en : ko;
    }
}
