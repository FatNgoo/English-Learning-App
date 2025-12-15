package com.edu.englishapp.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.edu.englishapp.R;
import com.edu.englishapp.adapter.LessonAdapter;
import com.edu.englishapp.model.Lesson;
import com.edu.englishapp.viewmodel.AcademyViewModel;

/**
 * Academy Home Screen - displays lesson grid.
 */
public class AcademyActivity extends AppCompatActivity implements LessonAdapter.OnLessonClickListener {

    private AcademyViewModel viewModel;
    private LessonAdapter adapter;
    private TextView tvEnergy;
    private TextView tvXP;

    public static final String EXTRA_LESSON_ID = "lesson_id";
    private static final int REQUEST_LESSON = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_academy);

        initViews();
        setupRecyclerView();
        setupViewModel();
        setupClickListeners();
    }

    private void initViews() {
        tvEnergy = findViewById(R.id.tvEnergy);
        tvXP = findViewById(R.id.tvXP);
    }

    private void setupRecyclerView() {
        RecyclerView rvLessons = findViewById(R.id.rvLessons);
        
        // Grid layout with 2 columns
        GridLayoutManager layoutManager = new GridLayoutManager(this, 2);
        rvLessons.setLayoutManager(layoutManager);

        // Setup adapter
        adapter = new LessonAdapter(this, this);
        rvLessons.setAdapter(adapter);
    }

    private void setupViewModel() {
        viewModel = new ViewModelProvider(this).get(AcademyViewModel.class);

        // Observe lessons
        viewModel.getLessons().observe(this, lessons -> {
            adapter.setLessons(lessons);
        });

        // Observe user stats
        viewModel.getUserStats().observe(this, stats -> {
            if (stats != null) {
                tvEnergy.setText(String.valueOf(stats.getEnergy()));
                tvXP.setText(String.valueOf(stats.getXp()));
            }
        });
    }

    private void setupClickListeners() {
        // Back button
        ImageView btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());
    }

    @Override
    public void onLessonClick(Lesson lesson) {
        if (lesson.isUnlocked()) {
            Intent intent = new Intent(this, LessonActivity.class);
            intent.putExtra(EXTRA_LESSON_ID, lesson.getId());
            startActivityForResult(intent, REQUEST_LESSON);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_LESSON && resultCode == RESULT_OK) {
            // Refresh data after lesson completion
            viewModel.refreshAfterLessonComplete();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh data when returning to this screen
        viewModel.loadData();
    }
}
