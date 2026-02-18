package edu.sjsu.android.nutrical.repository;

import android.app.Application;
import android.util.LruCache;
import androidx.lifecycle.LiveData;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import edu.sjsu.android.nutrical.database.AppDatabase;
import edu.sjsu.android.nutrical.database.ProductDao;
import edu.sjsu.android.nutrical.models.Product;
import edu.sjsu.android.nutrical.models.api.OpenFoodFactsResponse;
import edu.sjsu.android.nutrical.models.api.ProductData;
import edu.sjsu.android.nutrical.models.api.Nutriments;
import edu.sjsu.android.nutrical.api.OpenFoodFactsApi;
import edu.sjsu.android.nutrical.api.RetrofitClient;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProductRepository {
    private ProductDao productDao;
    private OpenFoodFactsApi apiService;
    private LiveData<List<Product>> allProducts;

    // In-memory cache for fast access (stores last 50 products)
    private LruCache<String, Product> productCache;
    private ExecutorService executorService;

    public ProductRepository(Application application) {
        AppDatabase database = AppDatabase.getDatabase(application);
        productDao = database.productDao();
        apiService = RetrofitClient.getApiService();
        allProducts = productDao.getAllProducts();

        // Initialize cache: 50 products max, about 1MB memory
        int maxMemory = (int) (Runtime.getRuntime().maxMemory() / 1024);
        int cacheSize = maxMemory / 8; // Use 1/8 of available memory
        productCache = new LruCache<>(Math.min(cacheSize, 50));

        // Background executor for database operations
        executorService = Executors.newSingleThreadExecutor();
    }

    /**
     * Get product with triple-layer optimization:
     * 1. Check memory cache (instant)
     * 2. Check database (fast)
     * 3. Fetch from API (slow)
     */
    public void getProductFast(String barcode, ProductFetchCallback callback) {
        // Layer 1: Check memory cache (instant access)
        Product cachedProduct = productCache.get(barcode);
        if (cachedProduct != null) {
            callback.onSuccess(cachedProduct);
            return;
        }

        // Layer 2: Check database (fast access)
        executorService.execute(() -> {
            Product dbProduct = productDao.getProductByBarcode(barcode);
            if (dbProduct != null) {
                // Store in cache for next time
                productCache.put(barcode, dbProduct);
                callback.onSuccess(dbProduct);
            } else {
                // Layer 3: Fetch from API (slow, but necessary)
                fetchProductFromApi(barcode, callback);
            }
        });
    }

    public LiveData<List<Product>> getAllProducts() {
        return allProducts;
    }

    public LiveData<List<Product>> getRecentProducts(int limit) {
        return productDao.getRecentProducts(limit);
    }

    public LiveData<List<Product>> getFavoriteProducts() {
        return productDao.getFavoriteProducts();
    }

    public void insert(Product product) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            productDao.insert(product);
        });
    }

    public void update(Product product) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            productDao.update(product);
        });
    }

    public void delete(Product product) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            productDao.delete(product);
        });
    }

    public void toggleFavorite(Product product) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            boolean newFavoriteStatus = !product.isFavorite();
            productDao.updateFavoriteStatus(product.getBarcode(), newFavoriteStatus);
        });
    }

    public void fetchProductFromApi(String barcode, ProductFetchCallback callback) {
        apiService.getProduct(barcode).enqueue(new Callback<OpenFoodFactsResponse>() {
            @Override
            public void onResponse(Call<OpenFoodFactsResponse> call, Response<OpenFoodFactsResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    OpenFoodFactsResponse apiResponse = response.body();
                    if (apiResponse.isProductFound()) {
                        Product product = convertApiProductToProduct(apiResponse.getProduct());

                        // Store in cache for instant future access
                        productCache.put(barcode, product);

                        // Save to database for offline access
                        insert(product);

                        callback.onSuccess(product);
                    } else {
                        callback.onError("Product not found in database");
                    }
                } else {
                    callback.onError("Failed to fetch product data");
                }
            }

            @Override
            public void onFailure(Call<OpenFoodFactsResponse> call, Throwable t) {
                callback.onError("Network error: " + t.getMessage());
            }
        });
    }

    private Product convertApiProductToProduct(ProductData productData) {
        Product product = new Product(productData.getCode());
        product.setProductName(productData.getProductName());
        product.setBrand(productData.getBrands());
        product.setImageUrl(productData.getImageUrl());
        product.setNutriScore(productData.getNutritionGrade());
        product.setServingSize(productData.getServingSize());
        product.setIngredients(productData.getIngredientsText());
        product.setAllergens(productData.getAllergens());

        Nutriments nutriments = productData.getNutriments();
        if (nutriments != null) {
            // Prefer per-serving values, fallback to 100g values
            if (nutriments.getEnergyKcalServing() > 0) {
                product.setCalories(nutriments.getEnergyKcalServing());
                product.setProtein(nutriments.getProteinsServing());
                product.setCarbohydrates(nutriments.getCarbohydratesServing());
                product.setFat(nutriments.getFatServing());
                product.setFiber(nutriments.getFiberServing());
                product.setSugar(nutriments.getSugarsServing());
                product.setSodium(nutriments.getSodiumServing());
            } else {
                product.setCalories(nutriments.getEnergyKcal100g());
                product.setProtein(nutriments.getProteins100g());
                product.setCarbohydrates(nutriments.getCarbohydrates100g());
                product.setFat(nutriments.getFat100g());
                product.setFiber(nutriments.getFiber100g());
                product.setSugar(nutriments.getSugars100g());
                product.setSodium(nutriments.getSodium100g());
            }
        }

        return product;
    }

    public interface ProductFetchCallback {
        void onSuccess(Product product);
        void onError(String error);
    }
}
