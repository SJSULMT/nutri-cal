package edu.sjsu.android.nutrical.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Delete;
import androidx.room.Update;

import java.util.List;

import edu.sjsu.android.nutrical.models.Product;

@Dao
public interface ProductDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(Product product);

    @Query("SELECT * FROM products ORDER BY scanTimestamp DESC")
    LiveData<List<Product>> getAllProducts();

    @Query("SELECT * FROM products WHERE barcode = :barcode LIMIT 1")
    Product getProductByBarcode(String barcode);

    @Query("SELECT * FROM products ORDER BY scanTimestamp DESC LIMIT :limit")
    LiveData<List<Product>> getRecentProducts(int limit);

    @Delete
    void delete(Product product);

    @Query("DELETE FROM products")
    void deleteAll();

    @Update
    void update(Product product);

    @Query("SELECT * FROM products WHERE isFavorite = 1 ORDER BY scanTimestamp DESC")
    LiveData<List<Product>> getFavoriteProducts();

    @Query("UPDATE products SET isFavorite = :isFavorite WHERE barcode = :barcode")
    void updateFavoriteStatus(String barcode, boolean isFavorite);
}
