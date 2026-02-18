package edu.sjsu.android.nutrical;

import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.android.material.appbar.MaterialToolbar;

import java.util.ArrayList;
import java.util.List;

import edu.sjsu.android.nutrical.api.RetrofitClient;
import edu.sjsu.android.nutrical.models.api.OpenFoodFactsResponse;
import edu.sjsu.android.nutrical.models.api.ProductData;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ComparisonActivity extends AppCompatActivity {
    private LinearLayout loadingLayout;
    private HorizontalScrollView comparisonScrollView;
    private LinearLayout comparisonTableLayout;
    private MaterialToolbar toolbar;

    private ArrayList<String> barcodes;
    private List<ProductData> products = new ArrayList<>();
    private int loadedCount = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_comparison);

        initializeViews();
        setupToolbar();
        loadProducts();
    }

    private void initializeViews() {
        loadingLayout = findViewById(R.id.loadingLayout);
        comparisonScrollView = findViewById(R.id.comparisonScrollView);
        comparisonTableLayout = findViewById(R.id.comparisonTableLayout);
        toolbar = findViewById(R.id.toolbar);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void loadProducts() {
        barcodes = getIntent().getStringArrayListExtra("barcodes");

        if (barcodes == null || barcodes.isEmpty()) {
            Toast.makeText(this, "No products to compare", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Fetch each product from API
        for (String barcode : barcodes) {
            fetchProduct(barcode);
        }
    }

    private void fetchProduct(String barcode) {
        RetrofitClient.getApiService().getProduct(barcode)
                .enqueue(new Callback<OpenFoodFactsResponse>() {
                    @Override
                    public void onResponse(Call<OpenFoodFactsResponse> call, Response<OpenFoodFactsResponse> response) {
                        if (response.isSuccessful() && response.body() != null &&
                                response.body().isProductFound()) {
                            products.add(response.body().getProduct());
                        }

                        loadedCount++;
                        if (loadedCount == barcodes.size()) {
                            runOnUiThread(() -> displayComparison());
                        }
                    }

                    @Override
                    public void onFailure(Call<OpenFoodFactsResponse> call, Throwable t) {
                        loadedCount++;
                        runOnUiThread(() -> {
                            Toast.makeText(ComparisonActivity.this,
                                    "Failed to load product: " + t.getMessage(),
                                    Toast.LENGTH_SHORT).show();
                        });

                        if (loadedCount == barcodes.size()) {
                            runOnUiThread(() -> displayComparison());
                        }
                    }
                });
    }

    private void displayComparison() {
        if (products.isEmpty()) {
            Toast.makeText(this, "No products loaded", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadingLayout.setVisibility(View.GONE);
        comparisonScrollView.setVisibility(View.VISIBLE);

        buildComparisonTable();
    }

    private void buildComparisonTable() {
        comparisonTableLayout.removeAllViews();

        // Header row with product images and names
        addHeaderRow();

        // Nutrition comparison rows
        addComparisonRow("Calories", product -> {
            if (product.getNutriments() != null) {
                double cal = product.getNutriments().getEnergyKcalServing() > 0 ?
                        product.getNutriments().getEnergyKcalServing() :
                        product.getNutriments().getEnergyKcal100g();
                return String.format("%.0f kcal", cal);
            }
            return "N/A";
        });

        addComparisonRow("Protein", product -> {
            if (product.getNutriments() != null) {
                double val = product.getNutriments().getProteinsServing() > 0 ?
                        product.getNutriments().getProteinsServing() :
                        product.getNutriments().getProteins100g();
                return String.format("%.1f g", val);
            }
            return "N/A";
        });

        addComparisonRow("Carbohydrates", product -> {
            if (product.getNutriments() != null) {
                double val = product.getNutriments().getCarbohydratesServing() > 0 ?
                        product.getNutriments().getCarbohydratesServing() :
                        product.getNutriments().getCarbohydrates100g();
                return String.format("%.1f g", val);
            }
            return "N/A";
        });

        addComparisonRow("Fat", product -> {
            if (product.getNutriments() != null) {
                double val = product.getNutriments().getFatServing() > 0 ?
                        product.getNutriments().getFatServing() :
                        product.getNutriments().getFat100g();
                return String.format("%.1f g", val);
            }
            return "N/A";
        });

        addComparisonRow("Fiber", product -> {
            if (product.getNutriments() != null) {
                double val = product.getNutriments().getFiberServing() > 0 ?
                        product.getNutriments().getFiberServing() :
                        product.getNutriments().getFiber100g();
                return String.format("%.1f g", val);
            }
            return "N/A";
        });

        addComparisonRow("Sugar", product -> {
            if (product.getNutriments() != null) {
                double val = product.getNutriments().getSugarsServing() > 0 ?
                        product.getNutriments().getSugarsServing() :
                        product.getNutriments().getSugars100g();
                return String.format("%.1f g", val);
            }
            return "N/A";
        });

        addComparisonRow("Sodium", product -> {
            if (product.getNutriments() != null) {
                double val = product.getNutriments().getSodiumServing() > 0 ?
                        product.getNutriments().getSodiumServing() :
                        product.getNutriments().getSodium100g();
                return String.format("%.1f mg", val * 1000); // Convert g to mg
            }
            return "N/A";
        });

        addComparisonRow("Nutri-Score", product -> {
            String score = product.getNutritionGrade();
            return score != null ? score.toUpperCase() : "N/A";
        });

        addComparisonRow("Brand", ProductData::getBrands);

        addComparisonRow("Serving Size", ProductData::getServingSize);
    }

    private void addHeaderRow() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(8, 8, 8, 8);

        // Label column
        TextView labelView = createCell("", true);
        labelView.setMinWidth(150);
        row.addView(labelView);

        // Product columns
        for (ProductData product : products) {
            LinearLayout productColumn = new LinearLayout(this);
            productColumn.setOrientation(LinearLayout.VERTICAL);
            productColumn.setPadding(8, 8, 8, 8);
            productColumn.setGravity(Gravity.CENTER);
            productColumn.setMinimumWidth(200);

            // Product image
            ImageView imageView = new ImageView(this);
            LinearLayout.LayoutParams imageParams = new LinearLayout.LayoutParams(120, 120);
            imageParams.setMargins(0, 0, 0, 8);
            imageView.setLayoutParams(imageParams);
            imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);

            if (product.getImageUrl() != null && !product.getImageUrl().isEmpty()) {
                Glide.with(this)
                        .load(product.getImageUrl())
                        .placeholder(R.drawable.ic_launcher_foreground)
                        .error(R.drawable.ic_launcher_foreground)
                        .into(imageView);
            } else {
                imageView.setImageResource(R.drawable.ic_launcher_foreground);
            }

            productColumn.addView(imageView);

            // Product name
            TextView nameView = new TextView(this);
            nameView.setText(product.getProductName() != null ?
                    product.getProductName() : "Unknown Product");
            nameView.setTextSize(14);
            nameView.setTypeface(null, Typeface.BOLD);
            nameView.setGravity(Gravity.CENTER);
            nameView.setMaxLines(2);
            productColumn.addView(nameView);

            row.addView(productColumn);
        }

        comparisonTableLayout.addView(row);
        addDivider();
    }

    private void addComparisonRow(String label, ValueExtractor extractor) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(8, 8, 8, 8);

        // Label
        TextView labelView = createCell(label, true);
        labelView.setMinWidth(150);
        row.addView(labelView);

        // Extract values
        List<String> values = new ArrayList<>();
        for (ProductData product : products) {
            values.add(extractor.extract(product));
        }

        // Find if there are differences
        boolean hasDifferences = false;
        String firstValue = values.get(0);
        for (String value : values) {
            if (!value.equals(firstValue)) {
                hasDifferences = true;
                break;
            }
        }

        // Add value cells
        for (String value : values) {
            TextView valueView = createCell(value, false);
            valueView.setMinWidth(200);

            // Highlight differences with accent color
            if (hasDifferences && !value.equals("N/A")) {
                valueView.setBackgroundColor(getColor(R.color.accent));
                valueView.setAlpha(0.3f);
            }

            row.addView(valueView);
        }

        comparisonTableLayout.addView(row);
        addDivider();
    }

    private TextView createCell(String text, boolean isHeader) {
        TextView textView = new TextView(this);
        textView.setText(text != null ? text : "N/A");
        textView.setPadding(12, 12, 12, 12);
        textView.setGravity(Gravity.CENTER);
        textView.setTextSize(isHeader ? 16 : 14);

        if (isHeader) {
            textView.setTypeface(null, Typeface.BOLD);
            textView.setTextColor(getColor(R.color.primary));
        } else {
            textView.setTextColor(getColor(R.color.text_primary));
        }

        return textView;
    }

    private void addDivider() {
        View divider = new View(this);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 1);
        divider.setLayoutParams(params);
        divider.setBackgroundColor(getColor(R.color.divider));
        comparisonTableLayout.addView(divider);
    }

    interface ValueExtractor {
        String extract(ProductData product);
    }
}
