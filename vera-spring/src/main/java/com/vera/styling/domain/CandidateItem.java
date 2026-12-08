package com.vera.styling.domain;

import java.util.Set;

/**
 * A garment that can fill one slot of a look.
 *
 * @param fit        garment fit, or {@code null} for fit-neutral items such as shoes
 * @param tone       color tone family
 * @param flatters   body traits this item flatters
 * @param categories categories a user may choose to avoid
 * @param price      price in KRW
 */
public record CandidateItem(
        Fit fit,
        Tone tone,
        Set<BodyTrait> flatters,
        Set<AvoidCategory> categories,
        int price,
        Localized name,
        Localized description,
        Localized color
) {
}
