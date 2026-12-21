package com.vera.styling.service;

import com.vera.styling.domain.AvoidCategory;
import com.vera.styling.domain.BodyProfile;
import com.vera.styling.domain.BodyTrait;
import com.vera.styling.domain.CandidateItem;
import com.vera.styling.domain.Fit;
import com.vera.styling.domain.Gender;
import com.vera.styling.domain.ItemScore;
import com.vera.styling.domain.Localized;
import com.vera.styling.domain.LookRecommendation;
import com.vera.styling.domain.Reason;
import com.vera.styling.domain.StylePreferences;
import com.vera.styling.domain.Tone;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/** Runs against the seeded catalog in the in-memory test database. */
@SpringBootTest
class StyleRecommenderTest {

    private final StyleRecommender recommender = new StyleRecommender();

    @Autowired
    private LookCatalog catalog;

    @Test
    void analyzeClassifiesHeightAndFrame() {
        assertThat(BodyProfile.analyze(168, 54)).extracting(BodyProfile::height, BodyProfile::frame, BodyProfile::focus)
                .containsExactly(BodyTrait.AVERAGE, BodyTrait.BALANCED, BodyTrait.BALANCED);
        assertThat(BodyProfile.analyze(155, 62)).extracting(BodyProfile::height, BodyProfile::frame, BodyProfile::focus)
                .containsExactly(BodyTrait.PETITE, BodyTrait.CURVY, BodyTrait.CURVY);
        assertThat(BodyProfile.analyze(175, 60)).extracting(BodyProfile::height, BodyProfile::frame, BodyProfile::focus)
                .containsExactly(BodyTrait.TALL, BodyTrait.BALANCED, BodyTrait.TALL);
        assertThat(BodyProfile.analyze(160, 75).frame()).isEqualTo(BodyTrait.FULL);
        assertThat(BodyProfile.analyze(170, 50).frame()).isEqualTo(BodyTrait.SLIM);
    }

    @Test
    void analyzeUsesTallerHeightClassesForMen() {
        assertThat(BodyProfile.analyze(Gender.MEN, 165, 60).height()).isEqualTo(BodyTrait.PETITE);
        assertThat(BodyProfile.analyze(Gender.MEN, 175, 70).height()).isEqualTo(BodyTrait.AVERAGE);
        assertThat(BodyProfile.analyze(Gender.MEN, 182, 75).height()).isEqualTo(BodyTrait.TALL);
        // 165cm is average for women but petite for men
        assertThat(BodyProfile.analyze(Gender.WOMEN, 165, 55).height()).isEqualTo(BodyTrait.AVERAGE);
    }

    @Test
    void menCatalogHasThreeLooksWithoutWomenOnlyCategories() {
        assertThat(catalog.looks(Gender.MEN)).hasSize(3);
        assertThat(catalog.looks(Gender.MEN)).flatExtracting(look -> look.slots())
                .flatExtracting(slot -> slot.candidates())
                .allSatisfy(item -> assertThat(Gender.MEN.avoidable()).containsAll(item.categories()));
    }

    @Test
    void scoreItemAddsBodyFitAndToneBonuses() {
        CandidateItem item = item(Fit.SLIM, Tone.DARK, Set.of(BodyTrait.PETITE, BodyTrait.CURVY), Set.of());
        StylePreferences prefs = new StylePreferences(Fit.SLIM, Tone.DARK, Set.of(), 0);

        ItemScore score = recommender.scoreItem(item, BodyProfile.analyze(155, 62), prefs);

        // 76 + 6 (body) + 4 (both traits) + 8 (fit) + 8 (tone)
        assertThat(score.score()).isEqualTo(102);
        assertThat(score.reasons()).containsExactly(Reason.BODY, Reason.FIT, Reason.TONE);
        assertThat(score.avoided()).isFalse();
    }

    @Test
    void scoreItemPenalizesAvoidedCategories() {
        CandidateItem skirt = item(Fit.REGULAR, Tone.WARM, Set.of(), Set.of(AvoidCategory.SKIRT));
        StylePreferences prefs = new StylePreferences(Fit.REGULAR, Tone.WARM, Set.of(AvoidCategory.SKIRT), 0);

        ItemScore score = recommender.scoreItem(skirt, BodyProfile.analyze(168, 54), prefs);

        assertThat(score.avoided()).isTrue();
        assertThat(score.score()).isEqualTo(76 + 8 + 8 - 30);
    }

    @Test
    void recommendAvoidsExcludedCategoriesWhenAlternativesExist() {
        StylePreferences prefs = new StylePreferences(Fit.REGULAR, Tone.WARM,
                Set.of(AvoidCategory.SKIRT, AvoidCategory.HEELS), 0);

        LookRecommendation evening = recommender.recommend(catalog.looks().get(2), BodyProfile.analyze(155, 62), prefs);

        assertThat(evening.items()).allSatisfy(item ->
                assertThat(item.categories()).doesNotContain(AvoidCategory.SKIRT, AvoidCategory.HEELS));
        assertThat(evening.itemScores()).noneMatch(ItemScore::avoided);
    }

    @Test
    void recommendPenalizesCombinationsOverBudget() {
        BodyProfile body = BodyProfile.analyze(168, 54);
        LookRecommendation unlimited = recommender.recommend(catalog.looks().getFirst(), body, StylePreferences.DEFAULT);
        LookRecommendation tight = recommender.recommend(catalog.looks().getFirst(), body,
                new StylePreferences(Fit.REGULAR, Tone.WARM, Set.of(), 300000));

        assertThat(unlimited.total()).isGreaterThan(300000);
        assertThat(tight.total()).isLessThanOrEqualTo(300000);
        assertThat(tight.overBudget()).isFalse();
    }

    @Test
    void bestIndexKeepsEarlierLookOnTies() {
        List<LookRecommendation> recs = catalog.looks().stream()
                .map(look -> recommender.recommend(look, BodyProfile.analyze(168, 54), StylePreferences.DEFAULT))
                .toList();
        assertThat(recommender.bestIndex(recs)).isZero();
    }

    private static CandidateItem item(Fit fit, Tone tone, Set<BodyTrait> flatters, Set<AvoidCategory> categories) {
        Localized text = new Localized("테스트", "Test");
        return new CandidateItem(fit, tone, flatters, categories, 10000, text, text, text);
    }
}
