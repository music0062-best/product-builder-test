package com.vera.styling.service;

import com.vera.styling.domain.CandidateItem;
import com.vera.styling.domain.Gender;
import com.vera.styling.domain.Localized;
import com.vera.styling.domain.LookSlot;
import com.vera.styling.domain.LookTemplate;
import com.vera.styling.persistence.CatalogItemEntity;
import com.vera.styling.persistence.LookSlotEntity;
import com.vera.styling.persistence.LookTemplateEntity;
import com.vera.styling.persistence.LookTemplateRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.IntStream;

/**
 * Curated looks and their candidate garments, one catalog per {@link Gender}, read from the database
 * ({@code look_template}, {@code look_slot}, {@code catalog_item}). Only active looks are served, in
 * {@code look_index} order; a look's index is its position in that list. Within a slot, the first candidate wins ties.
 * Edits to the tables take effect on the next request.
 */
@Component
@Transactional(readOnly = true)
public class LookCatalog {

    private final LookTemplateRepository looks;

    public LookCatalog(LookTemplateRepository looks) {
        this.looks = looks;
    }

    /** Women's looks, kept for callers that predate gender support. */
    public List<LookTemplate> looks() {
        return looks(Gender.WOMEN);
    }

    public List<LookTemplate> looks(Gender gender) {
        List<LookTemplateEntity> rows = looks.findByGenderAndActiveTrueOrderByLookIndex(gender);
        return IntStream.range(0, rows.size())
                .mapToObj(i -> toLook(i, rows.get(i)))
                .toList();
    }

    private static LookTemplate toLook(int index, LookTemplateEntity row) {
        return new LookTemplate(
                index,
                row.getKicker(),
                row.getTitleWord(),
                List.of(row.getTitleSlotA(), row.getTitleSlotB()),
                row.getImageUrl(),
                new Localized(row.getOccasionKo(), row.getOccasionEn()),
                new Localized(row.getAltKo(), row.getAltEn()),
                new Localized(row.getTailKo(), row.getTailEn()),
                new Localized(row.getTipKo(), row.getTipEn()),
                row.getSlots().stream().map(LookCatalog::toSlot).toList());
    }

    private static LookSlot toSlot(LookSlotEntity row) {
        return new LookSlot(row.getTag(), row.getItems().stream().map(LookCatalog::toItem).toList());
    }

    private static CandidateItem toItem(CatalogItemEntity row) {
        return new CandidateItem(
                row.getFit(),
                row.getTone(),
                Set.copyOf(row.getFlatters()),
                Set.copyOf(row.getCategories()),
                row.getPrice(),
                new Localized(row.getNameKo(), row.getNameEn()),
                new Localized(row.getDescriptionKo(), row.getDescriptionEn()),
                new Localized(row.getColorKo(), row.getColorEn()));
    }
}
