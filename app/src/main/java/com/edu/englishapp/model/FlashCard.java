package com.edu.englishapp.model;

/**
 * Represents a flashcard item for learning activities.
 */
public class FlashCard {
    private int id;
    private int lessonId;
    private String word;
    private String imageResource;
    private String[] options;
    private int correctIndex;

    public FlashCard() {}

    public FlashCard(int id, int lessonId, String word, String imageResource, 
                     String[] options, int correctIndex) {
        this.id = id;
        this.lessonId = lessonId;
        this.word = word;
        this.imageResource = imageResource;
        this.options = options;
        this.correctIndex = correctIndex;
    }

    // Getters
    public int getId() { return id; }
    public int getLessonId() { return lessonId; }
    public String getWord() { return word; }
    public String getImageResource() { return imageResource; }
    public String[] getOptions() { return options; }
    public int getCorrectIndex() { return correctIndex; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setLessonId(int lessonId) { this.lessonId = lessonId; }
    public void setWord(String word) { this.word = word; }
    public void setImageResource(String imageResource) { this.imageResource = imageResource; }
    public void setOptions(String[] options) { this.options = options; }
    public void setCorrectIndex(int correctIndex) { this.correctIndex = correctIndex; }

    // Get correct answer
    public String getCorrectAnswer() {
        if (options != null && correctIndex >= 0 && correctIndex < options.length) {
            return options[correctIndex];
        }
        return word;
    }
}
