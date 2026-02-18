package edu.sjsu.android.nutrical.utils;

import java.util.ArrayList;
import java.util.List;

import edu.sjsu.android.nutrical.models.Exercise;

public class ExerciseCalculator {
    private static List<Exercise> exercises;

    public static List<Exercise> getExercises() {
        if (exercises == null) {
            initializeExercises();
        }
        return exercises;
    }

    private static void initializeExercises() {
        exercises = new ArrayList<>();

        // Add exercises with their MET values based on the specification
        exercises.add(new Exercise("Running (8 mph)", 11.5, "Fast pace running"));
        exercises.add(new Exercise("Cycling", 9.5, "Moderate cycling"));
        exercises.add(new Exercise("Light Jogging (5 mph)", 6.0, "Light jogging pace"));
        exercises.add(new Exercise("Push-ups", 3.8, "Moderate effort"));
        exercises.add(new Exercise("Sit-ups", 3.8, "Moderate effort"));
        exercises.add(new Exercise("Walking (3-4 mph)", 3.5, "Brisk walking"));

        // Additional common exercises
        exercises.add(new Exercise("Swimming", 8.0, "Moderate effort"));
        exercises.add(new Exercise("Jump Rope", 12.0, "Moderate pace"));
        exercises.add(new Exercise("Burpees", 8.0, "Vigorous effort"));
        exercises.add(new Exercise("Yoga", 2.5, "Light to moderate"));
        exercises.add(new Exercise("Weight Lifting", 5.0, "Moderate effort"));
        exercises.add(new Exercise("Dancing", 4.5, "Moderate effort"));
        exercises.add(new Exercise("Hiking", 6.0, "General hiking"));
        exercises.add(new Exercise("Basketball", 6.5, "General play"));
        exercises.add(new Exercise("Soccer", 7.0, "General play"));
        exercises.add(new Exercise("Tennis", 7.3, "Singles"));
        exercises.add(new Exercise("Rowing", 7.0, "Moderate effort"));
        exercises.add(new Exercise("Elliptical", 5.0, "Moderate effort"));
    }

    public static Exercise getExerciseByName(String name) {
        for (Exercise exercise : getExercises()) {
            if (exercise.getName().equals(name)) {
                return exercise;
            }
        }
        return null;
    }

    /**
     * Calculate exercise duration needed to burn given calories (basic - no age/gender)
     * @param calories Calories to burn
     * @param weightKg User's weight in kilograms
     * @param metValue MET value of the exercise
     * @return Duration in minutes
     */
    public static double calculateDuration(double calories, double weightKg, double metValue) {
        if (metValue == 0 || weightKg == 0) {
            return 0;
        }
        // Formula: Calories = MET × Weight(kg) × Duration(hours)
        // Duration(minutes) = (Calories / (MET × Weight)) × 60
        return (calories / (metValue * weightKg)) * 60;
    }

    /**
     * Calculate exercise duration with age and gender adjustments (PERSONALIZED)
     * @param calories Calories to burn
     * @param weightKg User's weight in kilograms
     * @param metValue MET value of the exercise
     * @param age User's age (0 if not provided)
     * @param gender User's gender ("male", "female", or other)
     * @return Duration in minutes adjusted for age and gender
     */
    public static double calculateDurationPersonalized(double calories, double weightKg,
                                                       double metValue, int age, String gender) {
        if (metValue == 0 || weightKg == 0) {
            return 0;
        }

        // Base calculation
        double baseDuration = (calories / (metValue * weightKg)) * 60;

        // Apply metabolic adjustment factors
        double adjustmentFactor = getMetabolicAdjustmentFactor(age, gender);

        // Adjusted duration: Higher factor = need more time (lower metabolism)
        return baseDuration * adjustmentFactor;
    }

    /**
     * Calculate metabolic adjustment factor based on age and gender
     * @param age User's age (0 if not provided)
     * @param gender User's gender ("male", "female", or other)
     * @return Adjustment factor (1.0 = baseline, >1.0 = slower metabolism, <1.0 = faster)
     */
    private static double getMetabolicAdjustmentFactor(int age, String gender) {
        double ageFactor = getAgeFactor(age);
        double genderFactor = getGenderFactor(gender);

        // Combine factors (multiplicative effect)
        return ageFactor * genderFactor;
    }

    /**
     * Get age-based metabolic factor
     * Metabolism decreases approximately 2-3% per decade after age 20
     * @param age User's age
     * @return Age factor (1.0 for age 20-30, increases with age)
     */
    private static double getAgeFactor(int age) {
        if (age <= 0 || age < 18) {
            return 1.0; // No adjustment if age not provided or too young
        }

        if (age <= 25) {
            return 0.95; // Peak metabolism (need less time)
        } else if (age <= 35) {
            return 1.0; // Baseline
        } else if (age <= 45) {
            return 1.05; // Slight decrease
        } else if (age <= 55) {
            return 1.10; // Moderate decrease
        } else if (age <= 65) {
            return 1.15; // Noticeable decrease
        } else {
            return 1.20; // Significant decrease
        }
    }

    /**
     * Get gender-based metabolic factor
     * Men typically have 5-10% higher metabolic rate than women due to muscle mass
     * @param gender User's gender
     * @return Gender factor
     */
    private static double getGenderFactor(String gender) {
        if (gender == null || gender.isEmpty()) {
            return 1.0; // No adjustment if gender not provided
        }

        switch (gender.toLowerCase()) {
            case "male":
                return 0.95; // Higher metabolism (need less time)
            case "female":
                return 1.05; // Lower metabolism (need more time)
            default:
                return 1.0; // Neutral for "other" or unspecified
        }
    }

    /**
     * Calculate calories burned for given exercise duration
     * @param durationMinutes Duration in minutes
     * @param weightKg User's weight in kilograms
     * @param metValue MET value of the exercise
     * @return Calories burned
     */
    public static double calculateCaloriesBurned(double durationMinutes, double weightKg, double metValue) {
        // Formula: Calories = MET × Weight(kg) × Duration(hours)
        double durationHours = durationMinutes / 60.0;
        return metValue * weightKg * durationHours;
    }

    /**
     * Format duration in a human-readable format
     * @param minutes Duration in minutes
     * @return Formatted string (e.g., "1h 30min" or "45min")
     */
    public static String formatDuration(double minutes) {
        if (minutes < 1) {
            return String.format("%.0f seconds", minutes * 60);
        } else if (minutes < 60) {
            return String.format("%.0f min", minutes);
        } else {
            int hours = (int) (minutes / 60);
            int mins = (int) (minutes % 60);
            if (mins == 0) {
                return String.format("%dh", hours);
            } else {
                return String.format("%dh %dmin", hours, mins);
            }
        }
    }
}
