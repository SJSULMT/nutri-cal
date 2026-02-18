package edu.sjsu.android.nutrical.models.api;

import com.google.gson.annotations.SerializedName;

public class Nutriments {
    @SerializedName("energy-kcal_100g")
    private double energyKcal100g;

    @SerializedName("proteins_100g")
    private double proteins100g;

    @SerializedName("carbohydrates_100g")
    private double carbohydrates100g;

    @SerializedName("fat_100g")
    private double fat100g;

    @SerializedName("fiber_100g")
    private double fiber100g;

    @SerializedName("sugars_100g")
    private double sugars100g;

    @SerializedName("sodium_100g")
    private double sodium100g;

    // Per serving values
    @SerializedName("energy-kcal_serving")
    private double energyKcalServing;

    @SerializedName("proteins_serving")
    private double proteinsServing;

    @SerializedName("carbohydrates_serving")
    private double carbohydratesServing;

    @SerializedName("fat_serving")
    private double fatServing;

    @SerializedName("fiber_serving")
    private double fiberServing;

    @SerializedName("sugars_serving")
    private double sugarsServing;

    @SerializedName("sodium_serving")
    private double sodiumServing;

    // Getters and Setters
    public double getEnergyKcal100g() {
        return energyKcal100g;
    }

    public void setEnergyKcal100g(double energyKcal100g) {
        this.energyKcal100g = energyKcal100g;
    }

    public double getProteins100g() {
        return proteins100g;
    }

    public void setProteins100g(double proteins100g) {
        this.proteins100g = proteins100g;
    }

    public double getCarbohydrates100g() {
        return carbohydrates100g;
    }

    public void setCarbohydrates100g(double carbohydrates100g) {
        this.carbohydrates100g = carbohydrates100g;
    }

    public double getFat100g() {
        return fat100g;
    }

    public void setFat100g(double fat100g) {
        this.fat100g = fat100g;
    }

    public double getFiber100g() {
        return fiber100g;
    }

    public void setFiber100g(double fiber100g) {
        this.fiber100g = fiber100g;
    }

    public double getSugars100g() {
        return sugars100g;
    }

    public void setSugars100g(double sugars100g) {
        this.sugars100g = sugars100g;
    }

    public double getSodium100g() {
        return sodium100g;
    }

    public void setSodium100g(double sodium100g) {
        this.sodium100g = sodium100g;
    }

    public double getEnergyKcalServing() {
        return energyKcalServing;
    }

    public void setEnergyKcalServing(double energyKcalServing) {
        this.energyKcalServing = energyKcalServing;
    }

    public double getProteinsServing() {
        return proteinsServing;
    }

    public void setProteinsServing(double proteinsServing) {
        this.proteinsServing = proteinsServing;
    }

    public double getCarbohydratesServing() {
        return carbohydratesServing;
    }

    public void setCarbohydratesServing(double carbohydratesServing) {
        this.carbohydratesServing = carbohydratesServing;
    }

    public double getFatServing() {
        return fatServing;
    }

    public void setFatServing(double fatServing) {
        this.fatServing = fatServing;
    }

    public double getFiberServing() {
        return fiberServing;
    }

    public void setFiberServing(double fiberServing) {
        this.fiberServing = fiberServing;
    }

    public double getSugarsServing() {
        return sugarsServing;
    }

    public void setSugarsServing(double sugarsServing) {
        this.sugarsServing = sugarsServing;
    }

    public double getSodiumServing() {
        return sodiumServing;
    }

    public void setSodiumServing(double sodiumServing) {
        this.sodiumServing = sodiumServing;
    }
}
