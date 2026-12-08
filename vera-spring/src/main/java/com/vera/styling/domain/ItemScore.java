package com.vera.styling.domain;

import java.util.List;

/**
 * Score of one candidate item for a given body profile and preferences.
 */
public record ItemScore(int score, List<Reason> reasons, boolean avoided) {
}
