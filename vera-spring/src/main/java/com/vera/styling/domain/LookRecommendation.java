package com.vera.styling.domain;

import java.util.List;

/**
 * The best garment combination found for one look.
 *
 * @param score average item score after the budget penalty
 * @param match score clamped to the displayed MATCH percentage (55–99)
 */
public record LookRecommendation(
        LookTemplate look,
        List<CandidateItem> items,
        List<ItemScore> itemScores,
        int total,
        boolean overBudget,
        double score,
        int match
) {
}
