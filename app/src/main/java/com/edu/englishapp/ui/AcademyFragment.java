package com.edu.englishapp.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.edu.englishapp.R;
import com.edu.englishapp.adapter.SagaLessonAdapter;
import com.edu.englishapp.data.DatabaseHelper;
import com.edu.englishapp.model.Lesson;
import com.edu.englishapp.model.UserStats;

import java.util.List;

/**
 * Academy Fragment - Saga Map style lesson list.
 */
public class AcademyFragment extends Fragment implements SagaLessonAdapter.OnLessonClickListener {

    private RecyclerView rvLessons;
    private TextView tvEnergy;
    private TextView tvXP;
    private SagaLessonAdapter adapter;
    private DatabaseHelper dbHelper;

    public static final String EXTRA_LESSON_ID = "lesson_id";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_academy, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        try {
            dbHelper = DatabaseHelper.getInstance(requireContext());
            initViews(view);
            setupRecyclerView();
            loadData();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(requireContext(), "Error loading Academy: " + e.getMessage(), 
                    Toast.LENGTH_LONG).show();
        }
    }

    private void initViews(View view) {
        rvLessons = view.findViewById(R.id.rvLessons);
        tvEnergy = view.findViewById(R.id.tvEnergy);
        tvXP = view.findViewById(R.id.tvXP);
        
        if (rvLessons == null || tvEnergy == null || tvXP == null) {
            throw new RuntimeException("Views not found! Check layout IDs.");
        }
    }

    private void setupRecyclerView() {
        // Vertical layout for Saga Map style
        LinearLayoutManager layoutManager = new LinearLayoutManager(requireContext());
        rvLessons.setLayoutManager(layoutManager);

        adapter = new SagaLessonAdapter(requireContext(), this);
        rvLessons.setAdapter(adapter);
    }

    private void loadData() {
        try {
            // Load lessons
            List<Lesson> lessons = dbHelper.getAllLessons();
            if (lessons != null && !lessons.isEmpty()) {
                adapter.setLessons(lessons);
            } else {
                Toast.makeText(requireContext(), "No lessons found. Check database.", 
                        Toast.LENGTH_LONG).show();
            }

            // Load user stats
            updateStats();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(requireContext(), "Error loading data: " + e.getMessage(), 
                    Toast.LENGTH_LONG).show();
        }
    }

    private void updateStats() {
        UserStats stats = dbHelper.getUserStats();
        if (stats != null) {
            tvEnergy.setText(String.valueOf(stats.getEnergy()));
            tvXP.setText(String.valueOf(stats.getXp()));
        }
    }

    public void refreshData() {
        if (dbHelper != null) {
            loadData();
        }
    }

    @Override
    public void onLessonClick(Lesson lesson) {
        if (lesson.isUnlocked()) {
            Intent intent = new Intent(requireContext(), LessonActivity.class);
            intent.putExtra(EXTRA_LESSON_ID, lesson.getId());
            startActivity(intent);
        } else {
            Toast.makeText(requireContext(), 
                    "🔒 Complete previous lessons to unlock!", 
                    Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshData();
    }
}
