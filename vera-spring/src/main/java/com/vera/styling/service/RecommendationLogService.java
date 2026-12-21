package com.vera.styling.service;

import com.vera.styling.model.RecommendationResult;
import com.vera.styling.model.StylingLook;
import com.vera.styling.persistence.RecommendationLogEntity;
import com.vera.styling.persistence.RecommendationLogEntity.Channel;
import com.vera.styling.persistence.RecommendationLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

/**
 * Records every recommendation served, for usage statistics. Recording is best-effort: a database failure is logged
 * and never fails the recommendation itself.
 */
@Service
public class RecommendationLogService {

    private static final Logger log = LoggerFactory.getLogger(RecommendationLogService.class);

    private final RecommendationLogRepository logs;
    public RecommendationLogService(RecommendationLogRepository logs) {
        this.logs = logs;
    }

    public void record(RecommendationResult result, Channel channel, UUID profileId) {
        StylingLook best = result.looks().get(result.bestIndex());
        var prefs = result.preferences();
        var body = result.body();
        try {
            logs.save(new RecommendationLogEntity(
                    profileId,
                    Instant.now(),
                    channel,
                    result.lang(),
                    result.gender(),
                    result.profile().heightCm(),
                    result.profile().weightKg(),
                    prefs.fit(),
                    prefs.tone(),
                    String.join(",", prefs.avoid()),
                    prefs.budget(),
                    body.heightClass(),
                    body.frameClass(),
                    Math.round(body.bmi() * 100) / 100.0,
                    result.bestIndex(),
                    parsePercent(best.matchPercent()),
                    best.totalPrice()));
        } catch (DataAccessException e) {
            log.warn("Could not record recommendation", e);
        }
    }

    private static int parsePercent(String percent) {
        return Integer.parseInt(percent.replace("%", "").strip());
    }
}
