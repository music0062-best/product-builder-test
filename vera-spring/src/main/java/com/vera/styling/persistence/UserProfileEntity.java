package com.vera.styling.persistence;

import com.vera.styling.domain.Fit;
import com.vera.styling.domain.Gender;
import com.vera.styling.domain.Tone;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

/**
 * A visitor's saved measurements and preferences ({@code user_profile}). Anonymous visitors find theirs by the id in
 * the {@code vera-profile} cookie; a signed-in user's profile is linked to their account by {@code user_id}.
 */
@Entity
@Table(name = "user_profile")
public class UserProfileEntity {

    @Id
    private UUID id;

    /** As entered; {@code null} means the localized demo name. */
    @Column(length = 30)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Gender gender;

    @Column(name = "height_cm", nullable = false)
    private int heightCm;

    @Column(name = "weight_kg", nullable = false)
    private int weightKg;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Fit fit;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Tone tone;

    /** Comma-separated avoid codes, e.g. {@code knit,skirt}. */
    @Column(nullable = false, length = 100)
    private String avoid = "";

    /** KRW; 0 = no limit. */
    @Column(nullable = false)
    private int budget;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    /** Owning account; {@code null} for an anonymous profile. */
    @Column(name = "user_id")
    private Long userId;

    protected UserProfileEntity() {
    }

    public UserProfileEntity(UUID id, Instant now) {
        this.id = id;
        this.createdAt = now;
        this.updatedAt = now;
    }

    public void update(String name, Gender gender, int heightCm, int weightKg, Fit fit, Tone tone,
                       String avoid, int budget, Instant now) {
        this.name = name;
        this.gender = gender;
        this.heightCm = heightCm;
        this.weightKg = weightKg;
        this.fit = fit;
        this.tone = tone;
        this.avoid = avoid;
        this.budget = budget;
        this.updatedAt = now;
    }

    public void assignTo(Long userId) {
        this.userId = userId;
    }

    public UUID getId() { return id; }
    public String getName() { return name; }
    public Gender getGender() { return gender; }
    public int getHeightCm() { return heightCm; }
    public int getWeightKg() { return weightKg; }
    public Fit getFit() { return fit; }
    public Tone getTone() { return tone; }
    public String getAvoid() { return avoid; }
    public int getBudget() { return budget; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public Long getUserId() { return userId; }
}
