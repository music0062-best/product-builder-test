package com.vera.styling.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

/**
 * One recommendation served ({@code recommendation_log}): the normalized inputs, the body analysis and the best look.
 * Codes are the lowercase codes the API returns (e.g. {@code women}, {@code regular}).
 */
@Entity
@Table(name = "recommendation_log")
public class RecommendationLogEntity {

    /** Where the recommendation was served. */
    public enum Channel { PAGE, API }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** The visitor's saved profile, if any; cleared when the profile is deleted. */
    @Column(name = "profile_id")
    private UUID profileId;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Channel channel;

    @Column(nullable = false, length = 5)
    private String lang;

    @Column(nullable = false, length = 10)
    private String gender;

    @Column(name = "height_cm", nullable = false)
    private int heightCm;

    @Column(name = "weight_kg", nullable = false)
    private int weightKg;

    @Column(nullable = false, length = 10)
    private String fit;

    @Column(nullable = false, length = 10)
    private String tone;

    @Column(nullable = false, length = 100)
    private String avoid;

    @Column(nullable = false)
    private int budget;

    @Column(name = "height_class", nullable = false, length = 10)
    private String heightClass;

    @Column(name = "frame_class", nullable = false, length = 10)
    private String frameClass;

    @Column(nullable = false)
    private double bmi;

    @Column(name = "best_look_index", nullable = false)
    private int bestLookIndex;

    @Column(name = "best_match", nullable = false)
    private int bestMatch;

    @Column(name = "best_total", nullable = false)
    private int bestTotal;

    protected RecommendationLogEntity() {
    }

    public RecommendationLogEntity(UUID profileId, Instant createdAt, Channel channel, String lang, String gender,
                                   int heightCm, int weightKg, String fit, String tone, String avoid, int budget,
                                   String heightClass, String frameClass, double bmi,
                                   int bestLookIndex, int bestMatch, int bestTotal) {
        this.profileId = profileId;
        this.createdAt = createdAt;
        this.channel = channel;
        this.lang = lang;
        this.gender = gender;
        this.heightCm = heightCm;
        this.weightKg = weightKg;
        this.fit = fit;
        this.tone = tone;
        this.avoid = avoid;
        this.budget = budget;
        this.heightClass = heightClass;
        this.frameClass = frameClass;
        this.bmi = bmi;
        this.bestLookIndex = bestLookIndex;
        this.bestMatch = bestMatch;
        this.bestTotal = bestTotal;
    }

    public Long getId() { return id; }
    public UUID getProfileId() { return profileId; }
    public Instant getCreatedAt() { return createdAt; }
    public Channel getChannel() { return channel; }
    public String getLang() { return lang; }
    public String getGender() { return gender; }
    public int getHeightCm() { return heightCm; }
    public int getWeightKg() { return weightKg; }
    public String getFit() { return fit; }
    public String getTone() { return tone; }
    public String getAvoid() { return avoid; }
    public int getBudget() { return budget; }
    public String getHeightClass() { return heightClass; }
    public String getFrameClass() { return frameClass; }
    public double getBmi() { return bmi; }
    public int getBestLookIndex() { return bestLookIndex; }
    public int getBestMatch() { return bestMatch; }
    public int getBestTotal() { return bestTotal; }
}
