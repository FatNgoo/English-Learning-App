package com.edu.englishapp;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.edu.englishapp.data.DatabaseHelper;
import com.edu.englishapp.ui.AcademyFragment;
import com.edu.englishapp.ui.AvatarFragment;
import com.edu.englishapp.ui.GameFragment;
import com.edu.englishapp.ui.SagaMapFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

/**
 * Main Activity with Bottom Navigation.
 * Contains Academy, Saga Map, Game, and Avatar tabs.
 */
public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigationView;
    private FragmentManager fragmentManager;

    // Fragment instances
    private AcademyFragment academyFragment;
    private SagaMapFragment sagaMapFragment;
    private GameFragment gameFragment;
    private AvatarFragment avatarFragment;
    private Fragment activeFragment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize database
        DatabaseHelper.getInstance(this);

        initFragments();
        setupBottomNavigation();
    }

    private void initFragments() {
        fragmentManager = getSupportFragmentManager();

        // Create fragment instances
        academyFragment = new AcademyFragment();
        sagaMapFragment = new SagaMapFragment();
        gameFragment = new GameFragment();
        avatarFragment = new AvatarFragment();

        // Add all fragments, hide non-active ones
        FragmentTransaction transaction = fragmentManager.beginTransaction();
        transaction.add(R.id.fragmentContainer, avatarFragment, "avatar").hide(avatarFragment);
        transaction.add(R.id.fragmentContainer, gameFragment, "game").hide(gameFragment);
        transaction.add(R.id.fragmentContainer, sagaMapFragment, "saga_map").hide(sagaMapFragment);
        transaction.add(R.id.fragmentContainer, academyFragment, "academy");
        transaction.commit();

        activeFragment = academyFragment;
    }

    private void setupBottomNavigation() {
        bottomNavigationView = findViewById(R.id.bottomNavigation);

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.nav_academy) {
                switchFragment(academyFragment);
                return true;
            } else if (itemId == R.id.nav_saga_map) {
                switchFragment(sagaMapFragment);
                return true;
            } else if (itemId == R.id.nav_games) {
                switchFragment(gameFragment);
                return true;
            } else if (itemId == R.id.nav_avatar) {
                switchFragment(avatarFragment);
                return true;
            }
            return false;
        });

        // Set default selection
        bottomNavigationView.setSelectedItemId(R.id.nav_academy);
    }

    private void switchFragment(Fragment fragment) {
        if (fragment != activeFragment) {
            fragmentManager.beginTransaction()
                    .hide(activeFragment)
                    .show(fragment)
                    .commit();
            activeFragment = fragment;
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh data when returning
        if (academyFragment != null && academyFragment.isVisible()) {
            academyFragment.refreshData();
        }
        if (sagaMapFragment != null && sagaMapFragment.isVisible()) {
            sagaMapFragment.refreshData();
        }
    }
}