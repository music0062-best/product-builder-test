package com.vera.styling.model;

import java.util.List;

/**
 * A look personalized for the user's body profile and preferences, with localized copy.
 */
public record StylingLook(
        int index,
        String occasionLabel,
        String cardTitle,
        String cardDescription,
        String matchPercent,
        String kicker,
        String title,
        String image,
        String alt,
        String fitTag,
        String match,
        String summary,
        String tip,
        String recommendedColors,
        String garmentSummary,
        int totalPrice,
        boolean overBudget,
        boolean best,
        List<GarmentItem> items
) {
}
