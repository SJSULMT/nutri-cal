package edu.sjsu.android.nutrical.models;

public class Exercise {
    private String name;
    private double metValue;
    private String description;
    private String iconResource;

    public Exercise(String name, double metValue, String description) {
        this.name = name;
        this.metValue = metValue;
        this.description = description;
    }

    public Exercise(String name, double metValue) {
        this(name, metValue, "");
    }

    // Calculate duration in minutes to burn given calories for a person of given weight (kg)
    public double calculateDuration(double calories, double weightKg) {
        // Formula: Calories = MET × Weight(kg) × Duration(hours)
        // Duration(hours) = Calories / (MET × Weight)
        // Duration(minutes) = (Calories / (MET × Weight)) × 60
        if (metValue == 0 || weightKg == 0) {
            return 0;
        }
        return (calories / (metValue * weightKg)) * 60;
    }

    // Getters and Setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getMetValue() {
        return metValue;
    }

    public void setMetValue(double metValue) {
        this.metValue = metValue;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getIconResource() {
        return iconResource;
    }

    public void setIconResource(String iconResource) {
        this.iconResource = iconResource;
    }
}
