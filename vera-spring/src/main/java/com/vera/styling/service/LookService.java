package com.vera.styling.service;

import com.vera.styling.domain.AvoidCategory;
import com.vera.styling.domain.BodyProfile;
import com.vera.styling.domain.CandidateItem;
import com.vera.styling.domain.Fit;
import com.vera.styling.domain.Gender;
import com.vera.styling.domain.ItemScore;
import com.vera.styling.domain.Lang;
import com.vera.styling.domain.LookRecommendation;
import com.vera.styling.domain.LookTemplate;
import com.vera.styling.domain.StylePreferences;
import com.vera.styling.domain.Tone;
import com.vera.styling.model.BodyAnalysis;
import com.vera.styling.model.GarmentItem;
import com.vera.styling.model.PreferenceView;
import com.vera.styling.model.RecommendationQuery;
import com.vera.styling.model.RecommendationResult;
import com.vera.styling.model.StylingLook;
import com.vera.styling.model.UserProfile;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Service;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.stream.IntStream;

/**
 * Builds personalized, localized styling recommendations from a request.
 */
@Service
public class LookService {

    public static final int MIN_HEIGHT = 130;
    public static final int MAX_HEIGHT = 220;
    public static final int MIN_WEIGHT = 30;
    public static final int MAX_WEIGHT = 180;
    private static final int MAX_NAME_LENGTH = 30;
    private static final String PHOTO_URL = "/images/user-reference.jpg";
    private static final String MEN_PHOTO_URL = "/images/men/user-reference.svg";

    private final LookCatalog catalog;
    private final StyleRecommender recommender;
    private final MessageSource messages;

    public LookService(LookCatalog catalog, StyleRecommender recommender, MessageSource messages) {
        this.catalog = catalog;
        this.recommender = recommender;
        this.messages = messages;
    }

    public RecommendationResult recommend(RecommendationQuery query, Lang lang) {
        Locale locale = lang.locale();
        Gender gender = Gender.fromCode(query.gender(), Gender.WOMEN);
        int height = clamp(query.height(), MIN_HEIGHT, MAX_HEIGHT, gender.defaultHeight());
        int weight = clamp(query.weight(), MIN_WEIGHT, MAX_WEIGHT, gender.defaultWeight());
        String name = resolveName(query.name(), gender, locale);
        StylePreferences prefs = toPreferences(query, gender);
        BodyProfile body = BodyProfile.analyze(gender, height, weight);

        List<LookRecommendation> recommendations = catalog.looks(gender).stream()
                .map(look -> recommender.recommend(look, body, prefs))
                .toList();
        int bestIndex = recommender.bestIndex(recommendations);

        List<StylingLook> looks = IntStream.range(0, recommendations.size())
                .mapToObj(i -> toView(recommendations.get(i), i == bestIndex, body, gender, height, weight, lang))
                .toList();

        String bodyNote = msg("body.note", locale,
                msg("height." + body.height().code(), locale),
                msg(gender, "frame." + body.frame().code(), locale),
                msg("toneNote." + prefs.tone().code(), locale));
        UserProfile profile = new UserProfile(
                name, height, weight, msg("summary.title", locale, name), bodyNote,
                gender == Gender.MEN ? MEN_PHOTO_URL : PHOTO_URL);

        return new RecommendationResult(
                lang.code(),
                gender.code(),
                profile,
                new BodyAnalysis(body.height().code(), body.frame().code(), body.focus().code(), body.bmi()),
                new PreferenceView(prefs.fit().code(), prefs.tone().code(),
                        prefs.avoid().stream().map(AvoidCategory::code).sorted().toList(), prefs.budget()),
                bestIndex,
                looks);
    }

    /** The demo name shown when no name was given, which differs per gender. */
    public String defaultName(Gender gender, Lang lang) {
        return msg(gender, "default.name", lang.locale());
    }

    private StylingLook toView(LookRecommendation rec, boolean best, BodyProfile body, Gender gender,
                               int height, int weight, Lang lang) {
        Locale locale = lang.locale();
        LookTemplate look = rec.look();
        String occasion = look.occasion().get(lang);
        List<CandidateItem> picked = rec.items();

        List<GarmentItem> items = new ArrayList<>();
        for (int i = 0; i < picked.size(); i++) {
            CandidateItem item = picked.get(i);
            ItemScore score = rec.itemScores().get(i);
            items.add(new GarmentItem(
                    look.slots().get(i).tag() + " · 0" + (i + 1),
                    item.name().get(lang),
                    item.description().get(lang),
                    item.price(),
                    formatPrice(item.price()),
                    score.reasons().stream().map(r -> msg("reason." + r.code(), locale)).toList(),
                    score.avoided()));
        }

        String colorA = picked.get(look.titleSlots().get(0)).color().en();
        String colorB = picked.get(look.titleSlots().get(1)).color().en();
        String title = look.titleWord() + " " + (colorA.equals(colorB) ? "Tonal " + colorA : colorA + " & " + colorB);

        Set<String> colors = new LinkedHashSet<>();
        picked.forEach(item -> colors.add(item.color().get(lang)));

        String frameLabel = msg(gender, "frame." + body.frame().code(), locale).toLowerCase(locale);
        String garmentSummary = msg(rec.overBudget() ? "garment.summaryOver" : "garment.summary", locale,
                String.valueOf(items.size()), formatPrice(rec.total()));

        return new StylingLook(
                look.index(),
                occasion,
                msg("card.title", locale, String.format("%02d", look.index() + 1), occasion),
                items.get(0).name() + " & " + items.get(1).name(),
                rec.match() + "%",
                look.kicker(),
                title,
                look.image(),
                look.alt().get(lang),
                msg(gender, "fitTag." + body.focus().code(), locale),
                "MATCH " + rec.match() + "%",
                msg("look.summary", locale, String.valueOf(height), String.valueOf(weight), frameLabel, look.tail().get(lang)),
                look.tip().get(lang) + " " + msg(gender, "bodyTip." + body.focus().code(), locale),
                msg("colors.label", locale, String.join(" · ", colors)),
                garmentSummary,
                rec.total(),
                rec.overBudget(),
                best,
                List.copyOf(items));
    }

    private StylePreferences toPreferences(RecommendationQuery query, Gender gender) {
        Set<AvoidCategory> avoid = EnumSet.noneOf(AvoidCategory.class);
        if (query.avoid() != null) {
            query.avoid().stream()
                    .filter(Objects::nonNull)
                    .map(code -> AvoidCategory.fromCode(code, null))
                    .filter(Objects::nonNull)
                    .filter(gender.avoidable()::contains)
                    .forEach(avoid::add);
        }
        int budget = query.budget() == null ? 0 : Math.max(0, query.budget());
        return new StylePreferences(
                Fit.fromCode(query.fit(), StylePreferences.DEFAULT.fit()),
                Tone.fromCode(query.tone(), StylePreferences.DEFAULT.tone()),
                Set.copyOf(avoid),
                budget);
    }

    private String resolveName(String rawName, Gender gender, Locale locale) {
        if (rawName == null) {
            return msg(gender, "default.name", locale);
        }
        String trimmed = rawName.strip();
        if (trimmed.isEmpty()) {
            return msg("fallback.name", locale);
        }
        return trimmed.length() > MAX_NAME_LENGTH ? trimmed.substring(0, MAX_NAME_LENGTH) : trimmed;
    }

    private static int clamp(Integer value, int min, int max, int fallback) {
        if (value == null) {
            return fallback;
        }
        return Math.max(min, Math.min(max, value));
    }

    private static String formatPrice(int price) {
        return "₩" + NumberFormat.getIntegerInstance(Locale.KOREA).format(price);
    }

    /** A message with a {@code men.}-prefixed override for men, falling back to the shared key. */
    private String msg(Gender gender, String code, Locale locale, Object... args) {
        if (gender == Gender.MEN) {
            String override = messages.getMessage("men." + code, args.length == 0 ? null : args, null, locale);
            if (override != null) {
                return override;
            }
        }
        return msg(code, locale, args);
    }

    private String msg(String code, Locale locale, Object... args) {
        return messages.getMessage(code, args.length == 0 ? null : args, locale);
    }
}
