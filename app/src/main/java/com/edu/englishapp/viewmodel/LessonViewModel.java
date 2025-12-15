package com.edu.englishapp.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.edu.englishapp.model.FlashCard;
import com.edu.englishapp.model.Lesson;
import com.edu.englishapp.model.UserStats;
import com.edu.englishapp.repository.AcademyRepository;

import java.util.List;

/**
 * ViewModel for Lesson Activity screen.
 * Manages flashcards and lesson completion.
 */
public class LessonViewModel extends AndroidViewModel {

    private final AcademyRepository repository;
    private final MutableLiveData<Lesson> lessonLiveData = new MutableLiveData<>();
    private final MutableLiveData<List<FlashCard>> flashcardsLiveData = new MutableLiveData<>();
    private final MutableLiveData<Integer> currentCardIndex = new MutableLiveData<>(0);
    private final MutableLiveData<Boolean> lessonCompleted = new MutableLiveData<>(false);
    private final MutableLiveData<UserStats> rewardStats = new MutableLiveData<>();

    private int lessonId;
    private int correctAnswers = 0;
    private int totalCards = 0;

    public LessonViewModel(@NonNull Application application) {
        super(application);
        repository = AcademyRepository.getInstance(application);
    }

    /**
     * Initialize the lesson with given ID.
     */
    public void initLesson(int lessonId) {
        this.lessonId = lessonId;
        this.correctAnswers = 0;
        
        // Load lesson details
        Lesson lesson = repository.getLessonById(lessonId);
        lessonLiveData.setValue(lesson);

        // Load flashcards
        List<FlashCard> flashcards = repository.getFlashcardsForLesson(lessonId);
        this.totalCards = flashcards.size();
        flashcardsLiveData.setValue(flashcards);
        
        // Reset state
        currentCardIndex.setValue(0);
        lessonCompleted.setValue(false);
    }

    /**
     * Get current flashcard.
     */
    public FlashCard getCurrentCard() {
        List<FlashCard> cards = flashcardsLiveData.getValue();
        Integer index = currentCardIndex.getValue();
        if (cards != null && index != null && index < cards.size()) {
            return cards.get(index);
        }
        return null;
    }

    /**
     * Check if answer is correct and move to next card.
     * @param selectedIndex The selected option index
     * @return true if correct, false otherwise
     */
    public boolean checkAnswer(int selectedIndex) {
        FlashCard currentCard = getCurrentCard();
        if (currentCard == null) return false;

        boolean isCorrect = (selectedIndex == currentCard.getCorrectIndex());
        if (isCorrect) {
            correctAnswers++;
        }
        return isCorrect;
    }

    /**
     * Move to next card or complete lesson.
     */
    public void moveToNextCard() {
        Integer index = currentCardIndex.getValue();
        List<FlashCard> cards = flashcardsLiveData.getValue();
        
        if (index != null && cards != null) {
            if (index + 1 < cards.size()) {
                currentCardIndex.setValue(index + 1);
            } else {
                // Lesson completed
                completeLesson();
            }
        }
    }

    /**
     * Complete the lesson and award rewards.
     */
    private void completeLesson() {
        // Get stats before completion
        UserStats beforeStats = repository.getUserStats();
        
        // Complete lesson in repository (+5 Energy, +10 XP, 3 Stars)
        repository.completeLesson(lessonId);
        
        // Get stats after completion
        UserStats afterStats = repository.getUserStats();
        rewardStats.setValue(afterStats);
        
        lessonCompleted.setValue(true);
    }

    /**
     * Get progress percentage.
     */
    public int getProgressPercentage() {
        Integer index = currentCardIndex.getValue();
        if (index != null && totalCards > 0) {
            return (int) (((float) (index + 1) / totalCards) * 100);
        }
        return 0;
    }

    // LiveData getters
    public LiveData<Lesson> getLesson() {
        return lessonLiveData;
    }

    public LiveData<List<FlashCard>> getFlashcards() {
        return flashcardsLiveData;
    }

    public LiveData<Integer> getCurrentCardIndex() {
        return currentCardIndex;
    }

    public LiveData<Boolean> getLessonCompleted() {
        return lessonCompleted;
    }

    public LiveData<UserStats> getRewardStats() {
        return rewardStats;
    }

    public int getCorrectAnswers() {
        return correctAnswers;
    }

    public int getTotalCards() {
        return totalCards;
    }
}
