package edu.sjsu.android.nutrical.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

import edu.sjsu.android.nutrical.ProductResultActivity;
import edu.sjsu.android.nutrical.R;
import edu.sjsu.android.nutrical.adapters.ProductAdapter;
import edu.sjsu.android.nutrical.viewmodels.ProductViewModel;

public class HomeFragment extends Fragment {
    private RecyclerView recentScansRecyclerView;
    private TextView emptyStateText;
    private ProductViewModel productViewModel;
    private ProductAdapter productAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initializeViews(view);
        setupViewModel();
        setupRecyclerView();
    }

    private void initializeViews(View view) {
        recentScansRecyclerView = view.findViewById(R.id.recentScansRecyclerView);
        emptyStateText = view.findViewById(R.id.emptyStateText);
    }

    private void setupViewModel() {
        productViewModel = new ViewModelProvider(this).get(ProductViewModel.class);

        // Observe recent scans
        productViewModel.getRecentProducts(10).observe(getViewLifecycleOwner(), products -> {
            if (products != null && !products.isEmpty()) {
                productAdapter.setProducts(products);
                recentScansRecyclerView.setVisibility(View.VISIBLE);
                emptyStateText.setVisibility(View.GONE);
            } else {
                recentScansRecyclerView.setVisibility(View.GONE);
                emptyStateText.setVisibility(View.VISIBLE);
            }
        });
    }

    private void setupRecyclerView() {
        productAdapter = new ProductAdapter(new ArrayList<>(), product -> {
            // Open product details
            Intent intent = new Intent(getActivity(), ProductResultActivity.class);
            intent.putExtra("barcode", product.getBarcode());
            startActivity(intent);
        });

        // Set favorite click listener
        productAdapter.setOnFavoriteClickListener(product -> {
            productViewModel.toggleFavorite(product);
        });

        recentScansRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recentScansRecyclerView.setAdapter(productAdapter);
    }

    @Override
    public void onResume() {
        super.onResume();
        // Data will automatically refresh via LiveData observer
    }
}
