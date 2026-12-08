package com.vera.styling.domain;

import java.util.List;

/**
 * One position in a look (OUTER, TOP, BOTTOM, SHOES) and its candidate items, in catalog priority order.
 */
public record LookSlot(String tag, List<CandidateItem> candidates) {
}
