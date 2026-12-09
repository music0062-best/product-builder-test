package com.vera.styling.persistence;

import com.vera.styling.domain.Gender;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

/** A curated occasion look in the catalog ({@code look_template}). */
@Entity
@Table(name = "look_template")
public class LookTemplateEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Gender gender;

    @Column(name = "look_index", nullable = false)
    private int lookIndex;

    @Column(nullable = false, length = 100)
    private String kicker;

    @Column(name = "title_word", nullable = false, length = 50)
    private String titleWord;

    @Column(name = "title_slot_a", nullable = false)
    private int titleSlotA;

    @Column(name = "title_slot_b", nullable = false)
    private int titleSlotB;

    @Column(name = "image_url", nullable = false)
    private String imageUrl;

    @Column(name = "occasion_ko", nullable = false, length = 100)
    private String occasionKo;

    @Column(name = "occasion_en", nullable = false, length = 100)
    private String occasionEn;

    @Column(name = "alt_ko", nullable = false)
    private String altKo;

    @Column(name = "alt_en", nullable = false)
    private String altEn;

    @Column(name = "tail_ko", nullable = false, length = 1000)
    private String tailKo;

    @Column(name = "tail_en", nullable = false, length = 1000)
    private String tailEn;

    @Column(name = "tip_ko", nullable = false, length = 2000)
    private String tipKo;

    @Column(name = "tip_en", nullable = false, length = 2000)
    private String tipEn;

    @Column(nullable = false)
    private boolean active = true;

    @OneToMany(mappedBy = "look", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("sortOrder")
    private List<LookSlotEntity> slots = new ArrayList<>();

    protected LookTemplateEntity() {
    }

    public Long getId() { return id; }
    public Gender getGender() { return gender; }
    public int getLookIndex() { return lookIndex; }
    public String getKicker() { return kicker; }
    public String getTitleWord() { return titleWord; }
    public int getTitleSlotA() { return titleSlotA; }
    public int getTitleSlotB() { return titleSlotB; }
    public String getImageUrl() { return imageUrl; }
    public String getOccasionKo() { return occasionKo; }
    public String getOccasionEn() { return occasionEn; }
    public String getAltKo() { return altKo; }
    public String getAltEn() { return altEn; }
    public String getTailKo() { return tailKo; }
    public String getTailEn() { return tailEn; }
    public String getTipKo() { return tipKo; }
    public String getTipEn() { return tipEn; }
    public boolean isActive() { return active; }
    public List<LookSlotEntity> getSlots() { return slots; }
}
