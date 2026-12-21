package com.vera.styling.service;

import com.vera.styling.domain.Fit;
import com.vera.styling.domain.Gender;
import com.vera.styling.domain.Tone;
import com.vera.styling.model.PreferenceView;
import com.vera.styling.model.RecommendationQuery;
import com.vera.styling.model.RecommendationResult;
import com.vera.styling.persistence.UserProfileEntity;
import com.vera.styling.persistence.UserProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Saves a visitor's measurements and preferences so a later visit can start from them: per account when signed in,
 * per browser (cookie) otherwise.
 * Values are stored as normalized by {@link LookService}, except the name, which is kept as entered
 * so an absent name keeps following the language.
 */
@Service
public class ProfileService {

    private static final int MAX_NAME_LENGTH = 30;

    private final UserProfileRepository profiles;
    public ProfileService(UserProfileRepository profiles) {
        this.profiles = profiles;
    }

    @Transactional(readOnly = true)
    public Optional<UserProfileEntity> find(UUID id) {
        return id == null ? Optional.empty() : profiles.findById(id);
    }

    /**
     * The profile this visitor uses: the account's when signed in ({@code userId} not null), otherwise the
     * anonymous profile named by the cookie. A cookie never reaches a profile that belongs to an account.
     */
    @Transactional(readOnly = true)
    public Optional<UserProfileEntity> current(Long userId, UUID cookieId) {
        return userId != null ? profiles.findByUserId(userId) : anonymous(cookieId);
    }

    /**
     * On login or signup: if the account has no profile yet, the anonymous profile from this browser's cookie
     * becomes the account's, so inputs made before signing in are kept.
     */
    @Transactional
    public void claim(Long userId, UUID cookieId) {
        if (userId == null || profiles.findByUserId(userId).isPresent()) {
            return;
        }
        anonymous(cookieId).ifPresent(p -> p.assignTo(userId));
    }

    /** The saved profile as request parameters, for rebuilding the visitor's last recommendation. */
    @Transactional(readOnly = true)
    public Optional<RecommendationQuery> savedQuery(UUID id) {
        return find(id).map(p -> new RecommendationQuery(
                p.getGender().code(),
                p.getName(),
                p.getHeightCm(),
                p.getWeightKg(),
                p.getFit().code(),
                p.getTone().code(),
                p.getAvoid().isEmpty() ? List.of() : Arrays.asList(p.getAvoid().split(",")),
                p.getBudget()));
    }

    /**
     * Saves the visitor's inputs into their {@link #current} profile, creating one if there is none: owned by the
     * account when signed in, otherwise anonymous (a {@code null} or unknown cookie id creates a new profile).
     *
     * @return the id of the saved profile
     */
    @Transactional
    public UUID save(Long userId, UUID cookieId, RecommendationQuery query, RecommendationResult result) {
        var now = Instant.now();
        UserProfileEntity profile = current(userId, cookieId).orElseGet(() -> {
            var created = new UserProfileEntity(UUID.randomUUID(), now);
            created.assignTo(userId);
            return created;
        });
        PreferenceView prefs = result.preferences();
        profile.update(
                normalizeName(query.name()),
                Gender.fromCode(result.gender(), Gender.WOMEN),
                result.profile().heightCm(),
                result.profile().weightKg(),
                Fit.fromCode(prefs.fit(), Fit.REGULAR),
                Tone.fromCode(prefs.tone(), Tone.WARM),
                String.join(",", prefs.avoid()),
                prefs.budget(),
                now);
        return profiles.save(profile).getId();
    }

    @Transactional
    public void delete(UUID id) {
        if (id != null) {
            profiles.deleteById(id);
        }
    }

    private Optional<UserProfileEntity> anonymous(UUID cookieId) {
        return find(cookieId).filter(p -> p.getUserId() == null);
    }

    private static String normalizeName(String raw) {
        if (raw == null) {
            return null;
        }
        String trimmed = raw.strip();
        return trimmed.length() > MAX_NAME_LENGTH ? trimmed.substring(0, MAX_NAME_LENGTH) : trimmed;
    }
}
