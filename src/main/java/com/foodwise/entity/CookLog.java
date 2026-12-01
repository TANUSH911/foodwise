package com.foodwise.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

/** One "Cook this" event. Maps to {@code cook_log}; the items it used are in {@code cook_log_item}. */
@Entity
@Table(name = "cook_log")
public class CookLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "recipe_id", nullable = false)
    private Recipe recipe;

    @Column(nullable = false)
    private LocalDate cookedOn;

    @ManyToMany
    @JoinTable(name = "cook_log_item",
            joinColumns = @JoinColumn(name = "cook_log_id"),
            inverseJoinColumns = @JoinColumn(name = "food_item_id"))
    private Set<FoodItem> items = new HashSet<>();

    protected CookLog() {
    }

    public CookLog(Recipe recipe, LocalDate cookedOn) {
        this.recipe = recipe;
        this.cookedOn = cookedOn;
    }

    public Long getId() { return id; }
    public Recipe getRecipe() { return recipe; }
    public LocalDate getCookedOn() { return cookedOn; }
    public Set<FoodItem> getItems() { return items; }
}
