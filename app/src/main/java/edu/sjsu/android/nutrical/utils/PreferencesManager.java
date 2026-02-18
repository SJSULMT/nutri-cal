package edu.sjsu.android.nutrical.utils;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Manager class for app preferences and settings
 */
public class PreferencesManager {
    private static final String PREF_NAME = "NutriCalPreferences";
    private static final String KEY_ONBOARDING_COMPLETE = "onboarding_complete";
    private static final String KEY_DARK_MODE = "dark_mode_enabled";

    private final SharedPreferences preferences;

    public PreferencesManager(Context context) {
        preferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    /**
     * Check if user has completed onboarding
     */
    public boolean isOnboardingComplete() {
        return preferences.getBoolean(KEY_ONBOARDING_COMPLETE, false);
    }

    /**
     * Mark onboarding as complete
     */
    public void setOnboardingComplete(boolean complete) {
        preferences.edit()
                .putBoolean(KEY_ONBOARDING_COMPLETE, complete)
                .apply();
    }

    /**
     * Check if dark mode is enabled
     */
    public boolean isDarkModeEnabled() {
        return preferences.getBoolean(KEY_DARK_MODE, false);
    }

    /**
     * Set dark mode preference
     */
    public void setDarkModeEnabled(boolean enabled) {
        preferences.edit()
                .putBoolean(KEY_DARK_MODE, enabled)
                .apply();
    }

    /**
     * Clear all preferences (for testing/debugging)
     */
    public void clearAll() {
        preferences.edit().clear().apply();
    }
}
