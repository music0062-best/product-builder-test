package com.vera.styling.persistence;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

/** One position (OUTER / TOP / BOTTOM / SHOES) of a look ({@code look_slot}). */
@Entity
@Table(name = "look_slot")
public class LookSlotEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "look_id")
    private LookTemplateEntity look;

    @Column(name = "sort_order", nullable = false)
    private int sortOrder;

    @Column(nullable = false, length = 20)
    private String tag;

    @OneToMany(mappedBy = "slot", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("sortOrder")
    private List<CatalogItemEntity> items = new ArrayList<>();

    protected LookSlotEntity() {
    }

    public Long getId() { return id; }
    public LookTemplateEntity getLook() { return look; }
    public int getSortOrder() { return sortOrder; }
    public String getTag() { return tag; }
    public List<CatalogItemEntity> getItems() { return items; }
}
