package edu.sjsu.android.nutrical.viewmodels;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import java.util.List;

import edu.sjsu.android.nutrical.models.Product;
import edu.sjsu.android.nutrical.repository.ProductRepository;

public class ProductViewModel extends AndroidViewModel {
    private ProductRepository repository;
    private LiveData<List<Product>> allProducts;

    public ProductViewModel(@NonNull Application application) {
        super(application);
        repository = new ProductRepository(application);
        allProducts = repository.getAllProducts();
    }

    public LiveData<List<Product>> getAllProducts() {
        return allProducts;
    }

    public LiveData<List<Product>> getRecentProducts(int limit) {
        return repository.getRecentProducts(limit);
    }

    public LiveData<List<Product>> getFavoriteProducts() {
        return repository.getFavoriteProducts();
    }

    public void insert(Product product) {
        repository.insert(product);
    }

    public void update(Product product) {
        repository.update(product);
    }

    public void delete(Product product) {
        repository.delete(product);
    }

    public void toggleFavorite(Product product) {
        repository.toggleFavorite(product);
    }

    public void fetchProductFromApi(String barcode, ProductRepository.ProductFetchCallback callback) {
        repository.fetchProductFromApi(barcode, callback);
    }

    public void getProductFast(String barcode, ProductRepository.ProductFetchCallback callback) {
        repository.getProductFast(barcode, callback);
    }
}
