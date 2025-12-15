package com.edu.englishapp.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.edu.englishapp.model.Lesson;
import com.edu.englishapp.model.UserStats;
import com.edu.englishapp.repository.AcademyRepository;

import java.util.List;

/**
 * ViewModel for Academy screen.
 * Manages lesson list and user stats.
 */
public class AcademyViewModel extends AndroidViewModel {

    private final AcademyRepository repository;
    private final MutableLiveData<List<Lesson>> lessonsLiveData = new MutableLiveData<>();
    private final MutableLiveData<UserStats> userStatsLiveData = new MutableLiveData<>();

    public AcademyViewModel(@NonNull Application application) {
        super(application);
        repository = AcademyRepository.getInstance(application);
        loadData();
    }

    /**
     * Load all data from repository.
     */
    public void loadData() {
        loadLessons();
        loadUserStats();
    }

    /**
     * Load lessons from repository.
     */
    public void loadLessons() {
        List<Lesson> lessons = repository.getAllLessons();
        lessonsLiveData.setValue(lessons);
    }

    /**
     * Load user stats from repository.
     */
    public void loadUserStats() {
        UserStats stats = repository.getUserStats();
        userStatsLiveData.setValue(stats);
    }

    /**
     * Get lessons LiveData for observation.
     */
    public LiveData<List<Lesson>> getLessons() {
        return lessonsLiveData;
    }

    /**
     * Get user stats LiveData for observation.
     */
    public LiveData<UserStats> getUserStats() {
        return userStatsLiveData;
    }

    /**
     * Refresh data after lesson completion.
     */
    public void refreshAfterLessonComplete() {
        loadData();
    }
}
