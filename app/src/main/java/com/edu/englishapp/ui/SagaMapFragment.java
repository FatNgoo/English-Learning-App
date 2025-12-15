package com.edu.englishapp.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.edu.englishapp.R;
import com.edu.englishapp.adapter.SagaMapAdapter;
import com.edu.englishapp.model.SagaNode;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.List;

/**
 * SagaMapFragment - Main Classroom Saga Map screen.
 * 
 * Displays the learning progression map with lesson nodes,
 * progress summary, and next lesson card.
 * 
 * Design: Modern flat, pastel colors, kid-friendly UI.
 */
public class SagaMapFragment extends Fragment implements SagaMapAdapter.OnNodeClickListener {

    // Views - Header
    private ImageButton btnBack;
    private TextView tvTitle;
    private FrameLayout avatarContainer;
    private ImageView ivAvatar;

    // Views - Progress Card
    private ProgressBar progressBar;
    private TextView tvProgressPercent;

    // Views - Saga Map
    private RecyclerView rvSagaNodes;
    private SagaMapAdapter adapter;

    // Views - Next Lesson Card
    private TextView tvNextLessonTitle;
    private TextView tvNextLessonDesc;
    private ImageView ivNextLessonImage;
    private TextView btnPreviewFlashcards;
    private TextView btnStartLearning;

    // Views - Bottom Navigation
    private BottomNavigationView bottomNavigation;

    // Data
    private List<SagaNode> nodes;
    private SagaNode currentNode;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_saga_map, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        try {
            initViews(view);
            setupRecyclerView();
            setupClickListeners();
            loadData();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(requireContext(), "Error loading Saga Map: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();
        }
    }

    private void initViews(View view) {
        // Header
        btnBack = view.findViewById(R.id.btnBack);
        tvTitle = view.findViewById(R.id.tvTitle);
        avatarContainer = view.findViewById(R.id.avatarContainer);
        ivAvatar = view.findViewById(R.id.ivAvatar);

        // Progress Card
        progressBar = view.findViewById(R.id.progressBar);
        tvProgressPercent = view.findViewById(R.id.tvProgressPercent);

        // Saga Map
        rvSagaNodes = view.findViewById(R.id.rvSagaNodes);

        // Next Lesson Card
        tvNextLessonTitle = view.findViewById(R.id.tvNextLessonTitle);
        tvNextLessonDesc = view.findViewById(R.id.tvNextLessonDesc);
        ivNextLessonImage = view.findViewById(R.id.ivNextLessonImage);
        btnPreviewFlashcards = view.findViewById(R.id.btnPreviewFlashcards);
        btnStartLearning = view.findViewById(R.id.btnStartLearning);

        // Bottom Navigation
        bottomNavigation = view.findViewById(R.id.bottomNavigation);
    }

    private void setupRecyclerView() {
        adapter = new SagaMapAdapter(requireContext(), this);
        rvSagaNodes.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvSagaNodes.setAdapter(adapter);

        // Disable nested scrolling for smooth scroll in NestedScrollView
        rvSagaNodes.setNestedScrollingEnabled(false);
    }

    private void setupClickListeners() {
        // Back button
        btnBack.setOnClickListener(v -> {
            if (getActivity() != null) {
                getActivity().onBackPressed();
            }
        });

        // Avatar - open profile
        avatarContainer.setOnClickListener(v -> {
            Toast.makeText(requireContext(), "Opening Profile...", Toast.LENGTH_SHORT).show();
            // TODO: Navigate to profile screen
        });

        // Preview Flashcards button
        btnPreviewFlashcards.setOnClickListener(v -> {
            if (currentNode != null) {
                Toast.makeText(requireContext(), 
                        "Preview: " + currentNode.getTitle(), Toast.LENGTH_SHORT).show();
                // TODO: Open flashcard preview
            }
        });

        // Start Learning button
        btnStartLearning.setOnClickListener(v -> {
            if (currentNode != null) {
                startLesson(currentNode);
            }
        });

        // Bottom Navigation
        bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                Toast.makeText(requireContext(), "Home", Toast.LENGTH_SHORT).show();
                return true;
            } else if (itemId == R.id.nav_lessons) {
                // Already on lessons
                return true;
            } else if (itemId == R.id.nav_games) {
                Toast.makeText(requireContext(), "Games", Toast.LENGTH_SHORT).show();
                return true;
            } else if (itemId == R.id.nav_profile) {
                Toast.makeText(requireContext(), "Profile", Toast.LENGTH_SHORT).show();
                return true;
            }
            return false;
        });

        // Set default selected item
        bottomNavigation.setSelectedItemId(R.id.nav_lessons);
    }

    private void loadData() {
        // Load sample nodes (in real app, load from database)
        nodes = SagaNode.createSampleNodes();
        adapter.setNodes(nodes);

        // Find current node for next lesson card
        findCurrentNode();

        // Update progress
        updateProgress();

        // Update next lesson card
        updateNextLessonCard();
    }

    private void findCurrentNode() {
        for (SagaNode node : nodes) {
            if (node.isCurrent()) {
                currentNode = node;
                return;
            }
        }
        // If no current node, find first unlocked
        for (SagaNode node : nodes) {
            if (node.isUnlocked() && !node.isCompleted()) {
                currentNode = node;
                return;
            }
        }
    }

    private void updateProgress() {
        int completed = 0;
        for (SagaNode node : nodes) {
            if (node.isCompleted()) {
                completed++;
            }
        }

        int total = nodes.size();
        int percent = total > 0 ? (completed * 100) / total : 0;

        progressBar.setProgress(percent);
        tvProgressPercent.setText(percent + "%");
    }

    private void updateNextLessonCard() {
        if (currentNode != null) {
            // Set title based on node type and title
            String lessonType = getNodeTypeName(currentNode.getType());
            tvNextLessonTitle.setText(lessonType + " – Animals");

            // Set description
            String description = getNodeDescription(currentNode.getType());
            tvNextLessonDesc.setText(description);

            // Set illustration (placeholder for now)
            ivNextLessonImage.setImageResource(R.drawable.ic_animals_placeholder);
        }
    }

    private String getNodeTypeName(int type) {
        switch (type) {
            case SagaNode.TYPE_VOCABULARY:
                return "Vocabulary";
            case SagaNode.TYPE_FLASHCARD:
                return "Flashcards";
            case SagaNode.TYPE_SENTENCE:
                return "Sentence";
            case SagaNode.TYPE_QUIZ:
                return "Mini Quiz";
            default:
                return "Lesson";
        }
    }

    private String getNodeDescription(int type) {
        switch (type) {
            case SagaNode.TYPE_VOCABULARY:
                return "Learn 10 new animal words with fun pictures and sounds!";
            case SagaNode.TYPE_FLASHCARD:
                return "Practice with colorful flashcards and remember all the words!";
            case SagaNode.TYPE_SENTENCE:
                return "Build fun sentences using the words you learned!";
            case SagaNode.TYPE_QUIZ:
                return "Test your knowledge with a fun quiz and earn stars!";
            default:
                return "Continue your learning adventure!";
        }
    }

    /**
     * Start the lesson for the given node.
     */
    private void startLesson(SagaNode node) {
        Toast.makeText(requireContext(), 
                "Starting: " + node.getTitle(), Toast.LENGTH_SHORT).show();

        // Navigate to lesson activity
        try {
            Intent intent = new Intent(requireContext(), LessonActivity.class);
            intent.putExtra("lesson_id", node.getLessonId());
            intent.putExtra("lesson_type", node.getType());
            startActivity(intent);
        } catch (Exception e) {
            // LessonActivity might not handle these extras yet
            e.printStackTrace();
        }
    }

    // ==================== OnNodeClickListener Implementation ====================

    @Override
    public void onNodeClick(SagaNode node) {
        startLesson(node);
    }

    @Override
    public void onLockedNodeClick(SagaNode node) {
        // Friendly message for locked nodes (no punishment UX)
        Toast.makeText(requireContext(),
                "Complete the previous lesson to unlock! 🌟",
                Toast.LENGTH_SHORT).show();
    }

    // ==================== Public Methods for External Use ====================

    /**
     * Refresh the data (call after completing a lesson).
     */
    public void refreshData() {
        loadData();
    }

    /**
     * Mark a node as completed and unlock the next one.
     */
    public void completeNode(int nodeId, int starsEarned) {
        for (int i = 0; i < nodes.size(); i++) {
            SagaNode node = nodes.get(i);
            if (node.getId() == nodeId) {
                node.setState(SagaNode.STATE_COMPLETED);
                node.setStarsEarned(starsEarned);

                // Unlock next node
                if (i + 1 < nodes.size()) {
                    nodes.get(i + 1).setState(SagaNode.STATE_CURRENT);
                }

                adapter.notifyDataSetChanged();
                updateProgress();
                findCurrentNode();
                updateNextLessonCard();
                break;
            }
        }
    }
}
