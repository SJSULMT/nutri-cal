package edu.sjsu.android.nutrical.api;

import edu.sjsu.android.nutrical.models.api.OpenFoodFactsResponse;
import edu.sjsu.android.nutrical.models.api.SearchResponse;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface OpenFoodFactsApi {
    @GET("api/v0/product/{barcode}.json")
    Call<OpenFoodFactsResponse> getProduct(@Path("barcode") String barcode);

    @GET("cgi/search.pl")
    Call<SearchResponse> searchProducts(
            @Query("search_terms") String searchTerms,
            @Query("page") int page,
            @Query("page_size") int pageSize,
            @Query("json") int json
    );
}
