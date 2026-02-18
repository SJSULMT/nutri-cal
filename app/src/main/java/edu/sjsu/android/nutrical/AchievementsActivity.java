package edu.sjsu.android.nutrical;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;

import java.util.List;

import edu.sjsu.android.nutrical.adapters.AchievementsAdapter;
import edu.sjsu.android.nutrical.models.Achievement;
import edu.sjsu.android.nutrical.utils.GamificationManager;

public class AchievementsActivity extends AppCompatActivity {
    private MaterialToolbar toolbar;
    private TextView totalScansValue;
    private TextView currentStreakValue;
    private TextView unlockedValue;
    private RecyclerView achievementsRecyclerView;
    private AchievementsAdapter adapter;
    private GamificationManager gamificationManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_achievements);

        gamificationManager = new GamificationManager(this);

        initializeViews();
        setupToolbar();
        setupRecyclerView();
        loadStats();
        loadAchievements();
    }

    private void initializeViews() {
        toolbar = findViewById(R.id.toolbar);
        totalScansValue = findViewById(R.id.totalScansValue);
        currentStreakValue = findViewById(R.id.currentStreakValue);
        unlockedValue = findViewById(R.id.unlockedValue);
        achievementsRecyclerView = findViewById(R.id.achievementsRecyclerView);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupRecyclerView() {
        adapter = new AchievementsAdapter(null);
        achievementsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        achievementsRecyclerView.setAdapter(adapter);
    }

    private void loadStats() {
        totalScansValue.setText(String.valueOf(gamificationManager.getTotalScans()));
        currentStreakValue.setText(String.valueOf(gamificationManager.getCurrentStreak()));

        int unlocked = gamificationManager.getUnlockedAchievementsCount();
        int total = gamificationManager.getTotalAchievementsCount();
        unlockedValue.setText(unlocked + "/" + total);
    }

    private void loadAchievements() {
        List<Achievement> achievements = gamificationManager.getAllAchievements();
        adapter.setAchievements(achievements);
    }
}
