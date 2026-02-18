package edu.sjsu.android.nutrical;

import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;

import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.google.android.material.card.MaterialCardView;

import java.util.List;

import edu.sjsu.android.nutrical.models.Achievement;
import edu.sjsu.android.nutrical.models.Product;
import edu.sjsu.android.nutrical.utils.GamificationManager;

public class ProductComparisonActivity extends AppCompatActivity {
    private ImageView product1Image, product2Image;
    private TextView product1Name, product2Name;
    private TextView product1Brand, product2Brand;
    private TextView product1NutriScore, product2NutriScore;
    private LinearLayout comparisonTable;
    private MaterialCardView healthierAlternativeCard;
    private TextView healthierReasonText;

    private Product product1, product2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_product_comparison);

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

        // Get products from intent
        product1 = (Product) getIntent().getSerializableExtra("product1");
        product2 = (Product) getIntent().getSerializableExtra("product2");

        if (product1 != null && product2 != null) {
            displayComparison();

            // Track comparison for gamification
            GamificationManager gamificationManager = new GamificationManager(this);
            List<Achievement> unlockedAchievements = gamificationManager.trackComparison();

            // Show achievement unlock notification
            if (!unlockedAchievements.isEmpty()) {
                for (Achievement achievement : unlockedAchievements) {
                    Toast.makeText(this,
                            "🏆 Achievement Unlocked: " + achievement.getTitle(),
                            Toast.LENGTH_LONG).show();
                }
            }
        }
    }

    private void initializeViews() {
        product1Image = findViewById(R.id.product1Image);
        product2Image = findViewById(R.id.product2Image);
        product1Name = findViewById(R.id.product1Name);
        product2Name = findViewById(R.id.product2Name);
        product1Brand = findViewById(R.id.product1Brand);
        product2Brand = findViewById(R.id.product2Brand);
        product1NutriScore = findViewById(R.id.product1NutriScore);
        product2NutriScore = findViewById(R.id.product2NutriScore);
        comparisonTable = findViewById(R.id.comparisonTable);
        healthierAlternativeCard = findViewById(R.id.healthierAlternativeCard);
        healthierReasonText = findViewById(R.id.healthierReasonText);
    }

    private void displayComparison() {
        // Display product 1 info
        product1Name.setText(product1.getProductName());
        product1Brand.setText(product1.getBrand());
        displayNutriScore(product1NutriScore, product1.getNutriScore());
        if (product1.getImageUrl() != null) {
            Glide.with(this).load(product1.getImageUrl()).into(product1Image);
        }

        // Display product 2 info
        product2Name.setText(product2.getProductName());
        product2Brand.setText(product2.getBrand());
        displayNutriScore(product2NutriScore, product2.getNutriScore());
        if (product2.getImageUrl() != null) {
            Glide.with(this).load(product2.getImageUrl()).into(product2Image);
        }

        // Build comparison table
        buildComparisonTable();

        // Determine healthier alternative
        determineHealthierAlternative();
    }

    private void displayNutriScore(TextView textView, String score) {
        if (score != null && !score.isEmpty()) {
            textView.setText(score.toUpperCase());
            textView.setVisibility(View.VISIBLE);

            switch (score.toUpperCase().charAt(0)) {
                case 'A': textView.setBackgroundColor(getResources().getColor(R.color.nutri_a)); break;
                case 'B': textView.setBackgroundColor(getResources().getColor(R.color.nutri_b)); break;
                case 'C': textView.setBackgroundColor(getResources().getColor(R.color.nutri_c)); break;
                case 'D': textView.setBackgroundColor(getResources().getColor(R.color.nutri_d)); break;
                case 'E': textView.setBackgroundColor(getResources().getColor(R.color.nutri_e)); break;
            }
        } else {
            textView.setVisibility(View.GONE);
        }
    }

    private void buildComparisonTable() {
        addComparisonRow("Calories", product1.getCalories(), product2.getCalories(), " kcal", false);
        addComparisonRow("Protein", product1.getProtein(), product2.getProtein(), "g", true);
        addComparisonRow("Carbs", product1.getCarbohydrates(), product2.getCarbohydrates(), "g", false);
        addComparisonRow("Fat", product1.getFat(), product2.getFat(), "g", false);
        addComparisonRow("Fiber", product1.getFiber(), product2.getFiber(), "g", true);
        addComparisonRow("Sugar", product1.getSugar(), product2.getSugar(), "g", false);
        addComparisonRow("Sodium", product1.getSodium() * 1000, product2.getSodium() * 1000, "mg", false);
    }

    private void addComparisonRow(String label, double value1, double value2, String unit, boolean higherIsBetter) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, 8, 0, 8);
        row.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        // Label
        TextView labelView = new TextView(this);
        labelView.setText(label);
        labelView.setTextSize(14);
        labelView.setLayoutParams(new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        // Value 1
        TextView value1View = new TextView(this);
        value1View.setText(String.format("%.1f%s", value1, unit));
        value1View.setTextSize(14);
        value1View.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        value1View.setLayoutParams(new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        // Value 2
        TextView value2View = new TextView(this);
        value2View.setText(String.format("%.1f%s", value2, unit));
        value2View.setTextSize(14);
        value2View.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        value2View.setLayoutParams(new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        // Highlight better value
        if (higherIsBetter) {
            if (value1 > value2) {
                value1View.setTextColor(Color.GREEN);
                value1View.setTypeface(null, android.graphics.Typeface.BOLD);
            } else if (value2 > value1) {
                value2View.setTextColor(Color.GREEN);
                value2View.setTypeface(null, android.graphics.Typeface.BOLD);
            }
        } else {
            if (value1 < value2) {
                value1View.setTextColor(Color.GREEN);
                value1View.setTypeface(null, android.graphics.Typeface.BOLD);
            } else if (value2 < value1) {
                value2View.setTextColor(Color.GREEN);
                value2View.setTypeface(null, android.graphics.Typeface.BOLD);
            }
        }

        row.addView(labelView);
        row.addView(value1View);
        row.addView(value2View);

        comparisonTable.addView(row);
    }

    private void determineHealthierAlternative() {
        int product1Score = calculateHealthScore(product1);
        int product2Score = calculateHealthScore(product2);

        if (product1Score > product2Score) {
            showHealthierAlternative(1, product1Score - product2Score);
        } else if (product2Score > product1Score) {
            showHealthierAlternative(2, product2Score - product1Score);
        }
    }

    private int calculateHealthScore(Product product) {
        int score = 0;

        // Nutri-Score (higher weight)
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

        // Lower calories is better (up to 20 points)
        score += Math.max(0, 20 - (int)(product.getCalories() / 50));

        // Higher protein is better (up to 15 points)
        score += Math.min(15, (int)(product.getProtein() * 2));

        // Higher fiber is better (up to 10 points)
        score += Math.min(10, (int)(product.getFiber() * 2));

        // Lower sugar is better (up to 15 points)
        score += Math.max(0, 15 - (int)(product.getSugar() / 2));

        // Lower sodium is better (up to 10 points)
        score += Math.max(0, 10 - (int)(product.getSodium() * 1000 / 100));

        return score;
    }

    private void showHealthierAlternative(int productNumber, int scoreDifference) {
        healthierAlternativeCard.setVisibility(View.VISIBLE);

        String productName = productNumber == 1 ? product1.getProductName() : product2.getProductName();
        String reason = buildHealthierReason(productNumber == 1 ? product1 : product2,
                productNumber == 1 ? product2 : product1);

        healthierReasonText.setText("Product " + productNumber + " is the healthier choice.\n" + reason);
    }

    private String buildHealthierReason(Product better, Product worse) {
        StringBuilder reason = new StringBuilder();

        if (better.getCalories() < worse.getCalories()) {
            reason.append("• Lower calories\n");
        }
        if (better.getSugar() < worse.getSugar()) {
            reason.append("• Less sugar\n");
        }
        if (better.getProtein() > worse.getProtein()) {
            reason.append("• More protein\n");
        }
        if (better.getFiber() > worse.getFiber()) {
            reason.append("• More fiber\n");
        }
        if (better.getSodium() < worse.getSodium()) {
            reason.append("• Less sodium\n");
        }

        String betterNutri = better.getNutriScore();
        String worseNutri = worse.getNutriScore();
        if (betterNutri != null && worseNutri != null &&
            betterNutri.charAt(0) < worseNutri.charAt(0)) {
            reason.append("• Better Nutri-Score\n");
        }

        return reason.length() > 0 ? reason.toString() : "Overall better nutrition profile";
    }
}
