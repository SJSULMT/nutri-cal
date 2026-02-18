package edu.sjsu.android.nutrical;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.view.WindowManager;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;

import edu.sjsu.android.nutrical.fragments.HomeFragment;
import edu.sjsu.android.nutrical.fragments.HistoryFragment;
import edu.sjsu.android.nutrical.fragments.FavoritesFragment;
import edu.sjsu.android.nutrical.fragments.ProfileFragment;
import edu.sjsu.android.nutrical.fragments.ScannerFragment;
import edu.sjsu.android.nutrical.utils.PreferencesManager;

public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigationView;
    private FragmentManager fragmentManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Check if onboarding is complete
        PreferencesManager preferencesManager = new PreferencesManager(this);
        if (!preferencesManager.isOnboardingComplete()) {
            // Redirect to onboarding
            Intent intent = new Intent(this, OnboardingActivity.class);
            startActivity(intent);
            finish();
            return;
        }

        // Apply saved dark mode preference BEFORE setContentView
        SharedPreferences sharedPreferences = getSharedPreferences("AppSettings", MODE_PRIVATE);
        boolean isDarkModeOn = sharedPreferences.getBoolean("isDarkModeOn", false);

        if (isDarkModeOn) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }

        setContentView(R.layout.activity_main);

        // Enable edge-to-edge display for modern devices
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);

        // Handle display cutouts (notches, punch holes, islands)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            WindowManager.LayoutParams layoutParams = getWindow().getAttributes();
            layoutParams.layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            getWindow().setAttributes(layoutParams);
        }

        // Apply window insets to bottom navigation
        View rootView = findViewById(android.R.id.content);
        ViewCompat.setOnApplyWindowInsetsListener(rootView, (v, windowInsets) -> {
            Insets insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());

            // Apply bottom padding to account for navigation bar
            BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
            if (bottomNav != null) {
                bottomNav.setPadding(
                    bottomNav.getPaddingLeft(),
                    bottomNav.getPaddingTop(),
                    bottomNav.getPaddingRight(),
                    insets.bottom
                );
            }

            // Return windowInsets instead of CONSUMED to allow fragments to receive them
            return windowInsets;
        });

        fragmentManager = getSupportFragmentManager();
        bottomNavigationView = findViewById(R.id.bottom_navigation);

        // Set initial fragment to Scanner
        if (savedInstanceState == null) {
            loadFragment(new ScannerFragment());
            bottomNavigationView.setSelectedItemId(R.id.navigation_scanner);
        }

        // Setup navigation listener
        bottomNavigationView.setOnItemSelectedListener(
                new NavigationBarView.OnItemSelectedListener() {
                    @Override
                    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                        Fragment selectedFragment = null;

                        int itemId = item.getItemId();
                        if (itemId == R.id.navigation_scanner) {
                            selectedFragment = new ScannerFragment();
                        } else if (itemId == R.id.navigation_home) {
                            selectedFragment = new HomeFragment();
                        } else if (itemId == R.id.navigation_history) {
                            selectedFragment = new HistoryFragment();
                        } else if (itemId == R.id.navigation_favorites) {
                            selectedFragment = new FavoritesFragment();
                        } else if (itemId == R.id.navigation_profile) {
                            selectedFragment = new ProfileFragment();
                        }

                        if (selectedFragment != null) {
                            loadFragment(selectedFragment);
                            return true;
                        }
                        return false;
                    }
                }
        );

        // Handle reselection (optional - scroll to top, refresh, etc.)
        bottomNavigationView.setOnItemReselectedListener(
                new NavigationBarView.OnItemReselectedListener() {
                    @Override
                    public void onNavigationItemReselected(@NonNull MenuItem item) {
                        // Handle reselection if needed
                        // e.g., scroll to top, refresh content
                    }
                }
        );
    }

    private void loadFragment(Fragment fragment) {
        FragmentTransaction transaction = fragmentManager.beginTransaction();
        transaction.replace(R.id.fragment_container, fragment);
        transaction.commit();
    }
}
