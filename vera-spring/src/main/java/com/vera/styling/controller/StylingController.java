package com.vera.styling.controller;

import com.vera.styling.domain.AvoidCategory;
import com.vera.styling.domain.Gender;
import com.vera.styling.domain.Lang;
import com.vera.styling.model.RecommendationQuery;
import com.vera.styling.model.RecommendationResult;
import com.vera.styling.model.StylingLook;
import com.vera.styling.persistence.RecommendationLogEntity.Channel;
import com.vera.styling.security.VeraUserDetails;
import com.vera.styling.service.LookService;
import com.vera.styling.service.ProfileService;
import com.vera.styling.service.RecommendationLogService;
import com.vera.styling.service.SeoService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Stream;

/**
 * Serves the VÉRA styling result page and the recommendation JSON API.
 *
 * <p>Both accept the same optional parameters: {@code gender, name, height, weight, fit, tone, avoid, budget}
 * (see {@link RecommendationQuery}); {@code lang=ko|en} switches the language.
 * Unparseable values are ignored and fall back to defaults.
 *
 * <p>Saved profiles: {@code POST /api/profile} (same parameters) saves the visitor's inputs under the id in the
 * {@value #PROFILE_COOKIE} cookie, and {@code GET /} without parameters then starts from them;
 * {@code DELETE /api/profile} forgets them. When signed in, the account's profile is used instead of the cookie's.
 * Recommendations computed from explicit parameters are recorded.
 */
@Controller
public class StylingController {

    public static final String PROFILE_COOKIE = "vera-profile";
    private static final Duration PROFILE_COOKIE_AGE = Duration.ofDays(365);

    private final LookService lookService;
    private final SeoService seoService;
    private final ProfileService profileService;
    private final RecommendationLogService logService;
    private final String gtmId;
    private final String adsenseClientId;

    public StylingController(
            LookService lookService,
            SeoService seoService,
            ProfileService profileService,
            RecommendationLogService logService,
            @Value("${vera.analytics.gtm-id:}") String gtmId,
            @Value("${vera.adsense.client-id:}") String adsenseClientId
    ) {
        this.lookService = lookService;
        this.seoService = seoService;
        this.profileService = profileService;
        this.logService = logService;
        this.gtmId = gtmId;
        this.adsenseClientId = adsenseClientId;
    }

    @GetMapping("/")
    public String index(@ModelAttribute("query") RecommendationQuery query,
                        BindingResult ignoredBindingErrors,
                        @RequestParam(name = "look", required = false) Integer lookIndex,
                        @CookieValue(name = PROFILE_COOKIE, required = false) String profileCookie,
                        @AuthenticationPrincipal VeraUserDetails user,
                        Locale locale,
                        Model model) {
        Lang lang = Lang.from(locale);
        UUID profileId = currentProfile(user, profileCookie);
        boolean explicit = hasInput(query);
        if (!explicit && profileId != null) {
            query = profileService.savedQuery(profileId).orElse(query);
            model.addAttribute("query", query);
        }
        RecommendationResult result = lookService.recommend(query, lang);
        if (explicit) {
            logService.record(result, Channel.PAGE, profileId);
        }
        Gender gender = Gender.fromCode(result.gender(), Gender.WOMEN);
        List<StylingLook> looks = result.looks();
        int activeIndex = lookIndex == null || lookIndex < 0 || lookIndex >= looks.size()
                ? result.bestIndex()
                : lookIndex;

        model.addAttribute("result", result);
        model.addAttribute("seo", seoService.metadata(lang));
        model.addAttribute("lang", result.lang());
        model.addAttribute("gender", result.gender());
        model.addAttribute("genders", Arrays.stream(Gender.values()).map(Gender::code).toList());
        model.addAttribute("avoidOptions", gender.avoidable().stream().map(AvoidCategory::code).toList());
        model.addAttribute("defaultName", lookService.defaultName(gender, lang));
        model.addAttribute("defaultHeight", gender.defaultHeight());
        model.addAttribute("defaultWeight", gender.defaultWeight());
        model.addAttribute("profile", result.profile());
        model.addAttribute("prefs", result.preferences());
        model.addAttribute("looks", looks);
        model.addAttribute("activeLook", looks.get(activeIndex));
        model.addAttribute("activeIndex", activeIndex);
        model.addAttribute("gtmId", gtmId);
        model.addAttribute("adsenseClientId", adsenseClientId);
        return "index";
    }

    @GetMapping("/api/recommendations")
    @ResponseBody
    public RecommendationResult recommendations(@ModelAttribute RecommendationQuery query,
                                                BindingResult ignoredBindingErrors,
                                                @CookieValue(name = PROFILE_COOKIE, required = false) String profileCookie,
                                                @AuthenticationPrincipal VeraUserDetails user,
                                                Locale locale) {
        RecommendationResult result = lookService.recommend(query, Lang.from(locale));
        logService.record(result, Channel.API, currentProfile(user, profileCookie));
        return result;
    }

    /**
     * Saves the visitor's inputs (normalized like a recommendation): into the account's profile when signed in,
     * otherwise into the cookie's profile, setting the cookie.
     */
    @PostMapping("/api/profile")
    public ResponseEntity<Void> saveProfile(@ModelAttribute RecommendationQuery query,
                                            BindingResult ignoredBindingErrors,
                                            @CookieValue(name = PROFILE_COOKIE, required = false) String profileCookie,
                                            @AuthenticationPrincipal VeraUserDetails user,
                                            Locale locale,
                                            HttpServletRequest request) {
        RecommendationResult result = lookService.recommend(query, Lang.from(locale));
        Long userId = user == null ? null : user.getId();
        UUID id = profileService.save(userId, parseId(profileCookie), query, result);
        if (userId != null) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, profileCookie(request, id.toString(), PROFILE_COOKIE_AGE).toString())
                .build();
    }

    /** Deletes the visitor's saved profile and clears the cookie; their recommendation history is kept anonymously. */
    @DeleteMapping("/api/profile")
    public ResponseEntity<Void> deleteProfile(@CookieValue(name = PROFILE_COOKIE, required = false) String profileCookie,
                                              @AuthenticationPrincipal VeraUserDetails user,
                                              HttpServletRequest request) {
        profileService.delete(currentProfile(user, profileCookie));
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, profileCookie(request, "", Duration.ZERO).toString())
                .build();
    }

    /** Looks personalized for the default profile and preferences of a gender ({@code ?gender=men}; women by default). */
    @GetMapping("/api/looks")
    @ResponseBody
    public List<StylingLook> getLooks(@RequestParam(name = "gender", required = false) String gender, Locale locale) {
        RecommendationQuery query = new RecommendationQuery(gender, null, null, null, null, null, null, null);
        return lookService.recommend(query, Lang.from(locale)).looks();
    }

    /** Id of the profile this visitor uses (see {@link ProfileService#current}), or {@code null}. */
    private UUID currentProfile(VeraUserDetails user, String cookie) {
        return profileService.current(user == null ? null : user.getId(), parseId(cookie))
                .map(p -> p.getId())
                .orElse(null);
    }

    public static UUID parseId(String cookie) {
        if (cookie == null || cookie.isBlank()) {
            return null;
        }
        try {
            return UUID.fromString(cookie.strip());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private static boolean hasInput(RecommendationQuery q) {
        return Stream.of(q.gender(), q.name(), q.height(), q.weight(), q.fit(), q.tone(), q.avoid(), q.budget())
                .anyMatch(Objects::nonNull);
    }

    private static ResponseCookie profileCookie(HttpServletRequest request, String value, Duration maxAge) {
        String path = request.getContextPath().isEmpty() ? "/" : request.getContextPath();
        return ResponseCookie.from(PROFILE_COOKIE, value)
                .path(path)
                .httpOnly(true)
                .secure(request.isSecure())
                .sameSite("Lax")
                .maxAge(maxAge)
                .build();
    }
}
