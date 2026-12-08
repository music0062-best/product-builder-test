package com.vera.styling.domain;

import java.util.List;

/**
 * A curated occasion look whose garments are chosen per user from its slots.
 *
 * @param titleWord  leading word of the display title, e.g. "Tailored"
 * @param titleSlots indexes of the two slots whose colors complete the title
 * @param tail       closing clause of the personalized summary
 */
public record LookTemplate(
        int index,
        String kicker,
        String titleWord,
        List<Integer> titleSlots,
        String image,
        Localized occasion,
        Localized alt,
        Localized tail,
        Localized tip,
        List<LookSlot> slots
) {
}
