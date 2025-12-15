package com.edu.englishapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.edu.englishapp.data.DatabaseHelper;
import com.edu.englishapp.model.UserStats;
import com.edu.englishapp.ui.AcademyActivity;

/**
 * Main Activity - Home screen with Academy entrance.
 */
public class MainActivity extends AppCompatActivity {

    private TextView tvEnergy;
    private TextView tvXP;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize database
        dbHelper = DatabaseHelper.getInstance(this);

        initViews();
        setupClickListeners();
    }

    private void initViews() {
        tvEnergy = findViewById(R.id.tvEnergy);
        tvXP = findViewById(R.id.tvXP);
    }

    private void setupClickListeners() {
        // Academy card click
        CardView cardAcademy = findViewById(R.id.cardAcademy);
        cardAcademy.setOnClickListener(v -> {
            Intent intent = new Intent(this, AcademyActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateStats();
    }

    private void updateStats() {
        UserStats stats = dbHelper.getUserStats();
        if (stats != null) {
            tvEnergy.setText(String.valueOf(stats.getEnergy()));
            tvXP.setText(stats.getXp() + " XP");
        }
    }
}