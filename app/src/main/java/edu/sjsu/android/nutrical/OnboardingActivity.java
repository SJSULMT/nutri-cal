package edu.sjsu.android.nutrical;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.WindowManager;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import edu.sjsu.android.nutrical.models.UserProfile;
import edu.sjsu.android.nutrical.utils.PreferencesManager;
import edu.sjsu.android.nutrical.viewmodels.UserProfileViewModel;

/**
 * First-time onboarding activity to collect essential user information
 */
public class OnboardingActivity extends AppCompatActivity {

    private TextInputEditText weightInput;
    private TextInputEditText ageInput;
    private RadioGroup unitRadioGroup;
    private RadioButton metricRadio;
    private RadioButton imperialRadio;
    private RadioGroup genderRadioGroup;
    private RadioButton maleRadio;
    private RadioButton femaleRadio;
    private RadioButton otherRadio;
    private MaterialButton getStartedButton;

    private UserProfileViewModel userProfileViewModel;
    private PreferencesManager preferencesManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_onboarding);

        // Enable edge-to-edge display
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);

        // Handle display cutouts
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            WindowManager.LayoutParams layoutParams = getWindow().getAttributes();
            layoutParams.layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            getWindow().setAttributes(layoutParams);
        }

        initializeViews();
        setupViewModel();
        setupListeners();
    }

    private void initializeViews() {
        weightInput = findViewById(R.id.onboarding_weightInput);
        ageInput = findViewById(R.id.onboarding_ageInput);
        unitRadioGroup = findViewById(R.id.onboarding_unitRadioGroup);
        metricRadio = findViewById(R.id.onboarding_metricRadio);
        imperialRadio = findViewById(R.id.onboarding_imperialRadio);
        genderRadioGroup = findViewById(R.id.onboarding_genderRadioGroup);
        maleRadio = findViewById(R.id.onboarding_maleRadio);
        femaleRadio = findViewById(R.id.onboarding_femaleRadio);
        otherRadio = findViewById(R.id.onboarding_otherRadio);
        getStartedButton = findViewById(R.id.onboarding_getStartedButton);

        // Set default selections
        metricRadio.setChecked(true);
        maleRadio.setChecked(true);

        preferencesManager = new PreferencesManager(this);
    }

    private void setupViewModel() {
        userProfileViewModel = new ViewModelProvider(this).get(UserProfileViewModel.class);
    }

    private void setupListeners() {
        getStartedButton.setOnClickListener(v -> validateAndSaveProfile());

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

    private void validateAndSaveProfile() {
        // Get weight
        String weightStr = weightInput.getText() != null ?
                weightInput.getText().toString().trim() : "";

        if (weightStr.isEmpty()) {
            weightInput.setError("Please enter your weight");
            weightInput.requestFocus();
            return;
        }

        double weight;
        try {
            weight = Double.parseDouble(weightStr);
            if (weight <= 0 || weight > 500) {
                weightInput.setError("Please enter a valid weight (1-500)");
                weightInput.requestFocus();
                return;
            }
        } catch (NumberFormatException e) {
            weightInput.setError("Invalid weight value");
            weightInput.requestFocus();
            return;
        }

        // Get age (optional)
        int age = 0;
        String ageStr = ageInput.getText() != null ?
                ageInput.getText().toString().trim() : "";
        if (!ageStr.isEmpty()) {
            try {
                age = Integer.parseInt(ageStr);
                if (age < 1 || age > 120) {
                    ageInput.setError("Please enter a valid age (1-120)");
                    ageInput.requestFocus();
                    return;
                }
            } catch (NumberFormatException e) {
                ageInput.setError("Invalid age value");
                ageInput.requestFocus();
                return;
            }
        }

        // Get unit preference
        boolean useMetric = metricRadio.isChecked();

        // Get gender (optional)
        String gender = "";
        int selectedGenderId = genderRadioGroup.getCheckedRadioButtonId();
        if (selectedGenderId == R.id.onboarding_maleRadio) {
            gender = "male";
        } else if (selectedGenderId == R.id.onboarding_femaleRadio) {
            gender = "female";
        } else if (selectedGenderId == R.id.onboarding_otherRadio) {
            gender = "other";
        }

        // Create and save user profile
        UserProfile profile = new UserProfile();
        profile.setUseMetric(useMetric);

        if (useMetric) {
            profile.setWeightKg(weight);
        } else {
            profile.setWeightLbs(weight);
        }

        if (age > 0) {
            profile.setAge(age);
        }

        if (!gender.isEmpty()) {
            profile.setGender(gender);
        }

        // Save profile to database
        userProfileViewModel.insert(profile);

        // Mark onboarding as complete
        preferencesManager.setOnboardingComplete(true);

        Toast.makeText(this, "Profile created successfully!", Toast.LENGTH_SHORT).show();

        // Navigate to main activity
        Intent intent = new Intent(OnboardingActivity.this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
