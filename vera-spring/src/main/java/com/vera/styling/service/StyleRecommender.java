package com.vera.styling.service;

import com.vera.styling.domain.BodyProfile;
import com.vera.styling.domain.CandidateItem;
import com.vera.styling.domain.ItemScore;
import com.vera.styling.domain.LookRecommendation;
import com.vera.styling.domain.LookTemplate;
import com.vera.styling.domain.Reason;
import com.vera.styling.domain.StylePreferences;
import com.vera.styling.domain.Fit;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Scores catalog items against a body profile and style preferences and picks the best combination per look.
 *
 * <p>Scoring per item (base 76):
 * <ul>
 *   <li>+6 if it flatters the height or frame class, +4 more if it flatters both</li>
 *   <li>fit: +8 exact match, +3 adjacent (either side is REGULAR), +4 for fit-neutral items (shoes)</li>
 *   <li>+8 if the tone matches</li>
 *   <li>−30 if it belongs to an avoided category</li>
 * </ul>
 * A combination scores the average of its items, −12 if it exceeds the budget.
 * Ties keep the earlier combination in catalog order.
 */
@Component
public class StyleRecommender {

    static final int BASE_SCORE = 76;
    static final int OVER_BUDGET_PENALTY = 12;
    static final int MIN_MATCH = 55;
    static final int MAX_MATCH = 99;

    public ItemScore scoreItem(CandidateItem item, BodyProfile body, StylePreferences prefs) {
        int score = BASE_SCORE;
        List<Reason> reasons = new ArrayList<>();

        boolean fitsHeight = item.flatters().contains(body.height());
        boolean fitsFrame = item.flatters().contains(body.frame());
        if (fitsHeight || fitsFrame) {
            score += 6;
            reasons.add(Reason.BODY);
        }
        if (fitsHeight && fitsFrame) {
            score += 4;
        }

        if (item.fit() == null) {
            score += 4;
        } else if (item.fit() == prefs.fit()) {
            score += 8;
            reasons.add(Reason.FIT);
        } else if (prefs.fit() == Fit.REGULAR || item.fit() == Fit.REGULAR) {
            score += 3;
        }

        if (item.tone() == prefs.tone()) {
            score += 8;
            reasons.add(Reason.TONE);
        }

        boolean avoided = item.categories().stream().anyMatch(prefs.avoid()::contains);
        if (avoided) {
            score -= 30;
        }
        return new ItemScore(score, List.copyOf(reasons), avoided);
    }

    public LookRecommendation recommend(LookTemplate look, BodyProfile body, StylePreferences prefs) {
        LookRecommendation[] best = new LookRecommendation[1];
        walk(look, body, prefs, 0, new ArrayList<>(), best);
        return best[0];
    }

    /** Index of the highest-scoring look; ties keep the earlier look. */
    public int bestIndex(List<LookRecommendation> recommendations) {
        int best = 0;
        for (int i = 1; i < recommendations.size(); i++) {
            if (recommendations.get(i).score() > recommendations.get(best).score()) {
                best = i;
            }
        }
        return best;
    }

    // Exhaustive search: at most 3 candidates per slot × 3 slots = 27 combinations per look.
    private void walk(LookTemplate look, BodyProfile body, StylePreferences prefs,
                      int slotIndex, List<CandidateItem> picked, LookRecommendation[] best) {
        if (slotIndex == look.slots().size()) {
            LookRecommendation candidate = evaluate(look, List.copyOf(picked), body, prefs);
            if (best[0] == null || candidate.score() > best[0].score()) {
                best[0] = candidate;
            }
            return;
        }
        for (CandidateItem item : look.slots().get(slotIndex).candidates()) {
            picked.add(item);
            walk(look, body, prefs, slotIndex + 1, picked, best);
            picked.removeLast();
        }
    }

    private LookRecommendation evaluate(LookTemplate look, List<CandidateItem> items,
                                        BodyProfile body, StylePreferences prefs) {
        List<ItemScore> scores = items.stream().map(item -> scoreItem(item, body, prefs)).toList();
        int total = items.stream().mapToInt(CandidateItem::price).sum();
        boolean overBudget = prefs.budget() > 0 && total > prefs.budget();
        double score = scores.stream().mapToInt(ItemScore::score).average().orElse(0);
        if (overBudget) {
            score -= OVER_BUDGET_PENALTY;
        }
        int match = (int) Math.max(MIN_MATCH, Math.min(MAX_MATCH, Math.round(score)));
        return new LookRecommendation(look, items, scores, total, overBudget, score, match);
    }
}
