package edu.sjsu.android.nutrical.models.api;

import com.google.gson.annotations.SerializedName;

public class OpenFoodFactsResponse {
    @SerializedName("status")
    private int status;

    @SerializedName("status_verbose")
    private String statusVerbose;

    @SerializedName("product")
    private ProductData product;

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getStatusVerbose() {
        return statusVerbose;
    }

    public void setStatusVerbose(String statusVerbose) {
        this.statusVerbose = statusVerbose;
    }

    public ProductData getProduct() {
        return product;
    }

    public void setProduct(ProductData product) {
        this.product = product;
    }

    public boolean isProductFound() {
        return status == 1 && product != null;
    }
}
