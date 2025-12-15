package com.edu.englishapp.ui;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.edu.englishapp.R;
import com.edu.englishapp.model.FlashCard;
import com.edu.englishapp.viewmodel.LessonViewModel;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Lesson Activity - displays flashcards and quiz.
 */
public class LessonActivity extends AppCompatActivity {

    private LessonViewModel viewModel;
    
    // Views
    private TextView tvLessonTitle;
    private TextView tvProgress;
    private ProgressBar progressBar;
    private ImageView ivFlashcardImage;
    private TextView tvWord;
    private Button btnOption1;
    private Button btnOption2;
    private Button btnOption3;
    private LinearLayout llFlashcardContent;
    private LinearLayout llCompletionOverlay;
    private FrameLayout flFeedback;
    private TextView tvFeedback;
    private Button btnContinue;
    private ImageView btnBack;

    private Handler handler = new Handler(Looper.getMainLooper());
    private boolean isProcessing = false;

    // Map image resource names to drawable IDs
    private static final Map<String, Integer> IMAGE_MAP = new HashMap<>();
    static {
        IMAGE_MAP.put("ic_animal_cat", R.drawable.ic_animal_cat);
        IMAGE_MAP.put("ic_animal_dog", R.drawable.ic_animal_dog);
        IMAGE_MAP.put("ic_animal_bird", R.drawable.ic_animal_bird);
        IMAGE_MAP.put("ic_color_red", R.drawable.ic_color_red);
        IMAGE_MAP.put("ic_color_blue", R.drawable.ic_color_blue);
        IMAGE_MAP.put("ic_color_green", R.drawable.ic_color_green);
        IMAGE_MAP.put("ic_fruit_apple", R.drawable.ic_fruit_apple);
        IMAGE_MAP.put("ic_fruit_banana", R.drawable.ic_fruit_banana);
        IMAGE_MAP.put("ic_fruit_orange", R.drawable.ic_fruit_orange);
        IMAGE_MAP.put("ic_number_one", R.drawable.ic_number_one);
        IMAGE_MAP.put("ic_number_two", R.drawable.ic_number_two);
        IMAGE_MAP.put("ic_number_three", R.drawable.ic_number_three);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lesson);

        initViews();
        setupViewModel();
        setupClickListeners();

        // Get lesson ID from intent
        int lessonId = getIntent().getIntExtra(AcademyFragment.EXTRA_LESSON_ID, 1);
        viewModel.initLesson(lessonId);
    }

    private void initViews() {
        tvLessonTitle = findViewById(R.id.tvLessonTitle);
        tvProgress = findViewById(R.id.tvProgress);
        progressBar = findViewById(R.id.progressBar);
        ivFlashcardImage = findViewById(R.id.ivFlashcardImage);
        tvWord = findViewById(R.id.tvWord);
        btnOption1 = findViewById(R.id.btnOption1);
        btnOption2 = findViewById(R.id.btnOption2);
        btnOption3 = findViewById(R.id.btnOption3);
        llFlashcardContent = findViewById(R.id.llFlashcardContent);
        llCompletionOverlay = findViewById(R.id.llCompletionOverlay);
        flFeedback = findViewById(R.id.flFeedback);
        tvFeedback = findViewById(R.id.tvFeedback);
        btnContinue = findViewById(R.id.btnContinue);
        btnBack = findViewById(R.id.btnBack);
    }

    private void setupViewModel() {
        viewModel = new ViewModelProvider(this).get(LessonViewModel.class);

        // Observe lesson
        viewModel.getLesson().observe(this, lesson -> {
            if (lesson != null) {
                tvLessonTitle.setText(lesson.getTitle());
            }
        });

        // Observe current card index
        viewModel.getCurrentCardIndex().observe(this, index -> {
            updateUI();
        });

        // Observe lesson completion
        viewModel.getLessonCompleted().observe(this, completed -> {
            if (completed) {
                showCompletionOverlay();
            }
        });
    }

    private void setupClickListeners() {
        // Back button
        btnBack.setOnClickListener(v -> finish());

        // Option buttons
        View.OnClickListener optionClickListener = v -> {
            if (isProcessing) return;
            
            int selectedIndex = -1;
            if (v == btnOption1) selectedIndex = 0;
            else if (v == btnOption2) selectedIndex = 1;
            else if (v == btnOption3) selectedIndex = 2;

            if (selectedIndex >= 0) {
                handleAnswer(selectedIndex, (Button) v);
            }
        };

        btnOption1.setOnClickListener(optionClickListener);
        btnOption2.setOnClickListener(optionClickListener);
        btnOption3.setOnClickListener(optionClickListener);

        // Continue button
        btnContinue.setOnClickListener(v -> {
            setResult(RESULT_OK);
            finish();
        });
    }

    private void updateUI() {
        FlashCard card = viewModel.getCurrentCard();
        if (card == null) return;

        // Update progress
        int currentIndex = viewModel.getCurrentCardIndex().getValue() != null 
                ? viewModel.getCurrentCardIndex().getValue() + 1 : 1;
        int total = viewModel.getTotalCards();
        tvProgress.setText(currentIndex + "/" + total);
        progressBar.setProgress(viewModel.getProgressPercentage());

        // Update flashcard image
        Integer imageRes = IMAGE_MAP.get(card.getImageResource());
        if (imageRes != null) {
            ivFlashcardImage.setImageResource(imageRes);
        } else {
            ivFlashcardImage.setImageResource(R.drawable.ic_placeholder);
        }

        // Update word display (hide for quiz mode)
        tvWord.setText("?");

        // Update options
        String[] options = card.getOptions();
        if (options != null && options.length >= 3) {
            btnOption1.setText(options[0]);
            btnOption2.setText(options[1]);
            btnOption3.setText(options[2]);
        }

        // Reset button colors
        resetButtonColors();
    }

    private void handleAnswer(int selectedIndex, Button selectedButton) {
        isProcessing = true;

        boolean isCorrect = viewModel.checkAnswer(selectedIndex);

        if (isCorrect) {
            // Show correct feedback
            selectedButton.setBackgroundColor(getResources().getColor(R.color.option_correct, null));
            showFeedback(true);

            handler.postDelayed(() -> {
                hideFeedback();
                viewModel.moveToNextCard();
                isProcessing = false;
            }, 1000);

        } else {
            // Show wrong feedback
            selectedButton.setBackgroundColor(getResources().getColor(R.color.option_wrong, null));
            showFeedback(false);

            // Highlight correct answer
            FlashCard card = viewModel.getCurrentCard();
            if (card != null) {
                highlightCorrectAnswer(card.getCorrectIndex());
            }

            handler.postDelayed(() -> {
                hideFeedback();
                resetButtonColors();
                isProcessing = false;
            }, 1500);
        }
    }

    private void showFeedback(boolean isCorrect) {
        flFeedback.setVisibility(View.VISIBLE);
        if (isCorrect) {
            tvFeedback.setText("✓");
            tvFeedback.setTextColor(getResources().getColor(R.color.correct_green, null));
        } else {
            tvFeedback.setText("✗");
            tvFeedback.setTextColor(getResources().getColor(R.color.wrong_red, null));
        }

        // Animate
        Animation scaleUp = AnimationUtils.loadAnimation(this, android.R.anim.fade_in);
        tvFeedback.startAnimation(scaleUp);
    }

    private void hideFeedback() {
        flFeedback.setVisibility(View.GONE);
    }

    private void highlightCorrectAnswer(int correctIndex) {
        Button correctButton = null;
        switch (correctIndex) {
            case 0: correctButton = btnOption1; break;
            case 1: correctButton = btnOption2; break;
            case 2: correctButton = btnOption3; break;
        }
        if (correctButton != null) {
            correctButton.setBackgroundColor(getResources().getColor(R.color.option_correct, null));
        }
    }

    private void resetButtonColors() {
        btnOption1.setBackgroundResource(R.drawable.bg_option_button);
        btnOption2.setBackgroundResource(R.drawable.bg_option_button);
        btnOption3.setBackgroundResource(R.drawable.bg_option_button);
    }

    private void showCompletionOverlay() {
        llFlashcardContent.setVisibility(View.GONE);
        llCompletionOverlay.setVisibility(View.VISIBLE);

        // Animate overlay
        Animation fadeIn = AnimationUtils.loadAnimation(this, android.R.anim.fade_in);
        llCompletionOverlay.startAnimation(fadeIn);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish();
    }
}
