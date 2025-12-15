package com.edu.englishapp.model;

/**
 * SagaNode - Represents a single lesson node on the Saga Map.
 * 
 * Each node has a state (locked, unlocked, current, completed)
 * and a type (vocabulary, flashcard, sentence, quiz).
 */
public class SagaNode {

    // Node Types
    public static final int TYPE_VOCABULARY = 1;
    public static final int TYPE_FLASHCARD = 2;
    public static final int TYPE_SENTENCE = 3;
    public static final int TYPE_QUIZ = 4;

    // Node States
    public static final int STATE_LOCKED = 0;
    public static final int STATE_UNLOCKED = 1;
    public static final int STATE_CURRENT = 2;
    public static final int STATE_COMPLETED = 3;

    private int id;
    private String title;
    private String stageLabel;
    private int type;
    private int state;
    private int starsEarned; // 0-3 stars
    private int lessonId; // Reference to actual lesson data

    public SagaNode() {
    }

    public SagaNode(int id, String title, String stageLabel, int type, int state, int starsEarned, int lessonId) {
        this.id = id;
        this.title = title;
        this.stageLabel = stageLabel;
        this.type = type;
        this.state = state;
        this.starsEarned = starsEarned;
        this.lessonId = lessonId;
    }

    // Getters
    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getStageLabel() {
        return stageLabel;
    }

    public int getType() {
        return type;
    }

    public int getState() {
        return state;
    }

    public int getStarsEarned() {
        return starsEarned;
    }

    public int getLessonId() {
        return lessonId;
    }

    // Setters
    public void setId(int id) {
        this.id = id;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setStageLabel(String stageLabel) {
        this.stageLabel = stageLabel;
    }

    public void setType(int type) {
        this.type = type;
    }

    public void setState(int state) {
        this.state = state;
    }

    public void setStarsEarned(int starsEarned) {
        this.starsEarned = starsEarned;
    }

    public void setLessonId(int lessonId) {
        this.lessonId = lessonId;
    }

    // Helper methods
    public boolean isLocked() {
        return state == STATE_LOCKED;
    }

    public boolean isUnlocked() {
        return state == STATE_UNLOCKED || state == STATE_CURRENT || state == STATE_COMPLETED;
    }

    public boolean isCurrent() {
        return state == STATE_CURRENT;
    }

    public boolean isCompleted() {
        return state == STATE_COMPLETED;
    }

    /**
     * Get icon resource based on node type.
     */
    public int getIconResource() {
        switch (type) {
            case TYPE_VOCABULARY:
                return com.edu.englishapp.R.drawable.ic_vocabulary;
            case TYPE_FLASHCARD:
                return com.edu.englishapp.R.drawable.ic_flashcard;
            case TYPE_SENTENCE:
                return com.edu.englishapp.R.drawable.ic_sentence;
            case TYPE_QUIZ:
                return com.edu.englishapp.R.drawable.ic_quiz;
            default:
                return com.edu.englishapp.R.drawable.ic_vocabulary;
        }
    }

    /**
     * Get background color resource based on node type.
     */
    public int getBackgroundColorResource() {
        switch (type) {
            case TYPE_VOCABULARY:
                return com.edu.englishapp.R.color.pastel_blue;
            case TYPE_FLASHCARD:
                return com.edu.englishapp.R.color.pastel_pink;
            case TYPE_SENTENCE:
                return com.edu.englishapp.R.color.pastel_yellow;
            case TYPE_QUIZ:
                return com.edu.englishapp.R.color.pastel_green;
            default:
                return com.edu.englishapp.R.color.pastel_blue;
        }
    }

    /**
     * Create sample data for testing.
     */
    public static java.util.List<SagaNode> createSampleNodes() {
        java.util.List<SagaNode> nodes = new java.util.ArrayList<>();

        // Completed vocabulary lesson
        nodes.add(new SagaNode(1, "Vocabulary", "Stage 1", TYPE_VOCABULARY, STATE_COMPLETED, 3, 1));

        // Completed flashcard lesson
        nodes.add(new SagaNode(2, "Flashcards", "Stage 2", TYPE_FLASHCARD, STATE_COMPLETED, 2, 2));

        // Current sentence lesson
        nodes.add(new SagaNode(3, "Sentence", "Stage 3", TYPE_SENTENCE, STATE_CURRENT, 0, 3));

        // Locked quiz
        nodes.add(new SagaNode(4, "Mini Quiz", "Stage 4", TYPE_QUIZ, STATE_LOCKED, 0, 4));

        // Locked next vocabulary
        nodes.add(new SagaNode(5, "Vocabulary 2", "Stage 5", TYPE_VOCABULARY, STATE_LOCKED, 0, 5));

        // Locked flashcard
        nodes.add(new SagaNode(6, "Flashcards 2", "Stage 6", TYPE_FLASHCARD, STATE_LOCKED, 0, 6));

        return nodes;
    }
}
