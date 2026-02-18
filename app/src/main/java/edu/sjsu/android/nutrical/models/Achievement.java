package edu.sjsu.android.nutrical.models;

public class Achievement {
    private String id;
    private String title;
    private String description;
    private int iconResource;
    private boolean unlocked;
    private int progress;
    private int target;
    private String category; // scan, health, streak, comparison

    public Achievement(String id, String title, String description, int iconResource,
                      int target, String category) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.iconResource = iconResource;
        this.target = target;
        this.category = category;
        this.unlocked = false;
        this.progress = 0;
    }

    // Getters and setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getIconResource() { return iconResource; }
    public void setIconResource(int iconResource) { this.iconResource = iconResource; }

    public boolean isUnlocked() { return unlocked; }
    public void setUnlocked(boolean unlocked) { this.unlocked = unlocked; }

    public int getProgress() { return progress; }
    public void setProgress(int progress) {
        this.progress = progress;
        if (progress >= target) {
            this.unlocked = true;
        }
    }

    public int getTarget() { return target; }
    public void setTarget(int target) { this.target = target; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public int getProgressPercentage() {
        if (target == 0) return 0;
        return (int) ((progress / (float) target) * 100);
    }
}
