package com.vera.styling.model;

/**
 * The user's applied profile and the localized body analysis shown in the summary bar.
 */
public record UserProfile(
        String name,
        int heightCm,
        int weightKg,
        String summaryTitle,
        String bodyAnalysisSummary,
        String photoUrl
) {
}
