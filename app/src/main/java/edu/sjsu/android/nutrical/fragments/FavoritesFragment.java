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

public class FavoritesFragment extends Fragment {
    private RecyclerView favoritesRecyclerView;
    private TextView emptyFavoritesText;
    private ProductViewModel productViewModel;
    private ProductAdapter productAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_favorites, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initializeViews(view);
        setupViewModel();
        setupRecyclerView();
    }

    private void initializeViews(View view) {
        favoritesRecyclerView = view.findViewById(R.id.favoritesRecyclerView);
        emptyFavoritesText = view.findViewById(R.id.emptyFavoritesText);
    }

    private void setupViewModel() {
        productViewModel = new ViewModelProvider(this).get(ProductViewModel.class);

        productViewModel.getFavoriteProducts().observe(getViewLifecycleOwner(), products -> {
            if (products != null && !products.isEmpty()) {
                productAdapter.setProducts(products);
                favoritesRecyclerView.setVisibility(View.VISIBLE);
                emptyFavoritesText.setVisibility(View.GONE);
            } else {
                favoritesRecyclerView.setVisibility(View.GONE);
                emptyFavoritesText.setVisibility(View.VISIBLE);
            }
        });
    }

    private void setupRecyclerView() {
        productAdapter = new ProductAdapter(new ArrayList<>(), product -> {
            Intent intent = new Intent(getActivity(), ProductResultActivity.class);
            intent.putExtra("barcode", product.getBarcode());
            startActivity(intent);
        });

        // Set favorite click listener
        productAdapter.setOnFavoriteClickListener(product -> {
            productViewModel.toggleFavorite(product);
        });

        favoritesRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        favoritesRecyclerView.setAdapter(productAdapter);
    }
}
