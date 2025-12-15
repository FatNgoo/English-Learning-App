package com.edu.englishapp.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.edu.englishapp.model.FlashCard;
import com.edu.englishapp.model.Lesson;
import com.edu.englishapp.model.UserStats;

import java.util.ArrayList;
import java.util.List;

/**
 * SQLite Database Helper for 4Kids Academy.
 * Manages lessons, progress, user stats, and flashcards.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "fourkids.db";
    private static final int DATABASE_VERSION = 1;

    // Table: lessons
    private static final String TABLE_LESSONS = "lessons";
    private static final String COL_LESSON_ID = "id";
    private static final String COL_LESSON_TITLE = "title";
    private static final String COL_LESSON_ICON = "icon_name";
    private static final String COL_LESSON_UNLOCKED = "is_unlocked";

    // Table: lesson_progress
    private static final String TABLE_PROGRESS = "lesson_progress";
    private static final String COL_PROGRESS_ID = "id";
    private static final String COL_PROGRESS_LESSON_ID = "lesson_id";
    private static final String COL_PROGRESS_STARS = "stars";
    private static final String COL_PROGRESS_COMPLETED = "completed";

    // Table: user_stats
    private static final String TABLE_USER_STATS = "user_stats";
    private static final String COL_STATS_ID = "id";
    private static final String COL_STATS_ENERGY = "energy";
    private static final String COL_STATS_XP = "xp";

    // Table: flashcards
    private static final String TABLE_FLASHCARDS = "flashcards";
    private static final String COL_FLASH_ID = "id";
    private static final String COL_FLASH_LESSON_ID = "lesson_id";
    private static final String COL_FLASH_WORD = "word";
    private static final String COL_FLASH_IMAGE = "image_resource";
    private static final String COL_FLASH_OPTIONS = "options";
    private static final String COL_FLASH_CORRECT = "correct_index";

    private static DatabaseHelper instance;

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create lessons table
        String createLessons = "CREATE TABLE " + TABLE_LESSONS + " (" +
                COL_LESSON_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_LESSON_TITLE + " TEXT NOT NULL, " +
                COL_LESSON_ICON + " TEXT NOT NULL, " +
                COL_LESSON_UNLOCKED + " INTEGER NOT NULL DEFAULT 0)";

        // Create lesson_progress table
        String createProgress = "CREATE TABLE " + TABLE_PROGRESS + " (" +
                COL_PROGRESS_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_PROGRESS_LESSON_ID + " INTEGER NOT NULL, " +
                COL_PROGRESS_STARS + " INTEGER NOT NULL DEFAULT 0, " +
                COL_PROGRESS_COMPLETED + " INTEGER NOT NULL DEFAULT 0, " +
                "FOREIGN KEY (" + COL_PROGRESS_LESSON_ID + ") REFERENCES " + 
                TABLE_LESSONS + "(" + COL_LESSON_ID + "))";

        // Create user_stats table
        String createStats = "CREATE TABLE " + TABLE_USER_STATS + " (" +
                COL_STATS_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_STATS_ENERGY + " INTEGER NOT NULL DEFAULT 0, " +
                COL_STATS_XP + " INTEGER NOT NULL DEFAULT 0)";

        // Create flashcards table
        String createFlashcards = "CREATE TABLE " + TABLE_FLASHCARDS + " (" +
                COL_FLASH_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_FLASH_LESSON_ID + " INTEGER NOT NULL, " +
                COL_FLASH_WORD + " TEXT NOT NULL, " +
                COL_FLASH_IMAGE + " TEXT NOT NULL, " +
                COL_FLASH_OPTIONS + " TEXT NOT NULL, " +
                COL_FLASH_CORRECT + " INTEGER NOT NULL, " +
                "FOREIGN KEY (" + COL_FLASH_LESSON_ID + ") REFERENCES " + 
                TABLE_LESSONS + "(" + COL_LESSON_ID + "))";

        db.execSQL(createLessons);
        db.execSQL(createProgress);
        db.execSQL(createStats);
        db.execSQL(createFlashcards);

        // Insert seed data
        seedData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_FLASHCARDS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PROGRESS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_LESSONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USER_STATS);
        onCreate(db);
    }

    /**
     * Seeds initial data into the database.
     */
    private void seedData(SQLiteDatabase db) {
        // Seed lessons
        insertLesson(db, "Animals", "ic_lesson_animals", 1); // Unlocked
        insertLesson(db, "Colors", "ic_lesson_colors", 0);   // Locked
        insertLesson(db, "Fruits", "ic_lesson_fruits", 0);   // Locked
        insertLesson(db, "Numbers", "ic_lesson_numbers", 0); // Locked

        // Seed lesson progress (all start with 0 stars, not completed)
        for (int i = 1; i <= 4; i++) {
            insertProgress(db, i, 0, 0);
        }

        // Seed user stats (start with 10 energy, 0 XP as per requirement)
        ContentValues statsValues = new ContentValues();
        statsValues.put(COL_STATS_ENERGY, 10);
        statsValues.put(COL_STATS_XP, 0);
        db.insert(TABLE_USER_STATS, null, statsValues);

        // Seed flashcards for Lesson 1 (Animals)
        insertFlashcard(db, 1, "Cat", "ic_animal_cat", "Cat|Dog|Bird", 0);
        insertFlashcard(db, 1, "Dog", "ic_animal_dog", "Cat|Dog|Fish", 1);
        insertFlashcard(db, 1, "Bird", "ic_animal_bird", "Bird|Cat|Dog", 0);

        // Seed flashcards for Lesson 2 (Colors)
        insertFlashcard(db, 2, "Red", "ic_color_red", "Blue|Red|Green", 1);
        insertFlashcard(db, 2, "Blue", "ic_color_blue", "Blue|Yellow|Red", 0);
        insertFlashcard(db, 2, "Green", "ic_color_green", "Red|Blue|Green", 2);

        // Seed flashcards for Lesson 3 (Fruits)
        insertFlashcard(db, 3, "Apple", "ic_fruit_apple", "Apple|Banana|Orange", 0);
        insertFlashcard(db, 3, "Banana", "ic_fruit_banana", "Apple|Banana|Grape", 1);
        insertFlashcard(db, 3, "Orange", "ic_fruit_orange", "Grape|Apple|Orange", 2);

        // Seed flashcards for Lesson 4 (Numbers)
        insertFlashcard(db, 4, "One", "ic_number_one", "One|Two|Three", 0);
        insertFlashcard(db, 4, "Two", "ic_number_two", "One|Two|Three", 1);
        insertFlashcard(db, 4, "Three", "ic_number_three", "One|Two|Three", 2);
    }

    private void insertLesson(SQLiteDatabase db, String title, String icon, int unlocked) {
        ContentValues values = new ContentValues();
        values.put(COL_LESSON_TITLE, title);
        values.put(COL_LESSON_ICON, icon);
        values.put(COL_LESSON_UNLOCKED, unlocked);
        db.insert(TABLE_LESSONS, null, values);
    }

    private void insertProgress(SQLiteDatabase db, int lessonId, int stars, int completed) {
        ContentValues values = new ContentValues();
        values.put(COL_PROGRESS_LESSON_ID, lessonId);
        values.put(COL_PROGRESS_STARS, stars);
        values.put(COL_PROGRESS_COMPLETED, completed);
        db.insert(TABLE_PROGRESS, null, values);
    }

    private void insertFlashcard(SQLiteDatabase db, int lessonId, String word, 
                                  String image, String options, int correct) {
        ContentValues values = new ContentValues();
        values.put(COL_FLASH_LESSON_ID, lessonId);
        values.put(COL_FLASH_WORD, word);
        values.put(COL_FLASH_IMAGE, image);
        values.put(COL_FLASH_OPTIONS, options);
        values.put(COL_FLASH_CORRECT, correct);
        db.insert(TABLE_FLASHCARDS, null, values);
    }

    // ==================== LESSON METHODS ====================

    public List<Lesson> getAllLessons() {
        List<Lesson> lessons = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();

        String query = "SELECT l." + COL_LESSON_ID + ", l." + COL_LESSON_TITLE + 
                ", l." + COL_LESSON_ICON + ", l." + COL_LESSON_UNLOCKED +
                ", p." + COL_PROGRESS_STARS + ", p." + COL_PROGRESS_COMPLETED +
                " FROM " + TABLE_LESSONS + " l " +
                " LEFT JOIN " + TABLE_PROGRESS + " p ON l." + COL_LESSON_ID + 
                " = p." + COL_PROGRESS_LESSON_ID;

        Cursor cursor = db.rawQuery(query, null);
        if (cursor.moveToFirst()) {
            do {
                Lesson lesson = new Lesson();
                lesson.setId(cursor.getInt(0));
                lesson.setTitle(cursor.getString(1));
                lesson.setIconName(cursor.getString(2));
                lesson.setUnlocked(cursor.getInt(3) == 1);
                lesson.setStars(cursor.getInt(4));
                lesson.setCompleted(cursor.getInt(5) == 1);
                lessons.add(lesson);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return lessons;
    }

    public Lesson getLessonById(int lessonId) {
        SQLiteDatabase db = getReadableDatabase();
        Lesson lesson = null;

        String query = "SELECT l." + COL_LESSON_ID + ", l." + COL_LESSON_TITLE + 
                ", l." + COL_LESSON_ICON + ", l." + COL_LESSON_UNLOCKED +
                ", p." + COL_PROGRESS_STARS + ", p." + COL_PROGRESS_COMPLETED +
                " FROM " + TABLE_LESSONS + " l " +
                " LEFT JOIN " + TABLE_PROGRESS + " p ON l." + COL_LESSON_ID + 
                " = p." + COL_PROGRESS_LESSON_ID +
                " WHERE l." + COL_LESSON_ID + " = ?";

        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(lessonId)});
        if (cursor.moveToFirst()) {
            lesson = new Lesson();
            lesson.setId(cursor.getInt(0));
            lesson.setTitle(cursor.getString(1));
            lesson.setIconName(cursor.getString(2));
            lesson.setUnlocked(cursor.getInt(3) == 1);
            lesson.setStars(cursor.getInt(4));
            lesson.setCompleted(cursor.getInt(5) == 1);
        }
        cursor.close();
        return lesson;
    }

    // ==================== PROGRESS METHODS ====================

    public void updateLessonProgress(int lessonId, int stars, boolean completed) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_PROGRESS_STARS, stars);
        values.put(COL_PROGRESS_COMPLETED, completed ? 1 : 0);
        db.update(TABLE_PROGRESS, values, 
                COL_PROGRESS_LESSON_ID + " = ?", 
                new String[]{String.valueOf(lessonId)});
        
        // Unlock next lesson if completed
        if (completed) {
            unlockNextLesson(lessonId);
        }
    }

    private void unlockNextLesson(int currentLessonId) {
        SQLiteDatabase db = getWritableDatabase();
        int nextLessonId = currentLessonId + 1;
        ContentValues values = new ContentValues();
        values.put(COL_LESSON_UNLOCKED, 1);
        db.update(TABLE_LESSONS, values, 
                COL_LESSON_ID + " = ?", 
                new String[]{String.valueOf(nextLessonId)});
    }

    // ==================== USER STATS METHODS ====================

    public UserStats getUserStats() {
        SQLiteDatabase db = getReadableDatabase();
        UserStats stats = new UserStats();

        Cursor cursor = db.query(TABLE_USER_STATS, null, null, null, null, null, null);
        if (cursor.moveToFirst()) {
            stats.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_STATS_ID)));
            stats.setEnergy(cursor.getInt(cursor.getColumnIndexOrThrow(COL_STATS_ENERGY)));
            stats.setXp(cursor.getInt(cursor.getColumnIndexOrThrow(COL_STATS_XP)));
        }
        cursor.close();
        return stats;
    }

    public void updateUserStats(int energy, int xp) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_STATS_ENERGY, energy);
        values.put(COL_STATS_XP, xp);
        db.update(TABLE_USER_STATS, values, COL_STATS_ID + " = 1", null);
    }

    public void addRewards(int energyReward, int xpReward) {
        UserStats currentStats = getUserStats();
        int newEnergy = Math.min(currentStats.getEnergy() + energyReward, 100);
        int newXp = currentStats.getXp() + xpReward;
        updateUserStats(newEnergy, newXp);
    }

    // ==================== FLASHCARD METHODS ====================

    public List<FlashCard> getFlashcardsForLesson(int lessonId) {
        List<FlashCard> flashcards = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.query(TABLE_FLASHCARDS, null,
                COL_FLASH_LESSON_ID + " = ?",
                new String[]{String.valueOf(lessonId)},
                null, null, null);

        if (cursor.moveToFirst()) {
            do {
                FlashCard card = new FlashCard();
                card.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_FLASH_ID)));
                card.setLessonId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_FLASH_LESSON_ID)));
                card.setWord(cursor.getString(cursor.getColumnIndexOrThrow(COL_FLASH_WORD)));
                card.setImageResource(cursor.getString(cursor.getColumnIndexOrThrow(COL_FLASH_IMAGE)));
                
                String optionsStr = cursor.getString(cursor.getColumnIndexOrThrow(COL_FLASH_OPTIONS));
                card.setOptions(optionsStr.split("\\|"));
                
                card.setCorrectIndex(cursor.getInt(cursor.getColumnIndexOrThrow(COL_FLASH_CORRECT)));
                flashcards.add(card);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return flashcards;
    }
}
