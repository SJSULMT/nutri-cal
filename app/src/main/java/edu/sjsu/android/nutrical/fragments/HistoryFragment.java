package edu.sjsu.android.nutrical.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

import edu.sjsu.android.nutrical.ComparisonActivity;
import edu.sjsu.android.nutrical.ProductResultActivity;
import edu.sjsu.android.nutrical.R;
import edu.sjsu.android.nutrical.adapters.ProductAdapter;
import edu.sjsu.android.nutrical.models.Product;
import edu.sjsu.android.nutrical.viewmodels.ProductViewModel;

public class HistoryFragment extends Fragment {
    private RecyclerView historyRecyclerView;
    private TextView emptyHistoryText;
    private TextView selectionHintText;
    private MaterialButton compareButton;
    private MaterialButton compareSelectedButton;
    private ProductViewModel productViewModel;
    private ProductAdapter productAdapter;
    private boolean isSelectionMode = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_history, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initializeViews(view);
        setupViewModel();
        setupRecyclerView();
    }

    private void initializeViews(View view) {
        historyRecyclerView = view.findViewById(R.id.historyRecyclerView);
        emptyHistoryText = view.findViewById(R.id.emptyHistoryText);
        selectionHintText = view.findViewById(R.id.selectionHintText);
        compareButton = view.findViewById(R.id.compareButton);
        compareSelectedButton = view.findViewById(R.id.compareSelectedButton);

        compareButton.setOnClickListener(v -> toggleSelectionMode());
        compareSelectedButton.setOnClickListener(v -> startComparison());
    }

    private void toggleSelectionMode() {
        isSelectionMode = !isSelectionMode;

        if (isSelectionMode) {
            compareButton.setText("Cancel");
            selectionHintText.setVisibility(View.VISIBLE);
            productAdapter.setSelectionMode(true);
        } else {
            compareButton.setText("Compare");
            selectionHintText.setVisibility(View.GONE);
            compareSelectedButton.setVisibility(View.GONE);
            productAdapter.setSelectionMode(false);
        }
    }

    private void startComparison() {
        List<Product> selectedProducts = productAdapter.getSelectedProducts();

        if (selectedProducts.size() < 2) {
            Toast.makeText(getContext(), "Please select at least 2 products", Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedProducts.size() > 3) {
            Toast.makeText(getContext(), "Please select maximum 3 products", Toast.LENGTH_SHORT).show();
            return;
        }

        // Extract barcodes from selected products
        ArrayList<String> barcodes = new ArrayList<>();
        for (Product product : selectedProducts) {
            barcodes.add(product.getBarcode());
        }

        // Start ComparisonActivity with barcodes
        Intent intent = new Intent(getActivity(), ComparisonActivity.class);
        intent.putStringArrayListExtra("barcodes", barcodes);
        startActivity(intent);

        // Exit selection mode
        toggleSelectionMode();
    }

    private void setupViewModel() {
        productViewModel = new ViewModelProvider(this).get(ProductViewModel.class);

        productViewModel.getAllProducts().observe(getViewLifecycleOwner(), products -> {
            if (products != null && !products.isEmpty()) {
                productAdapter.setProducts(products);
                historyRecyclerView.setVisibility(View.VISIBLE);
                emptyHistoryText.setVisibility(View.GONE);
            } else {
                historyRecyclerView.setVisibility(View.GONE);
                emptyHistoryText.setVisibility(View.VISIBLE);
            }
        });
    }

    private void setupRecyclerView() {
        productAdapter = new ProductAdapter(new ArrayList<>(), product -> {
            if (!isSelectionMode) {
                Intent intent = new Intent(getActivity(), ProductResultActivity.class);
                intent.putExtra("barcode", product.getBarcode());
                startActivity(intent);
            }
        });

        // Set favorite click listener
        productAdapter.setOnFavoriteClickListener(product -> {
            productViewModel.toggleFavorite(product);
        });

        // Set selection changed listener
        productAdapter.setOnSelectionChangedListener(count -> {
            if (count >= 2 && count <= 3) {
                compareSelectedButton.setVisibility(View.VISIBLE);
                compareSelectedButton.setText("Compare " + count + " Products");
            } else {
                compareSelectedButton.setVisibility(View.GONE);
            }
        });

        historyRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        historyRecyclerView.setAdapter(productAdapter);
    }
}
