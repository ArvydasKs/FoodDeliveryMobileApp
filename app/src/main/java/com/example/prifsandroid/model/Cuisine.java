package com.example.prifsandroid.model;

import com.google.gson.annotations.SerializedName;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class Cuisine {
    private int id;
    private String name;
    private String ingredients;
    private Double price;
    private List<Allergen> allergens;
    @SerializedName("spicy")
    private boolean isSpicy;
    @SerializedName("vegan")
    private boolean isVegan;

    public Cuisine(String name, String ingredients, Double price, List<Allergen> allergens, boolean isSpicy, boolean isVegan) {
        this.name = name;
        this.ingredients = ingredients;
        this.price = price;
        this.allergens = allergens;
        this.isSpicy = isSpicy;
        this.isVegan = isVegan;
    }

    @Override
    public String toString() {
        return name + " - " + price;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getIngredients() {
        return ingredients;
    }

    public Double getPrice() {
        return price;
    }

    public List<Allergen> getAllergens() {
        return allergens;
    }

    public boolean isSpicy() {
        return isSpicy;
    }

    public boolean isVegan() {
        return isVegan;
    }
}
