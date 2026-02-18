package edu.sjsu.android.nutrical.utils;

import android.content.Context;
import android.content.SharedPreferences;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import edu.sjsu.android.nutrical.R;
import edu.sjsu.android.nutrical.models.Achievement;

public class GamificationManager {
    private static final String PREFS_NAME = "NutriCalGamification";
    private static final String KEY_TOTAL_SCANS = "total_scans";
    private static final String KEY_TOTAL_COMPARISONS = "total_comparisons";
    private static final String KEY_HEALTHY_CHOICES = "healthy_choices";
    private static final String KEY_CURRENT_STREAK = "current_streak";
    private static final String KEY_BEST_STREAK = "best_streak";
    private static final String KEY_LAST_SCAN_DATE = "last_scan_date";

    private SharedPreferences prefs;
    private Context context;

    public GamificationManager(Context context) {
        this.context = context.getApplicationContext();
        this.prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    // Track scan action and return newly unlocked achievements
    public List<Achievement> trackScan() {
        List<Achievement> beforeAchievements = getAllAchievements();
        int totalScans = prefs.getInt(KEY_TOTAL_SCANS, 0);
        prefs.edit().putInt(KEY_TOTAL_SCANS, totalScans + 1).apply();
        updateStreak();
        return getNewlyUnlockedAchievements(beforeAchievements);
    }

    // Track comparison and return newly unlocked achievements
    public List<Achievement> trackComparison() {
        List<Achievement> beforeAchievements = getAllAchievements();
        int totalComparisons = prefs.getInt(KEY_TOTAL_COMPARISONS, 0);
        prefs.edit().putInt(KEY_TOTAL_COMPARISONS, totalComparisons + 1).apply();
        return getNewlyUnlockedAchievements(beforeAchievements);
    }

    // Track healthy choice and return newly unlocked achievements
    public List<Achievement> trackHealthyChoice() {
        List<Achievement> beforeAchievements = getAllAchievements();
        int healthyChoices = prefs.getInt(KEY_HEALTHY_CHOICES, 0);
        prefs.edit().putInt(KEY_HEALTHY_CHOICES, healthyChoices + 1).apply();
        return getNewlyUnlockedAchievements(beforeAchievements);
    }

    // Helper to find newly unlocked achievements
    private List<Achievement> getNewlyUnlockedAchievements(List<Achievement> beforeAchievements) {
        List<Achievement> afterAchievements = getAllAchievements();
        List<Achievement> newlyUnlocked = new ArrayList<>();

        for (int i = 0; i < afterAchievements.size(); i++) {
            Achievement after = afterAchievements.get(i);
            Achievement before = beforeAchievements.get(i);

            if (after.isUnlocked() && !before.isUnlocked()) {
                newlyUnlocked.add(after);
            }
        }

        return newlyUnlocked;
    }

    // Update daily streak
    private void updateStreak() {
        String today = getTodayDate();
        String lastScanDate = prefs.getString(KEY_LAST_SCAN_DATE, "");

        if (lastScanDate.equals(today)) {
            // Already scanned today, no change
            return;
        }

        int currentStreak = prefs.getInt(KEY_CURRENT_STREAK, 0);

        if (isYesterday(lastScanDate)) {
            // Continuing streak
            currentStreak++;
        } else if (lastScanDate.isEmpty()) {
            // First ever scan
            currentStreak = 1;
        } else {
            // Streak broken, restart
            currentStreak = 1;
        }

        // Update current streak
        prefs.edit()
                .putInt(KEY_CURRENT_STREAK, currentStreak)
                .putString(KEY_LAST_SCAN_DATE, today)
                .apply();

        // Update best streak if needed
        int bestStreak = prefs.getInt(KEY_BEST_STREAK, 0);
        if (currentStreak > bestStreak) {
            prefs.edit().putInt(KEY_BEST_STREAK, currentStreak).apply();
        }
    }

    private String getTodayDate() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        return sdf.format(new Date());
    }

    private boolean isYesterday(String dateString) {
        if (dateString.isEmpty()) return false;
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            Date lastDate = sdf.parse(dateString);
            Date yesterday = new Date(System.currentTimeMillis() - 24 * 60 * 60 * 1000);
            String yesterdayString = sdf.format(yesterday);
            return dateString.equals(yesterdayString);
        } catch (Exception e) {
            return false;
        }
    }

    // Get current stats
    public int getTotalScans() {
        return prefs.getInt(KEY_TOTAL_SCANS, 0);
    }

    public int getTotalComparisons() {
        return prefs.getInt(KEY_TOTAL_COMPARISONS, 0);
    }

    public int getHealthyChoices() {
        return prefs.getInt(KEY_HEALTHY_CHOICES, 0);
    }

    public int getCurrentStreak() {
        return prefs.getInt(KEY_CURRENT_STREAK, 0);
    }

    public int getBestStreak() {
        return prefs.getInt(KEY_BEST_STREAK, 0);
    }

    // Get all achievements
    public List<Achievement> getAllAchievements() {
        List<Achievement> achievements = new ArrayList<>();

        // Scan achievements
        achievements.add(createAchievement("first_scan", "First Scan",
                "Scan your first product", R.drawable.ic_fitness, 1, "scan", getTotalScans()));
        achievements.add(createAchievement("scan_10", "Scanner Novice",
                "Scan 10 products", R.drawable.ic_fitness, 10, "scan", getTotalScans()));
        achievements.add(createAchievement("scan_50", "Scanner Expert",
                "Scan 50 products", R.drawable.ic_fitness, 50, "scan", getTotalScans()));
        achievements.add(createAchievement("scan_100", "Century Scans",
                "Scan 100 products", R.drawable.ic_fitness, 100, "scan", getTotalScans()));

        // Streak achievements
        achievements.add(createAchievement("streak_3", "Three Day Streak",
                "Scan products for 3 days in a row", R.drawable.ic_fitness, 3, "streak", getCurrentStreak()));
        achievements.add(createAchievement("streak_7", "Week Warrior",
                "Scan products for 7 days in a row", R.drawable.ic_fitness, 7, "streak", getCurrentStreak()));
        achievements.add(createAchievement("streak_30", "Monthly Master",
                "Scan products for 30 days in a row", R.drawable.ic_fitness, 30, "streak", getCurrentStreak()));

        // Comparison achievements
        achievements.add(createAchievement("compare_5", "Comparison Curious",
                "Compare 5 products", R.drawable.ic_fitness, 5, "comparison", getTotalComparisons()));
        achievements.add(createAchievement("compare_25", "Wise Shopper",
                "Compare 25 products", R.drawable.ic_fitness, 25, "comparison", getTotalComparisons()));

        // Healthy choice achievements
        achievements.add(createAchievement("healthy_10", "Health Conscious",
                "Choose 10 healthier alternatives", R.drawable.ic_fitness, 10, "health", getHealthyChoices()));
        achievements.add(createAchievement("healthy_50", "Nutrition Champion",
                "Choose 50 healthier alternatives", R.drawable.ic_fitness, 50, "health", getHealthyChoices()));

        return achievements;
    }

    private Achievement createAchievement(String id, String title, String description,
                                         int icon, int target, String category, int currentProgress) {
        Achievement achievement = new Achievement(id, title, description, icon, target, category);
        achievement.setProgress(currentProgress);
        return achievement;
    }

    // Get unlocked achievements count
    public int getUnlockedAchievementsCount() {
        int count = 0;
        for (Achievement achievement : getAllAchievements()) {
            if (achievement.isUnlocked()) {
                count++;
            }
        }
        return count;
    }

    // Get total achievements count
    public int getTotalAchievementsCount() {
        return getAllAchievements().size();
    }
}
