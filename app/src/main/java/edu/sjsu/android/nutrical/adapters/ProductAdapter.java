package edu.sjsu.android.nutrical.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import edu.sjsu.android.nutrical.R;
import edu.sjsu.android.nutrical.models.Product;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {
    private List<Product> products;
    private OnProductClickListener listener;
    private OnFavoriteClickListener favoriteListener;
    private boolean selectionMode = false;
    private Set<String> selectedProducts = new HashSet<>();
    private OnSelectionChangedListener selectionChangedListener;

    public interface OnProductClickListener {
        void onProductClick(Product product);
    }

    public interface OnFavoriteClickListener {
        void onFavoriteClick(Product product);
    }

    public interface OnSelectionChangedListener {
        void onSelectionChanged(int count);
    }

    public ProductAdapter(List<Product> products, OnProductClickListener listener) {
        this.products = products;
        this.listener = listener;
    }

    public void setOnFavoriteClickListener(OnFavoriteClickListener favoriteListener) {
        this.favoriteListener = favoriteListener;
    }

    public void setOnSelectionChangedListener(OnSelectionChangedListener selectionChangedListener) {
        this.selectionChangedListener = selectionChangedListener;
    }

    public void setSelectionMode(boolean enabled) {
        this.selectionMode = enabled;
        if (!enabled) {
            selectedProducts.clear();
        }
        notifyDataSetChanged();
    }

    public boolean isSelectionMode() {
        return selectionMode;
    }

    public List<Product> getSelectedProducts() {
        List<Product> selected = new ArrayList<>();
        for (Product product : products) {
            if (selectedProducts.contains(product.getBarcode())) {
                selected.add(product);
            }
        }
        return selected;
    }

    public int getSelectedCount() {
        return selectedProducts.size();
    }

    public void clearSelection() {
        selectedProducts.clear();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_product, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product product = products.get(position);
        holder.bind(product);
    }

    @Override
    public int getItemCount() {
        return products.size();
    }

    public void setProducts(List<Product> products) {
        this.products = products;
        notifyDataSetChanged();
    }

    class ProductViewHolder extends RecyclerView.ViewHolder {
        private ImageView productImage;
        private TextView productName;
        private TextView productBrand;
        private TextView productCalories;
        private ImageButton favoriteButton;
        private CheckBox selectionCheckBox;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            productImage = itemView.findViewById(R.id.productImage);
            productName = itemView.findViewById(R.id.productName);
            productBrand = itemView.findViewById(R.id.productBrand);
            productCalories = itemView.findViewById(R.id.productCalories);
            favoriteButton = itemView.findViewById(R.id.favoriteButton);
            selectionCheckBox = itemView.findViewById(R.id.selectionCheckBox);

            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    Product product = products.get(position);

                    if (selectionMode) {
                        // Toggle selection
                        toggleSelection(product);
                    } else if (listener != null) {
                        listener.onProductClick(product);
                    }
                }
            });

            selectionCheckBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && selectionMode) {
                    Product product = products.get(position);
                    if (isChecked) {
                        selectedProducts.add(product.getBarcode());
                    } else {
                        selectedProducts.remove(product.getBarcode());
                    }

                    if (selectionChangedListener != null) {
                        selectionChangedListener.onSelectionChanged(selectedProducts.size());
                    }
                }
            });

            favoriteButton.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && favoriteListener != null) {
                    favoriteListener.onFavoriteClick(products.get(position));
                }
            });
        }

        private void toggleSelection(Product product) {
            boolean isSelected = selectedProducts.contains(product.getBarcode());
            if (isSelected) {
                selectedProducts.remove(product.getBarcode());
            } else {
                selectedProducts.add(product.getBarcode());
            }
            selectionCheckBox.setChecked(!isSelected);

            if (selectionChangedListener != null) {
                selectionChangedListener.onSelectionChanged(selectedProducts.size());
            }
        }

        public void bind(Product product) {
            productName.setText(product.getProductName() != null ? product.getProductName() : "Unknown Product");
            productBrand.setText(product.getBrand() != null ? product.getBrand() : "Unknown Brand");
            productCalories.setText(String.format("%.0f cal", product.getCalories()));

            // Handle selection mode
            if (selectionMode) {
                selectionCheckBox.setVisibility(View.VISIBLE);
                selectionCheckBox.setChecked(selectedProducts.contains(product.getBarcode()));
                favoriteButton.setVisibility(View.GONE);
            } else {
                selectionCheckBox.setVisibility(View.GONE);
                favoriteButton.setVisibility(View.VISIBLE);

                // Set favorite icon
                if (product.isFavorite()) {
                    favoriteButton.setImageResource(android.R.drawable.star_big_on);
                } else {
                    favoriteButton.setImageResource(android.R.drawable.star_big_off);
                }
            }

            // Load product image
            if (product.getImageUrl() != null && !product.getImageUrl().isEmpty()) {
                Glide.with(itemView.getContext())
                        .load(product.getImageUrl())
                        .placeholder(R.drawable.ic_launcher_foreground)
                        .error(R.drawable.ic_launcher_foreground)
                        .into(productImage);
            } else {
                productImage.setImageResource(R.drawable.ic_launcher_foreground);
            }
        }
    }
}
