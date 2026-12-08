package com.vera.styling.domain;

import java.util.Set;

/**
 * Style preferences chosen by the user.
 *
 * @param budget maximum outfit total in KRW; 0 means no limit
 */
public record StylePreferences(Fit fit, Tone tone, Set<AvoidCategory> avoid, int budget) {

    public static final StylePreferences DEFAULT = new StylePreferences(Fit.REGULAR, Tone.WARM, Set.of(), 0);
}
