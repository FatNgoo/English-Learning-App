package com.edu.englishapp.repository;

import android.content.Context;

import com.edu.englishapp.data.DatabaseHelper;
import com.edu.englishapp.model.FlashCard;
import com.edu.englishapp.model.Lesson;
import com.edu.englishapp.model.UserStats;

import java.util.List;

/**
 * Repository for Academy data operations.
 * Acts as a single source of truth for the ViewModel.
 */
public class AcademyRepository {

    private final DatabaseHelper dbHelper;
    private static AcademyRepository instance;

    private AcademyRepository(Context context) {
        dbHelper = DatabaseHelper.getInstance(context);
    }

    public static synchronized AcademyRepository getInstance(Context context) {
        if (instance == null) {
            instance = new AcademyRepository(context.getApplicationContext());
        }
        return instance;
    }

    // ==================== LESSON OPERATIONS ====================

    /**
     * Get all lessons with their progress.
     */
    public List<Lesson> getAllLessons() {
        return dbHelper.getAllLessons();
    }

    /**
     * Get a specific lesson by ID.
     */
    public Lesson getLessonById(int lessonId) {
        return dbHelper.getLessonById(lessonId);
    }

    // ==================== PROGRESS OPERATIONS ====================

    /**
     * Update lesson progress after completion.
     * @param lessonId The lesson ID
     * @param stars Stars earned (1-3)
     * @param completed Whether the lesson is completed
     */
    public void updateLessonProgress(int lessonId, int stars, boolean completed) {
        dbHelper.updateLessonProgress(lessonId, stars, completed);
    }

    /**
     * Complete a lesson and award rewards.
     * Awards: +5 Energy, +10 XP, 3 Stars (MVP simplification)
     */
    public void completeLesson(int lessonId) {
        // Update lesson progress with 3 stars
        updateLessonProgress(lessonId, 3, true);
        
        // Award rewards: +5 Energy, +10 XP
        addRewards(5, 10);
    }

    // ==================== USER STATS OPERATIONS ====================

    /**
     * Get current user stats.
     */
    public UserStats getUserStats() {
        return dbHelper.getUserStats();
    }

    /**
     * Update user stats directly.
     */
    public void updateUserStats(int energy, int xp) {
        dbHelper.updateUserStats(energy, xp);
    }

    /**
     * Add rewards to user stats.
     */
    public void addRewards(int energyReward, int xpReward) {
        dbHelper.addRewards(energyReward, xpReward);
    }

    // ==================== FLASHCARD OPERATIONS ====================

    /**
     * Get all flashcards for a specific lesson.
     */
    public List<FlashCard> getFlashcardsForLesson(int lessonId) {
        return dbHelper.getFlashcardsForLesson(lessonId);
    }
}
