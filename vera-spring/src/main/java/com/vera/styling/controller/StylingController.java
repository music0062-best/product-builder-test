package com.vera.styling.controller;

import com.vera.styling.domain.AvoidCategory;
import com.vera.styling.domain.Gender;
import com.vera.styling.domain.Lang;
import com.vera.styling.model.RecommendationQuery;
import com.vera.styling.model.RecommendationResult;
import com.vera.styling.model.StylingLook;
import com.vera.styling.service.LookService;
import com.vera.styling.service.SeoService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * Serves the VÉRA styling result page and the recommendation JSON API.
 *
 * <p>Both accept the same optional parameters: {@code gender, name, height, weight, fit, tone, avoid, budget}
 * (see {@link RecommendationQuery}); {@code lang=ko|en} switches the language.
 * Unparseable values are ignored and fall back to defaults.
 */
@Controller
public class StylingController {

    private final LookService lookService;
    private final SeoService seoService;
    private final String gtmId;
    private final String adsenseClientId;

    public StylingController(
            LookService lookService,
            SeoService seoService,
            @Value("${vera.analytics.gtm-id:}") String gtmId,
            @Value("${vera.adsense.client-id:}") String adsenseClientId
    ) {
        this.lookService = lookService;
        this.seoService = seoService;
        this.gtmId = gtmId;
        this.adsenseClientId = adsenseClientId;
    }

    @GetMapping("/")
    public String index(@ModelAttribute("query") RecommendationQuery query,
                        BindingResult ignoredBindingErrors,
                        @RequestParam(name = "look", required = false) Integer lookIndex,
                        Locale locale,
                        Model model) {
        Lang lang = Lang.from(locale);
        RecommendationResult result = lookService.recommend(query, lang);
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
                                                Locale locale) {
        return lookService.recommend(query, Lang.from(locale));
    }

    /** Looks personalized for the default profile and preferences of a gender ({@code ?gender=men}; women by default). */
    @GetMapping("/api/looks")
    @ResponseBody
    public List<StylingLook> getLooks(@RequestParam(name = "gender", required = false) String gender, Locale locale) {
        RecommendationQuery query = new RecommendationQuery(gender, null, null, null, null, null, null, null);
        return lookService.recommend(query, Lang.from(locale)).looks();
    }
}
