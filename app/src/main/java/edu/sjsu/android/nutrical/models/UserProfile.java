package edu.sjsu.android.nutrical.models;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "user_profile")
public class UserProfile {
    @PrimaryKey
    private int id = 1; // Single user profile

    private double weightKg;
    private double weightLbs;
    private boolean useMetric; // true for kg, false for lbs
    private String preferredExercises; // Comma-separated list

    // Optional demographics for better BMR calculations
    private int age; // in years
    private String gender; // "male", "female", or "other"

    public UserProfile() {
        this.useMetric = true;
        this.weightKg = 70.0; // Default weight
        this.weightLbs = 154.0;
        this.age = 0; // 0 means not set
        this.gender = "";
    }

    // Convert lbs to kg
    public static double lbsToKg(double lbs) {
        return lbs * 0.453592;
    }

    // Convert kg to lbs
    public static double kgToLbs(double kg) {
        return kg * 2.20462;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public double getWeightKg() {
        return weightKg;
    }

    public void setWeightKg(double weightKg) {
        this.weightKg = weightKg;
        this.weightLbs = kgToLbs(weightKg);
    }

    public double getWeightLbs() {
        return weightLbs;
    }

    public void setWeightLbs(double weightLbs) {
        this.weightLbs = weightLbs;
        this.weightKg = lbsToKg(weightLbs);
    }

    public boolean isUseMetric() {
        return useMetric;
    }

    public void setUseMetric(boolean useMetric) {
        this.useMetric = useMetric;
    }

    public String getPreferredExercises() {
        return preferredExercises;
    }

    public void setPreferredExercises(String preferredExercises) {
        this.preferredExercises = preferredExercises;
    }

    public double getWeight() {
        return useMetric ? weightKg : weightLbs;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }
}
