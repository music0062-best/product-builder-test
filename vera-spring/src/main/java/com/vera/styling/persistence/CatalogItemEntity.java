package com.vera.styling.persistence;

import com.vera.styling.domain.AvoidCategory;
import com.vera.styling.domain.BodyTrait;
import com.vera.styling.domain.Fit;
import com.vera.styling.domain.Tone;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.util.HashSet;
import java.util.Set;

/** A candidate garment for a slot ({@code catalog_item}); lower sort order wins score ties. */
@Entity
@Table(name = "catalog_item")
public class CatalogItemEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "slot_id")
    private LookSlotEntity slot;

    @Column(name = "sort_order", nullable = false)
    private int sortOrder;

    /** {@code null} for fit-neutral items such as shoes. */
    @Enumerated(EnumType.STRING)
    @Column(length = 10)
    private Fit fit;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Tone tone;

    /** KRW. */
    @Column(nullable = false)
    private int price;

    @Column(name = "name_ko", nullable = false, length = 200)
    private String nameKo;

    @Column(name = "name_en", nullable = false, length = 200)
    private String nameEn;

    @Column(name = "description_ko", nullable = false, length = 1000)
    private String descriptionKo;

    @Column(name = "description_en", nullable = false, length = 1000)
    private String descriptionEn;

    @Column(name = "color_ko", nullable = false, length = 50)
    private String colorKo;

    @Column(name = "color_en", nullable = false, length = 50)
    private String colorEn;

    @ElementCollection
    @CollectionTable(name = "catalog_item_flatter", joinColumns = @JoinColumn(name = "item_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "trait", nullable = false, length = 10)
    private Set<BodyTrait> flatters = new HashSet<>();

    @ElementCollection
    @CollectionTable(name = "catalog_item_category", joinColumns = @JoinColumn(name = "item_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, length = 10)
    private Set<AvoidCategory> categories = new HashSet<>();

    protected CatalogItemEntity() {
    }

    public Long getId() { return id; }
    public LookSlotEntity getSlot() { return slot; }
    public int getSortOrder() { return sortOrder; }
    public Fit getFit() { return fit; }
    public Tone getTone() { return tone; }
    public int getPrice() { return price; }
    public String getNameKo() { return nameKo; }
    public String getNameEn() { return nameEn; }
    public String getDescriptionKo() { return descriptionKo; }
    public String getDescriptionEn() { return descriptionEn; }
    public String getColorKo() { return colorKo; }
    public String getColorEn() { return colorEn; }
    public Set<BodyTrait> getFlatters() { return flatters; }
    public Set<AvoidCategory> getCategories() { return categories; }
}
