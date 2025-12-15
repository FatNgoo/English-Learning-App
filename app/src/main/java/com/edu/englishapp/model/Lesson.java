package com.edu.englishapp.model;

/**
 * Represents a lesson in the Academy.
 */
public class Lesson {
    private int id;
    private String title;
    private String iconName;
    private boolean isUnlocked;
    private int stars;
    private boolean completed;

    public Lesson() {}

    public Lesson(int id, String title, String iconName, boolean isUnlocked) {
        this.id = id;
        this.title = title;
        this.iconName = iconName;
        this.isUnlocked = isUnlocked;
        this.stars = 0;
        this.completed = false;
    }

    // Getters
    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getIconName() { return iconName; }
    public boolean isUnlocked() { return isUnlocked; }
    public int getStars() { return stars; }
    public boolean isCompleted() { return completed; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setTitle(String title) { this.title = title; }
    public void setIconName(String iconName) { this.iconName = iconName; }
    public void setUnlocked(boolean unlocked) { isUnlocked = unlocked; }
    public void setStars(int stars) { this.stars = stars; }
    public void setCompleted(boolean completed) { this.completed = completed; }
}
