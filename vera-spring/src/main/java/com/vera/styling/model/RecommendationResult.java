package com.vera.styling.model;

import java.util.List;

/**
 * Full personalized recommendation: profile, analysis, preferences, and every look with its best combination.
 */
public record RecommendationResult(
        String lang,
        String gender,
        UserProfile profile,
        BodyAnalysis body,
        PreferenceView preferences,
        int bestIndex,
        List<StylingLook> looks
) {
}
