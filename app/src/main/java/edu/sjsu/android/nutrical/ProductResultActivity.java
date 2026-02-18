package edu.sjsu.android.nutrical;

import android.content.Intent;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;

import edu.sjsu.android.nutrical.models.Achievement;
import edu.sjsu.android.nutrical.models.Exercise;
import edu.sjsu.android.nutrical.models.Product;
import edu.sjsu.android.nutrical.models.UserProfile;
import edu.sjsu.android.nutrical.models.api.ProductData;
import edu.sjsu.android.nutrical.models.api.SearchResponse;
import edu.sjsu.android.nutrical.repository.ProductRepository;
import edu.sjsu.android.nutrical.utils.ExerciseCalculator;
import edu.sjsu.android.nutrical.utils.GamificationManager;
import edu.sjsu.android.nutrical.viewmodels.ProductViewModel;
import edu.sjsu.android.nutrical.viewmodels.UserProfileViewModel;
import edu.sjsu.android.nutrical.api.RetrofitClient;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProductResultActivity extends AppCompatActivity {
    // Static comparison manager
    private static class ComparisonManager {
        private static Product product1 = null;
        private static Product product2 = null;

        static void clear() {
            product1 = null;
            product2 = null;
        }

        static boolean isEmpty() {
            return product1 == null && product2 == null;
        }

        static boolean hasOneProduct() {
            return (product1 != null && product2 == null) || (product1 == null && product2 != null);
        }

        static void addProduct(Product product) {
            if (product1 == null) {
                product1 = product;
            } else if (product2 == null) {
                product2 = product;
            } else {
                // Clear and start fresh
                product1 = product;
                product2 = null;
            }
        }

        static Product getProduct1() {
            return product1;
        }

        static Product getProduct2() {
            return product2;
        }

        static boolean hasTwoProducts() {
            return product1 != null && product2 != null;
        }
    }

    private ImageView productImage;
    private TextView productName;
    private TextView productBrand;
    private TextView nutriScore;
    private TextView servingSize;
    private TextView caloriesValue;
    private TextView proteinValue;
    private TextView carbsValue;
    private TextView fatValue;
    private TextView fiberValue;
    private TextView sugarValue;
    private TextView sodiumValue;
    private TextView ingredientsText;
    private MaterialCardView ingredientsCard;
    private MaterialButton compareButton;
    private MaterialCardView alternativesCard;
    private LinearLayout alternativesContainer;

    private GridLayout exerciseGrid;

    private ProgressBar loadingIndicator;
    private TextView loadingText;

    private Product currentProduct;
    private UserProfile userProfile;
    private List<Exercise> exercises;
    private String currentBarcode;
    private Handler refreshHandler;
    private Runnable refreshRunnable;
    private int refreshCount = 0;

    private ProductViewModel productViewModel;
    private UserProfileViewModel userProfileViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_product_result);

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

        // Initialize ViewModels
        productViewModel = new ViewModelProvider(this).get(ProductViewModel.class);
        userProfileViewModel = new ViewModelProvider(this).get(UserProfileViewModel.class);

        currentBarcode = getIntent().getStringExtra("barcode");
        if (currentBarcode != null) {
            loadProductDataFast(currentBarcode);
        }

        loadUserProfile();
        setupExerciseCalculator();
        setupCompareButton();
    }

    private void startRefreshTimer() {
        refreshHandler = new Handler(Looper.getMainLooper());
        refreshRunnable = new Runnable() {
            @Override
            public void run() {
                if (currentProduct == null || currentProduct.getProductName() == null || refreshCount < 10) {
                    refreshCount++;
                    loadProductData(currentBarcode);
                    refreshHandler.postDelayed(this, 1000); // Check every second
                } else {
                    stopRefreshTimer();
                }
            }
        };
        refreshHandler.postDelayed(refreshRunnable, 1000);
    }

    private void stopRefreshTimer() {
        if (refreshHandler != null && refreshRunnable != null) {
            refreshHandler.removeCallbacks(refreshRunnable);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Update button text when returning to this activity
        updateCompareButtonText();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopRefreshTimer();
    }

    private void initializeViews() {
        loadingIndicator = findViewById(R.id.loadingIndicator);
        loadingText = findViewById(R.id.loadingText);

        productImage = findViewById(R.id.productImage);
        productName = findViewById(R.id.productName);
        productBrand = findViewById(R.id.productBrand);
        nutriScore = findViewById(R.id.nutriScore);
        servingSize = findViewById(R.id.servingSize);
        caloriesValue = findViewById(R.id.caloriesValue);
        proteinValue = findViewById(R.id.proteinValue);
        carbsValue = findViewById(R.id.carbsValue);
        fatValue = findViewById(R.id.fatValue);
        fiberValue = findViewById(R.id.fiberValue);
        sugarValue = findViewById(R.id.sugarValue);
        sodiumValue = findViewById(R.id.sodiumValue);
        ingredientsText = findViewById(R.id.ingredientsText);
        ingredientsCard = findViewById(R.id.ingredientsCard);
        compareButton = findViewById(R.id.compareButton);
        alternativesCard = findViewById(R.id.alternativesCard);
        alternativesContainer = findViewById(R.id.alternativesContainer);

        exerciseGrid = findViewById(R.id.exerciseGrid);
    }

    private void loadProductDataFast(String barcode) {
        // Show loading state
        showLoading(true);

        // Use optimized fetch: cache → database → API
        productViewModel.getProductFast(barcode, new ProductRepository.ProductFetchCallback() {
            @Override
            public void onSuccess(Product product) {
                runOnUiThread(() -> {
                    currentProduct = product;
                    displayProductInfo(product);
                    showLoading(false);

                    // Calculate exercises only after product data is loaded
                    if (userProfile != null && product.getCalories() > 0) {
                        updateExerciseCalculations();
                    }
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    showLoading(false);
                    showProductNotFoundDialog(error);
                });
            }
        });
    }

    // Old slow method kept for backward compatibility if needed
    @Deprecated
    private void loadProductData(String barcode) {
        loadProductDataFast(barcode);
    }

    private void showLoading(boolean show) {
        if (show) {
            loadingIndicator.setVisibility(View.VISIBLE);
            loadingText.setVisibility(View.VISIBLE);
        } else {
            loadingIndicator.setVisibility(View.GONE);
            loadingText.setVisibility(View.GONE);
        }
    }

    private void displayProductInfo(Product product) {
        productName.setText(product.getProductName() != null ?
                product.getProductName() : "Unknown Product");
        productBrand.setText(product.getBrand() != null ?
                product.getBrand() : "Unknown Brand");

        // Display Nutri-Score
        if (product.getNutriScore() != null && !product.getNutriScore().isEmpty()) {
            String score = product.getNutriScore().toUpperCase();
            nutriScore.setText("Nutri-Score: " + score);
            nutriScore.setTextColor(Color.WHITE);

            // Set background color based on score
            switch (score.charAt(0)) {
                case 'A':
                    nutriScore.setBackgroundColor(getResources().getColor(R.color.nutri_a));
                    break;
                case 'B':
                    nutriScore.setBackgroundColor(getResources().getColor(R.color.nutri_b));
                    break;
                case 'C':
                    nutriScore.setBackgroundColor(getResources().getColor(R.color.nutri_c));
                    break;
                case 'D':
                    nutriScore.setBackgroundColor(getResources().getColor(R.color.nutri_d));
                    break;
                case 'E':
                    nutriScore.setBackgroundColor(getResources().getColor(R.color.nutri_e));
                    break;
            }
        } else {
            nutriScore.setVisibility(View.GONE);
        }

        servingSize.setText("Serving Size: " +
                (product.getServingSize() != null ? product.getServingSize() : "100g"));

        // Display nutrition values
        caloriesValue.setText(String.format("%.0f kcal", product.getCalories()));
        proteinValue.setText(String.format("%.1fg", product.getProtein()));
        carbsValue.setText(String.format("%.1fg", product.getCarbohydrates()));
        fatValue.setText(String.format("%.1fg", product.getFat()));
        fiberValue.setText(String.format("%.1fg", product.getFiber()));
        sugarValue.setText(String.format("%.1fg", product.getSugar()));
        sodiumValue.setText(String.format("%.0fmg", product.getSodium() * 1000)); // Convert g to mg

        // Display ingredients
        if (product.getIngredients() != null && !product.getIngredients().isEmpty()) {
            ingredientsText.setText(product.getIngredients());
        } else {
            ingredientsCard.setVisibility(View.GONE);
        }

        // Load product image
        if (product.getImageUrl() != null && !product.getImageUrl().isEmpty()) {
            Glide.with(this)
                    .load(product.getImageUrl())
                    .placeholder(R.drawable.ic_launcher_foreground)
                    .error(R.drawable.ic_launcher_foreground)
                    .into(productImage);
        }

        // Update exercise calculations if user profile is loaded
        if (userProfile != null) {
            updateExerciseCalculations();
        }

        // Load healthier alternatives
        loadHealthierAlternatives();
    }

    private void loadUserProfile() {
        UserProfileViewModel viewModel = new ViewModelProvider(this)
                .get(UserProfileViewModel.class);

        viewModel.getUserProfile().observe(this, profile -> {
            if (profile != null) {
                userProfile = profile;
                updateExerciseCalculations();
            }
        });
    }

    private void setupExerciseCalculator() {
        exercises = ExerciseCalculator.getExercises();
        updateExerciseGrid();
    }

    private void updateExerciseGrid() {
        if (currentProduct == null || userProfile == null || exerciseGrid == null) {
            return;
        }

        exerciseGrid.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);

        for (Exercise exercise : exercises) {
            View itemView = inflater.inflate(R.layout.item_exercise, exerciseGrid, false);

            ImageView icon = itemView.findViewById(R.id.exerciseIcon);
            TextView name = itemView.findViewById(R.id.exerciseName);
            TextView duration = itemView.findViewById(R.id.exerciseDuration);

            // Set exercise icon based on type
            icon.setImageResource(getExerciseIcon(exercise.getName()));

            // Set exercise name (shortened)
            name.setText(getShortExerciseName(exercise.getName()));

            // Calculate and set duration
            double calories = currentProduct.getCalories();
            double weightKg = userProfile.getWeightKg();
            int age = userProfile.getAge();
            String gender = userProfile.getGender();

            double durationMinutes;
            if (age > 0 && gender != null && !gender.isEmpty()) {
                durationMinutes = ExerciseCalculator.calculateDurationPersonalized(
                        calories, weightKg, exercise.getMetValue(), age, gender);
            } else {
                durationMinutes = ExerciseCalculator.calculateDuration(
                        calories, weightKg, exercise.getMetValue());
            }

            duration.setText(ExerciseCalculator.formatDuration(durationMinutes));

            exerciseGrid.addView(itemView);
        }
    }

    private int getExerciseIcon(String exerciseName) {
        String nameLower = exerciseName.toLowerCase();
        if (nameLower.contains("running") || nameLower.contains("jogging")) {
            return R.drawable.ic_running;
        } else if (nameLower.contains("cycling")) {
            return R.drawable.ic_cycling;
        } else if (nameLower.contains("walking")) {
            return R.drawable.ic_walking;
        } else if (nameLower.contains("swimming")) {
            return R.drawable.ic_swimming;
        } else if (nameLower.contains("push") || nameLower.contains("pushup")) {
            return R.drawable.ic_pushup;
        } else if (nameLower.contains("hiking")) {
            return R.drawable.ic_hiking;
        } else if (nameLower.contains("yoga")) {
            return R.drawable.ic_yoga;
        } else if (nameLower.contains("tennis")) {
            return R.drawable.ic_tennis;
        } else {
            return R.drawable.ic_fitness;
        }
    }

    private String getShortExerciseName(String fullName) {
        // Remove parentheses content for cleaner display
        int parenIndex = fullName.indexOf('(');
        if (parenIndex > 0) {
            return fullName.substring(0, parenIndex).trim();
        }
        return fullName;
    }

    private void updateExerciseCalculations() {
        // Update the exercise grid with new calculations
        updateExerciseGrid();
    }

    private void loadHealthierAlternatives() {
        if (currentProduct == null || currentProduct.getProductName() == null) {
            alternativesCard.setVisibility(View.GONE);
            return;
        }

        // Extract search terms from product name (remove brand, get key words)
        String searchTerms = extractSearchTerms(currentProduct.getProductName());

        // Search Open Food Facts API for similar products
        RetrofitClient.getApiService().searchProducts(searchTerms, 1, 50, 1)
                .enqueue(new Callback<SearchResponse>() {
                    @Override
                    public void onResponse(Call<SearchResponse> call, Response<SearchResponse> response) {
                        if (response.isSuccessful() && response.body() != null && response.body().hasResults()) {
                            List<ProductData> productDataList = response.body().getProducts();
                            int currentScore = calculateHealthScore(currentProduct);
                            List<Product> healthierProducts = new ArrayList<>();

                            // Convert and filter for healthier alternatives
                            for (ProductData productData : productDataList) {
                                // Skip current product
                                if (productData.getCode() != null &&
                                    productData.getCode().equals(currentProduct.getBarcode())) {
                                    continue;
                                }

                                Product product = convertApiProductToProduct(productData);
                                int productScore = calculateHealthScore(product);

                                // Only include products with better health scores
                                if (productScore > currentScore) {
                                    healthierProducts.add(product);
                                }
                            }

                            if (healthierProducts.isEmpty()) {
                                runOnUiThread(() -> alternativesCard.setVisibility(View.GONE));
                                return;
                            }

                            // Sort by health score (highest first)
                            healthierProducts.sort((p1, p2) ->
                                    Integer.compare(calculateHealthScore(p2), calculateHealthScore(p1)));

                            // Take top 3
                            List<Product> topAlternatives = healthierProducts.subList(0,
                                    Math.min(3, healthierProducts.size()));

                            runOnUiThread(() -> displayHealthierAlternatives(topAlternatives));
                        } else {
                            runOnUiThread(() -> alternativesCard.setVisibility(View.GONE));
                        }
                    }

                    @Override
                    public void onFailure(Call<SearchResponse> call, Throwable t) {
                        runOnUiThread(() -> alternativesCard.setVisibility(View.GONE));
                    }
                });
    }

    private String extractSearchTerms(String productName) {
        if (productName == null) return "";

        // Remove brand name if present
        if (currentProduct.getBrand() != null) {
            productName = productName.replace(currentProduct.getBrand(), "").trim();
        }

        // Extract key words (remove common words, numbers, special chars)
        String[] words = productName.toLowerCase()
                .replaceAll("[^a-z ]", " ")
                .split("\\s+");

        StringBuilder searchTerms = new StringBuilder();
        for (String word : words) {
            // Skip short words and common words
            if (word.length() > 3 &&
                !word.equals("with") && !word.equals("from") &&
                !word.equals("pack") && !word.equals("size")) {
                searchTerms.append(word).append(" ");
            }
        }

        // If we filtered too much, use first word of original name
        String result = searchTerms.toString().trim();
        if (result.isEmpty() && words.length > 0) {
            result = words[0];
        }

        return result;
    }

    private Product convertApiProductToProduct(ProductData productData) {
        Product product = new Product(productData.getCode() != null ? productData.getCode() : "");
        product.setProductName(productData.getProductName());
        product.setBrand(productData.getBrands());
        product.setImageUrl(productData.getImageUrl());
        product.setNutriScore(productData.getNutritionGrade());
        product.setServingSize(productData.getServingSize());
        product.setIngredients(productData.getIngredientsText());
        product.setAllergens(productData.getAllergens());

        if (productData.getNutriments() != null) {
            // Prefer per-serving values, fallback to 100g values
            if (productData.getNutriments().getEnergyKcalServing() > 0) {
                product.setCalories(productData.getNutriments().getEnergyKcalServing());
                product.setProtein(productData.getNutriments().getProteinsServing());
                product.setCarbohydrates(productData.getNutriments().getCarbohydratesServing());
                product.setFat(productData.getNutriments().getFatServing());
                product.setFiber(productData.getNutriments().getFiberServing());
                product.setSugar(productData.getNutriments().getSugarsServing());
                product.setSodium(productData.getNutriments().getSodiumServing());
            } else {
                product.setCalories(productData.getNutriments().getEnergyKcal100g());
                product.setProtein(productData.getNutriments().getProteins100g());
                product.setCarbohydrates(productData.getNutriments().getCarbohydrates100g());
                product.setFat(productData.getNutriments().getFat100g());
                product.setFiber(productData.getNutriments().getFiber100g());
                product.setSugar(productData.getNutriments().getSugars100g());
                product.setSodium(productData.getNutriments().getSodium100g());
            }
        }

        return product;
    }

    private void displayHealthierAlternatives(List<Product> alternatives) {
        alternativesContainer.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);

        for (Product alternative : alternatives) {
            View itemView = inflater.inflate(R.layout.item_alternative_product,
                    alternativesContainer, false);

            ImageView image = itemView.findViewById(R.id.alternativeProductImage);
            TextView name = itemView.findViewById(R.id.alternativeProductName);
            TextView brand = itemView.findViewById(R.id.alternativeBrand);
            TextView reason = itemView.findViewById(R.id.alternativeReason);
            TextView nutriScoreView = itemView.findViewById(R.id.alternativeNutriScore);

            name.setText(alternative.getProductName() != null ?
                    alternative.getProductName() : "Unknown Product");
            brand.setText(alternative.getBrand() != null ?
                    alternative.getBrand() : "Unknown Brand");

            // Set reason why it's healthier
            reason.setText(getHealthierReason(alternative));

            // Set Nutri-Score
            if (alternative.getNutriScore() != null && !alternative.getNutriScore().isEmpty()) {
                String score = alternative.getNutriScore().toUpperCase();
                nutriScoreView.setText(score);
                nutriScoreView.setBackgroundColor(getNutriScoreColor(score.charAt(0)));
            } else {
                nutriScoreView.setVisibility(View.GONE);
            }

            // Load image
            if (alternative.getImageUrl() != null && !alternative.getImageUrl().isEmpty()) {
                Glide.with(this)
                        .load(alternative.getImageUrl())
                        .placeholder(R.drawable.ic_launcher_foreground)
                        .into(image);
            }

            // Click to view product details
            itemView.setOnClickListener(v -> {
                // Track healthy choice
                GamificationManager gamificationManager = new GamificationManager(this);
                List<Achievement> unlockedAchievements = gamificationManager.trackHealthyChoice();

                // Show achievement unlock notification
                if (!unlockedAchievements.isEmpty()) {
                    for (Achievement achievement : unlockedAchievements) {
                        Toast.makeText(this,
                                "🏆 Achievement Unlocked: " + achievement.getTitle(),
                                Toast.LENGTH_LONG).show();
                    }
                }

                Intent intent = new Intent(this, ProductResultActivity.class);
                intent.putExtra("barcode", alternative.getBarcode());
                startActivity(intent);
            });

            alternativesContainer.addView(itemView);
        }

        alternativesCard.setVisibility(View.VISIBLE);
    }

    private String getHealthierReason(Product alternative) {
        List<String> reasons = new ArrayList<>();

        // Compare Nutri-Score
        if (currentProduct.getNutriScore() != null && alternative.getNutriScore() != null) {
            if (getNutriScoreValue(alternative.getNutriScore()) <
                    getNutriScoreValue(currentProduct.getNutriScore())) {
                reasons.add("Better Nutri-Score");
            }
        }

        // Compare calories
        if (alternative.getCalories() < currentProduct.getCalories() - 20) {
            reasons.add("Lower calories");
        }

        // Compare sugar
        if (alternative.getSugar() < currentProduct.getSugar() - 2) {
            reasons.add("Less sugar");
        }

        // Compare protein
        if (alternative.getProtein() > currentProduct.getProtein() + 2) {
            reasons.add("More protein");
        }

        // Compare fiber
        if (alternative.getFiber() > currentProduct.getFiber() + 1) {
            reasons.add("More fiber");
        }

        if (reasons.isEmpty()) {
            return "Healthier overall";
        }

        return reasons.size() == 1 ? reasons.get(0) :
                reasons.get(0) + " & " + (reasons.size() - 1) + " more";
    }

    private int getNutriScoreValue(String score) {
        if (score == null || score.isEmpty()) return 99;
        switch (score.toUpperCase().charAt(0)) {
            case 'A': return 1;
            case 'B': return 2;
            case 'C': return 3;
            case 'D': return 4;
            case 'E': return 5;
            default: return 99;
        }
    }

    private int getNutriScoreColor(char score) {
        switch (score) {
            case 'A': return getResources().getColor(R.color.nutri_a);
            case 'B': return getResources().getColor(R.color.nutri_b);
            case 'C': return getResources().getColor(R.color.nutri_c);
            case 'D': return getResources().getColor(R.color.nutri_d);
            case 'E': return getResources().getColor(R.color.nutri_e);
            default: return getResources().getColor(R.color.text_secondary);
        }
    }

    private int calculateHealthScore(Product product) {
        int score = 0;

        // Nutri-Score (50 points max)
        String nutriScore = product.getNutriScore();
        if (nutriScore != null && !nutriScore.isEmpty()) {
            switch (nutriScore.toUpperCase().charAt(0)) {
                case 'A': score += 50; break;
                case 'B': score += 40; break;
                case 'C': score += 30; break;
                case 'D': score += 20; break;
                case 'E': score += 10; break;
            }
        }

        // Lower calories (20 points max)
        score += Math.max(0, 20 - (int)(product.getCalories() / 50));

        // Higher protein (15 points max)
        score += Math.min(15, (int)(product.getProtein() * 2));

        // Higher fiber (10 points max)
        score += Math.min(10, (int)(product.getFiber() * 2));

        // Lower sugar (15 points max)
        score += Math.max(0, 15 - (int)(product.getSugar() / 2));

        // Lower sodium (10 points max)
        score += Math.max(0, 10 - (int)(product.getSodium() * 1000 / 100));

        return score;
    }

    private void setupCompareButton() {
        updateCompareButtonText();

        compareButton.setOnClickListener(v -> {
            if (currentProduct == null) {
                Toast.makeText(this, "Product not loaded yet", Toast.LENGTH_SHORT).show();
                return;
            }

            if (ComparisonManager.isEmpty()) {
                // First product selected
                ComparisonManager.addProduct(currentProduct);
                Toast.makeText(this, "Product 1 selected. Scan another product to compare.",
                        Toast.LENGTH_LONG).show();
                updateCompareButtonText();
            } else if (ComparisonManager.hasOneProduct()) {
                // Second product selected - launch comparison
                ComparisonManager.addProduct(currentProduct);

                Intent intent = new Intent(this, ProductComparisonActivity.class);
                intent.putExtra("product1", ComparisonManager.getProduct1());
                intent.putExtra("product2", ComparisonManager.getProduct2());
                startActivity(intent);

                // Clear comparison after launching
                ComparisonManager.clear();
                updateCompareButtonText();

                Toast.makeText(this, "Comparison started!", Toast.LENGTH_SHORT).show();
            } else {
                // Already have 2 products - clear and start fresh
                ComparisonManager.clear();
                ComparisonManager.addProduct(currentProduct);
                Toast.makeText(this, "Previous selection cleared. Product 1 selected.",
                        Toast.LENGTH_LONG).show();
                updateCompareButtonText();
            }
        });
    }

    private void updateCompareButtonText() {
        if (ComparisonManager.isEmpty()) {
            compareButton.setText("Select for Comparison");
        } else if (ComparisonManager.hasOneProduct()) {
            compareButton.setText("Select Product 2 to Compare");
        } else {
            compareButton.setText("Clear Selection");
        }
    }

    private void showProductNotFoundDialog(String errorMessage) {
        String title = "Product Not Found";
        String message = "This product is not available in our database.";

        // Customize message based on error type
        if (errorMessage.toLowerCase().contains("network")) {
            title = "Network Error";
            message = "Unable to connect to the server. Please check your internet connection and try again.";
        } else if (errorMessage.toLowerCase().contains("not found")) {
            title = "Product Not Found";
            message = "This product is not available in our database. Please try scanning a different product or search manually.";
        }

        new MaterialAlertDialogBuilder(this)
                .setTitle(title)
                .setMessage(message)
                .setIcon(R.drawable.ic_launcher_foreground)
                .setPositiveButton("OK", (dialog, which) -> {
                    dialog.dismiss();
                    finish(); // Close activity and return to scanner
                })
                .setCancelable(false) // Force user to click OK
                .show();
    }
}
