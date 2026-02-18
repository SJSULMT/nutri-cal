package edu.sjsu.android.nutrical.fragments;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.TextInputEditText;

import edu.sjsu.android.nutrical.AchievementsActivity;
import edu.sjsu.android.nutrical.R;
import edu.sjsu.android.nutrical.database.AppDatabase;
import edu.sjsu.android.nutrical.models.UserProfile;
import edu.sjsu.android.nutrical.utils.GamificationManager;
import edu.sjsu.android.nutrical.viewmodels.ProductViewModel;
import edu.sjsu.android.nutrical.viewmodels.UserProfileViewModel;

public class ProfileFragment extends Fragment {
    private TextInputEditText weightInput;
    private TextInputEditText ageInput;
    private RadioGroup unitRadioGroup;
    private RadioButton metricRadio;
    private RadioButton imperialRadio;
    private RadioGroup genderRadioGroup;
    private RadioButton maleRadio;
    private RadioButton femaleRadio;
    private RadioButton otherRadio;
    private MaterialButton saveButton;
    private MaterialButton clearHistoryButton;
    private SwitchMaterial darkModeSwitch;
    private TextView totalScansValue;
    private TextView currentStreakValue;
    private TextView achievementsValue;
    private MaterialButton viewAchievementsButton;

    private UserProfileViewModel userProfileViewModel;
    private ProductViewModel productViewModel;
    private UserProfile currentProfile;
    private SharedPreferences sharedPreferences;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        try {
            initializeViews(view);
            setupViewModels();
            setupListeners();
            loadUserProfile();
        } catch (Exception e) {
            Toast.makeText(getContext(),
                "Profile Error: " + e.getMessage(),
                Toast.LENGTH_LONG).show();
            e.printStackTrace();
        }
    }

    private void initializeViews(View view) {
        weightInput = view.findViewById(R.id.weightInput);
        ageInput = view.findViewById(R.id.ageInput);
        unitRadioGroup = view.findViewById(R.id.unitRadioGroup);
        metricRadio = view.findViewById(R.id.metricRadio);
        imperialRadio = view.findViewById(R.id.imperialRadio);
        genderRadioGroup = view.findViewById(R.id.genderRadioGroup);
        maleRadio = view.findViewById(R.id.maleRadio);
        femaleRadio = view.findViewById(R.id.femaleRadio);
        otherRadio = view.findViewById(R.id.otherRadio);
        saveButton = view.findViewById(R.id.saveButton);
        clearHistoryButton = view.findViewById(R.id.clearHistoryButton);
        darkModeSwitch = view.findViewById(R.id.darkModeSwitch);
        totalScansValue = view.findViewById(R.id.totalScansValue);
        currentStreakValue = view.findViewById(R.id.currentStreakValue);
        achievementsValue = view.findViewById(R.id.achievementsValue);
        viewAchievementsButton = view.findViewById(R.id.viewAchievementsButton);

        // Check for null views
        if (weightInput == null || ageInput == null || unitRadioGroup == null ||
            metricRadio == null || imperialRadio == null || genderRadioGroup == null ||
            maleRadio == null || femaleRadio == null || otherRadio == null ||
            saveButton == null || clearHistoryButton == null || darkModeSwitch == null) {
            Toast.makeText(getContext(), "Error: Layout views not found", Toast.LENGTH_LONG).show();
            return;
        }

        // Initialize SharedPreferences
        sharedPreferences = requireActivity().getSharedPreferences("AppSettings", Context.MODE_PRIVATE);

        // Set dark mode switch state based on saved preference
        boolean isDarkModeOn = sharedPreferences.getBoolean("isDarkModeOn", false);
        darkModeSwitch.setChecked(isDarkModeOn);

        // Load gamification stats
        loadGamificationStats();
    }

    private void loadGamificationStats() {
        if (getContext() == null) return;

        GamificationManager gamificationManager = new GamificationManager(getContext());

        if (totalScansValue != null) {
            totalScansValue.setText(String.valueOf(gamificationManager.getTotalScans()));
        }

        if (currentStreakValue != null) {
            currentStreakValue.setText(String.valueOf(gamificationManager.getCurrentStreak()));
        }

        if (achievementsValue != null) {
            int unlocked = gamificationManager.getUnlockedAchievementsCount();
            int total = gamificationManager.getTotalAchievementsCount();
            achievementsValue.setText(unlocked + "/" + total);
        }
    }

    private void setupViewModels() {
        userProfileViewModel = new ViewModelProvider(this).get(UserProfileViewModel.class);
        productViewModel = new ViewModelProvider(this).get(ProductViewModel.class);
    }

    private void setupListeners() {
        if (saveButton == null || clearHistoryButton == null || darkModeSwitch == null ||
            unitRadioGroup == null) {
            return; // Views not initialized properly
        }

        saveButton.setOnClickListener(v -> saveProfile());

        clearHistoryButton.setOnClickListener(v -> confirmClearHistory());

        // View achievements button
        if (viewAchievementsButton != null) {
            viewAchievementsButton.setOnClickListener(v -> {
                Intent intent = new Intent(getActivity(), AchievementsActivity.class);
                startActivity(intent);
            });
        }

        // Dark mode switch listener
        darkModeSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putBoolean("isDarkModeOn", isChecked);
            editor.apply();

            // Apply dark mode immediately
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            }

            // Optionally show a message
            Toast.makeText(getContext(),
                    isChecked ? "Dark mode enabled" : "Light mode enabled",
                    Toast.LENGTH_SHORT).show();
        });

        unitRadioGroup.setOnCheckedChangeListener((group, checkedId) -> {
            if (currentProfile != null && weightInput.getText() != null &&
                    !weightInput.getText().toString().isEmpty()) {
                try {
                    double currentWeight = Double.parseDouble(weightInput.getText().toString());

                    if (checkedId == R.id.metricRadio) {
                        // Convert from lbs to kg if switching to metric
                        if (!currentProfile.isUseMetric()) {
                            double kg = UserProfile.lbsToKg(currentWeight);
                            weightInput.setText(String.format("%.1f", kg));
                        }
                    } else if (checkedId == R.id.imperialRadio) {
                        // Convert from kg to lbs if switching to imperial
                        if (currentProfile.isUseMetric()) {
                            double lbs = UserProfile.kgToLbs(currentWeight);
                            weightInput.setText(String.format("%.1f", lbs));
                        }
                    }
                } catch (NumberFormatException e) {
                    // Ignore invalid input
                }
            }
        });

        weightInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (weightInput.getError() != null) {
                    weightInput.setError(null);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        ageInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (ageInput.getError() != null) {
                    ageInput.setError(null);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void loadUserProfile() {
        userProfileViewModel.getUserProfile().observe(getViewLifecycleOwner(), profile -> {
            if (profile != null) {
                currentProfile = profile;
                displayProfile(profile);
            }
        });
    }

    private void displayProfile(UserProfile profile) {
        if (profile.isUseMetric()) {
            metricRadio.setChecked(true);
            weightInput.setText(String.format("%.1f", profile.getWeightKg()));
        } else {
            imperialRadio.setChecked(true);
            weightInput.setText(String.format("%.1f", profile.getWeightLbs()));
        }

        // Display age if set
        if (profile.getAge() > 0) {
            ageInput.setText(String.valueOf(profile.getAge()));
        }

        // Display gender if set
        String gender = profile.getGender();
        if (gender != null && !gender.isEmpty()) {
            switch (gender.toLowerCase()) {
                case "male":
                    maleRadio.setChecked(true);
                    break;
                case "female":
                    femaleRadio.setChecked(true);
                    break;
                case "other":
                    otherRadio.setChecked(true);
                    break;
            }
        }
    }

    private void saveProfile() {
        String weightStr = weightInput.getText() != null ?
                weightInput.getText().toString().trim() : "";

        if (weightStr.isEmpty()) {
            weightInput.setError("Please enter your weight");
            weightInput.requestFocus();
            return;
        }

        try {
            double weight = Double.parseDouble(weightStr);

            if (weight <= 0 || weight > 500) {
                weightInput.setError("Please enter a valid weight (1-500)");
                weightInput.requestFocus();
                return;
            }

            UserProfile profile = currentProfile != null ?
                    currentProfile : new UserProfile();

            boolean useMetric = metricRadio.isChecked();
            profile.setUseMetric(useMetric);

            if (useMetric) {
                profile.setWeightKg(weight);
            } else {
                profile.setWeightLbs(weight);
            }

            // Save age (optional)
            String ageStr = ageInput.getText() != null ?
                    ageInput.getText().toString().trim() : "";
            if (!ageStr.isEmpty()) {
                try {
                    int age = Integer.parseInt(ageStr);
                    if (age > 0 && age <= 120) {
                        profile.setAge(age);
                    } else {
                        ageInput.setError("Please enter a valid age (1-120)");
                        ageInput.requestFocus();
                        return;
                    }
                } catch (NumberFormatException e) {
                    ageInput.setError("Invalid age value");
                    ageInput.requestFocus();
                    return;
                }
            } else {
                profile.setAge(0); // Clear age if empty
            }

            // Save gender (optional)
            int selectedGenderId = genderRadioGroup.getCheckedRadioButtonId();
            if (selectedGenderId == R.id.maleRadio) {
                profile.setGender("male");
            } else if (selectedGenderId == R.id.femaleRadio) {
                profile.setGender("female");
            } else if (selectedGenderId == R.id.otherRadio) {
                profile.setGender("other");
            } else {
                profile.setGender(""); // Clear gender if none selected
            }

            if (currentProfile == null) {
                userProfileViewModel.insert(profile);
            } else {
                userProfileViewModel.update(profile);
            }

            Toast.makeText(getContext(), R.string.profile_updated, Toast.LENGTH_SHORT).show();

        } catch (NumberFormatException e) {
            weightInput.setError("Invalid weight value");
            weightInput.requestFocus();
        }
    }

    private void confirmClearHistory() {
        new AlertDialog.Builder(getContext())
                .setTitle("Clear History")
                .setMessage("Are you sure you want to clear all scan history? This cannot be undone.")
                .setPositiveButton("Clear", (dialog, which) -> clearHistory())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void clearHistory() {
        new Thread(() -> {
            if (getContext() != null) {
                AppDatabase.getDatabase(getContext().getApplicationContext())
                        .productDao()
                        .deleteAll();

                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        Toast.makeText(getContext(), R.string.history_cleared,
                                Toast.LENGTH_SHORT).show();
                    });
                }
            }
        }).start();
    }
}
