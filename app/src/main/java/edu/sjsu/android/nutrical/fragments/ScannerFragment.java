package edu.sjsu.android.nutrical.fragments;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.media.MediaPlayer;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.SearchView;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import androidx.camera.core.Camera;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.ImageProxy;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;

import com.google.common.util.concurrent.ListenableFuture;
import com.google.mlkit.vision.barcode.BarcodeScanner;
import com.google.mlkit.vision.barcode.BarcodeScannerOptions;
import com.google.mlkit.vision.barcode.BarcodeScanning;
import com.google.mlkit.vision.barcode.common.Barcode;
import com.google.mlkit.vision.common.InputImage;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import edu.sjsu.android.nutrical.ProductResultActivity;
import edu.sjsu.android.nutrical.R;
import edu.sjsu.android.nutrical.adapters.ProductAdapter;
import edu.sjsu.android.nutrical.api.RetrofitClient;
import edu.sjsu.android.nutrical.models.Achievement;
import edu.sjsu.android.nutrical.models.Product;
import edu.sjsu.android.nutrical.utils.GamificationManager;
import edu.sjsu.android.nutrical.models.api.ProductData;
import edu.sjsu.android.nutrical.models.api.SearchResponse;
import edu.sjsu.android.nutrical.repository.ProductRepository;
import edu.sjsu.android.nutrical.viewmodels.ProductViewModel;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ScannerFragment extends Fragment {
    private static final int CAMERA_PERMISSION_REQUEST_CODE = 100;
    private static final int SEARCH_DELAY_MS = 500; // Debounce delay for search

    private PreviewView previewView;
    private ProcessCameraProvider cameraProvider;
    private BarcodeScanner barcodeScanner;
    private ExecutorService cameraExecutor;

    private MaterialCardView loadingLayout;
    private TextView loadingText;
    private SearchView searchView;
    private RecyclerView searchResultsRecyclerView;
    private ProductAdapter searchResultsAdapter;

    private ProductViewModel productViewModel;
    private boolean isProcessing = false;
    private Handler searchHandler = new Handler(Looper.getMainLooper());
    private Runnable searchRunnable;

    // Scan cooldown to prevent multiple scans of the same barcode
    private String lastScannedBarcode = null;
    private long lastScanTime = 0;
    private static final long SCAN_COOLDOWN_MS = 3000; // 3 seconds cooldown

    // Flashlight control
    private com.google.android.material.floatingactionbutton.FloatingActionButton flashlightButton;
    private boolean isFlashlightOn = false;
    private Camera camera;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_scanner, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        loadingLayout = view.findViewById(R.id.loadingLayout);
        loadingText = view.findViewById(R.id.loadingText);
        searchView = view.findViewById(R.id.searchView);
        searchResultsRecyclerView = view.findViewById(R.id.searchResultsRecyclerView);
        previewView = view.findViewById(R.id.previewView);
        flashlightButton = view.findViewById(R.id.flashlightButton);

        productViewModel = new ViewModelProvider(this).get(ProductViewModel.class);
        cameraExecutor = Executors.newSingleThreadExecutor();

        // Setup flashlight button
        setupFlashlightButton();

        // Initialize ML Kit barcode scanner
        BarcodeScannerOptions options = new BarcodeScannerOptions.Builder()
                .setBarcodeFormats(
                        Barcode.FORMAT_EAN_13,
                        Barcode.FORMAT_EAN_8,
                        Barcode.FORMAT_UPC_A,
                        Barcode.FORMAT_UPC_E,
                        Barcode.FORMAT_CODE_128,
                        Barcode.FORMAT_QR_CODE
                )
                .build();
        barcodeScanner = BarcodeScanning.getClient(options);

        // Start futuristic scanning animations
        startScanningAnimations(view);

        // Handle system insets for modern phones (notch, punch hole, status bar)
        setupSystemInsets(view);

        // Request insets to be applied
        ViewCompat.requestApplyInsets(view);

        setupSearchView();
        setupSearchResultsRecyclerView();

        if (checkCameraPermission()) {
            startCamera();
        } else {
            requestCameraPermission();
        }
    }

    private void startScanningAnimations(View rootView) {
        View scanningRingOuter = rootView.findViewById(R.id.scanningRingOuter);
        View scanningRingMiddle = rootView.findViewById(R.id.scanningRingMiddle);
        View scanningRingInner = rootView.findViewById(R.id.scanningRingInner);

        if (scanningRingOuter != null && scanningRingMiddle != null && scanningRingInner != null) {
            Animation pulseOuter = AnimationUtils.loadAnimation(getContext(), R.anim.pulse_outer);
            Animation pulseMiddle = AnimationUtils.loadAnimation(getContext(), R.anim.pulse_middle);
            Animation pulseInner = AnimationUtils.loadAnimation(getContext(), R.anim.pulse_inner);

            scanningRingOuter.startAnimation(pulseOuter);
            scanningRingMiddle.startAnimation(pulseMiddle);
            scanningRingInner.startAnimation(pulseInner);
        }
    }

    private void setupSystemInsets(View rootView) {
        MaterialCardView searchCard = rootView.findViewById(R.id.searchCard);

        // Set up inset listener on the root view of the fragment
        ViewCompat.setOnApplyWindowInsetsListener(rootView, (v, windowInsets) -> {
            Insets insets = windowInsets.getInsets(
                WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout()
            );

            // Apply top margin to search card to avoid status bar and cutout
            if (searchCard != null) {
                ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) searchCard.getLayoutParams();
                params.topMargin = insets.top + dpToPx(16); // Status bar + cutout + extra spacing
                params.leftMargin = insets.left + dpToPx(16);
                params.rightMargin = insets.right + dpToPx(16);
                searchCard.setLayoutParams(params);
            }

            // Handle search results positioning
            if (searchResultsRecyclerView != null) {
                searchCard.post(() -> {
                    int searchCardHeight = searchCard.getHeight();
                    searchResultsRecyclerView.setPadding(
                        insets.left + dpToPx(16),
                        insets.top + searchCardHeight + dpToPx(8),
                        insets.right + dpToPx(16),
                        insets.bottom
                    );
                });
            }

            // Don't consume insets, let other views use them too
            return windowInsets;
        });
    }

    private int dpToPx(int dp) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round(dp * density);
    }

    private void setupSearchView() {
        // Make SearchView fully expanded and ready to accept input
        searchView.setIconifiedByDefault(false);
        searchView.setIconified(false);
        searchView.clearFocus(); // Don't auto-focus on load
        searchView.setFocusable(true);
        searchView.setFocusableInTouchMode(true);
        searchView.setQueryHint("Search products by name...");

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                performSearch(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                // Cancel previous search
                if (searchRunnable != null) {
                    searchHandler.removeCallbacks(searchRunnable);
                }

                if (newText.trim().isEmpty()) {
                    // Hide search results if query is empty
                    searchResultsRecyclerView.setVisibility(View.GONE);
                    return true;
                }

                // Debounce search
                searchRunnable = () -> performSearch(newText);
                searchHandler.postDelayed(searchRunnable, SEARCH_DELAY_MS);
                return true;
            }
        });
    }

    private void setupSearchResultsRecyclerView() {
        searchResultsAdapter = new ProductAdapter(new ArrayList<>(), product -> {
            // Navigate to product details
            Intent intent = new Intent(getActivity(), ProductResultActivity.class);
            intent.putExtra("barcode", product.getBarcode());
            startActivity(intent);
        });

        searchResultsAdapter.setOnFavoriteClickListener(product -> {
            productViewModel.toggleFavorite(product);
        });

        searchResultsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        searchResultsRecyclerView.setAdapter(searchResultsAdapter);
    }

    private void performSearch(String query) {
        if (query.trim().isEmpty()) {
            return;
        }

        showLoading(true);

        RetrofitClient.getApiService().searchProducts(query, 1, 20, 1)
                .enqueue(new Callback<SearchResponse>() {
                    @Override
                    public void onResponse(Call<SearchResponse> call, Response<SearchResponse> response) {
                        if (getActivity() != null) {
                            getActivity().runOnUiThread(() -> {
                                showLoading(false);

                                if (response.isSuccessful() && response.body() != null &&
                                        response.body().hasResults()) {
                                    List<ProductData> productDataList = response.body().getProducts();
                                    List<Product> products = new ArrayList<>();

                                    // Convert ProductData to Product
                                    for (ProductData productData : productDataList) {
                                        Product product = convertApiProductToProduct(productData);
                                        products.add(product);
                                    }

                                    searchResultsAdapter.setProducts(products);
                                    searchResultsRecyclerView.setVisibility(View.VISIBLE);
                                } else {
                                    if (isAdded() && getContext() != null) {
                                        Toast.makeText(getContext(), "No products found", Toast.LENGTH_SHORT).show();
                                    }
                                    searchResultsRecyclerView.setVisibility(View.GONE);
                                }
                            });
                        }
                    }

                    @Override
                    public void onFailure(Call<SearchResponse> call, Throwable t) {
                        if (getActivity() != null) {
                            getActivity().runOnUiThread(() -> {
                                showLoading(false);
                                if (isAdded() && getContext() != null) {
                                    Toast.makeText(getContext(), "Search failed: " + t.getMessage(),
                                            Toast.LENGTH_SHORT).show();
                                }
                            });
                        }
                    }
                });
    }

    private Product convertApiProductToProduct(ProductData productData) {
        Product product = new Product(productData.getCode() != null ? productData.getCode() : "");
        product.setProductName(productData.getProductName());
        product.setBrand(productData.getBrands());
        product.setImageUrl(productData.getImageUrl());
        product.setNutriScore(productData.getNutritionGrade());
        product.setServingSize(productData.getServingSize());
        product.setIngredients(productData.getIngredientsText());
        product.setAllergens(productData.getAllergens());

        if (productData.getNutriments() != null) {
            // Prefer per-serving values, fallback to 100g values
            if (productData.getNutriments().getEnergyKcalServing() > 0) {
                product.setCalories(productData.getNutriments().getEnergyKcalServing());
                product.setProtein(productData.getNutriments().getProteinsServing());
                product.setCarbohydrates(productData.getNutriments().getCarbohydratesServing());
                product.setFat(productData.getNutriments().getFatServing());
                product.setFiber(productData.getNutriments().getFiberServing());
                product.setSugar(productData.getNutriments().getSugarsServing());
                product.setSodium(productData.getNutriments().getSodiumServing());
            } else {
                product.setCalories(productData.getNutriments().getEnergyKcal100g());
                product.setProtein(productData.getNutriments().getProteins100g());
                product.setCarbohydrates(productData.getNutriments().getCarbohydrates100g());
                product.setFat(productData.getNutriments().getFat100g());
                product.setFiber(productData.getNutriments().getFiber100g());
                product.setSugar(productData.getNutriments().getSugars100g());
                product.setSodium(productData.getNutriments().getSodium100g());
            }
        }

        return product;
    }

    private void startCamera() {
        ListenableFuture<ProcessCameraProvider> cameraProviderFuture =
                ProcessCameraProvider.getInstance(requireContext());

        cameraProviderFuture.addListener(() -> {
            try {
                cameraProvider = cameraProviderFuture.get();
                bindCameraUseCases();
            } catch (Exception e) {
                if (isAdded() && getContext() != null) {
                    Toast.makeText(getContext(), "Error starting camera: " + e.getMessage(),
                            Toast.LENGTH_SHORT).show();
                }
            }
        }, ContextCompat.getMainExecutor(requireContext()));
    }

    private void bindCameraUseCases() {
        // Unbind all use cases before rebinding
        cameraProvider.unbindAll();

        // Set up camera preview
        Preview preview = new Preview.Builder().build();
        preview.setSurfaceProvider(previewView.getSurfaceProvider());

        // Set up barcode image analysis
        ImageAnalysis imageAnalysis = new ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build();

        imageAnalysis.setAnalyzer(cameraExecutor, new ImageAnalysis.Analyzer() {
            @Override
            public void analyze(@NonNull ImageProxy imageProxy) {
                @SuppressLint("UnsafeOptInUsageError")
                android.media.Image mediaImage = imageProxy.getImage();
                if (mediaImage != null && !isProcessing) {
                    InputImage image = InputImage.fromMediaImage(
                            mediaImage,
                            imageProxy.getImageInfo().getRotationDegrees()
                    );

                    barcodeScanner.process(image)
                            .addOnSuccessListener(barcodes -> {
                                for (Barcode barcode : barcodes) {
                                    String barcodeValue = barcode.getRawValue();
                                    if (barcodeValue != null && !isProcessing) {
                                        // Check if this is the same barcode scanned recently
                                        long currentTime = System.currentTimeMillis();
                                        boolean isSameBarcode = barcodeValue.equals(lastScannedBarcode);
                                        boolean isWithinCooldown = (currentTime - lastScanTime) < SCAN_COOLDOWN_MS;

                                        if (!isSameBarcode || !isWithinCooldown) {
                                            isProcessing = true;
                                            lastScannedBarcode = barcodeValue;
                                            lastScanTime = currentTime;

                                            if (getActivity() != null) {
                                                getActivity().runOnUiThread(() -> {
                                                    // Provide haptic and audio feedback
                                                    provideSuccessFeedback();
                                                    showLoading(true);
                                                    handleBarcodeResult(barcodeValue);
                                                });
                                            }
                                        }
                                        break;
                                    }
                                }
                            })
                            .addOnCompleteListener(task -> imageProxy.close());
                } else {
                    imageProxy.close();
                }
            }
        });

        // Select back camera
        CameraSelector cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA;

        // Bind use cases to camera and save camera instance for flashlight control
        camera = cameraProvider.bindToLifecycle(
                getViewLifecycleOwner(),
                cameraSelector,
                preview,
                imageAnalysis
        );
    }

    @Override
    public void onResume() {
        super.onResume();
        // Reset processing flag when returning to scanner
        isProcessing = false;
        showLoading(false);

        // Restart camera if it was paused
        if (cameraProvider != null && checkCameraPermission()) {
            bindCameraUseCases();
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        // Pause scanning when navigating away
        if (cameraProvider != null) {
            cameraProvider.unbindAll();
        }
        // Turn off flashlight when leaving fragment
        if (isFlashlightOn) {
            toggleFlashlight();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (cameraExecutor != null) {
            cameraExecutor.shutdown();
        }
        if (barcodeScanner != null) {
            barcodeScanner.close();
        }
    }


    private void handleBarcodeResult(String barcode) {
        // Use fast fetch: cache → database → API
        productViewModel.getProductFast(barcode, new ProductRepository.ProductFetchCallback() {
            @Override
            public void onSuccess(Product product) {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        showLoading(false);
                        isProcessing = false;

                        // Track scan for gamification
                        if (getContext() != null) {
                            GamificationManager gamificationManager = new GamificationManager(getContext());
                            List<Achievement> unlockedAchievements = gamificationManager.trackScan();

                            // Show achievement unlock notification
                            if (!unlockedAchievements.isEmpty()) {
                                for (Achievement achievement : unlockedAchievements) {
                                    Toast.makeText(getContext(),
                                            "🏆 Achievement Unlocked: " + achievement.getTitle(),
                                            Toast.LENGTH_LONG).show();
                                }
                            }
                        }

                        // Navigate to ProductResultActivity
                        Intent intent = new Intent(getActivity(), ProductResultActivity.class);
                        intent.putExtra("barcode", barcode);
                        startActivity(intent);
                    });
                }
            }

            @Override
            public void onError(String error) {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        showLoading(false);
                        isProcessing = false;
                        if (isAdded() && getContext() != null) {
                            showProductNotFoundDialog(error);
                        }
                    });
                }
            }
        });
    }

    private void showLoading(boolean show) {
        if (loadingLayout != null) {
            loadingLayout.setVisibility(show ? View.VISIBLE : View.GONE);
        }
    }

    private void showProductNotFoundDialog(String errorMessage) {
        if (!isAdded() || getContext() == null) {
            return;
        }

        String title = "Product Not Found";
        String message = "This product is not available in our database.";

        // Customize message based on error type
        if (errorMessage.toLowerCase().contains("network")) {
            title = "Network Error";
            message = "Unable to connect to the server. Please check your internet connection and try again.";
        } else if (errorMessage.toLowerCase().contains("not found")) {
            title = "Product Not Found";
            message = "This product is not available in our database. Try searching manually or scan a different product.";
        }

        new MaterialAlertDialogBuilder(getContext())
                .setTitle(title)
                .setMessage(message)
                .setIcon(R.drawable.ic_launcher_foreground)
                .setPositiveButton("OK", (dialog, which) -> {
                    dialog.dismiss();
                })
                .setNeutralButton("Try Again", (dialog, which) -> {
                    // Reset scanning state to allow retry
                    isProcessing = false;
                    lastScannedBarcode = null;
                    dialog.dismiss();
                })
                .setCancelable(true)
                .show();
    }

    private boolean checkCameraPermission() {
        return ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED;
    }

    private void requestCameraPermission() {
        requestPermissions(new String[]{Manifest.permission.CAMERA},
                CAMERA_PERMISSION_REQUEST_CODE);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == CAMERA_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startCamera();
            } else {
                if (isAdded() && getContext() != null) {
                    Toast.makeText(getContext(), R.string.camera_permission_required,
                            Toast.LENGTH_LONG).show();
                }
            }
        }
    }

    /**
     * Provides haptic and audio feedback when barcode is successfully detected
     */
    private void provideSuccessFeedback() {
        // Haptic feedback
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                VibratorManager vibratorManager = (VibratorManager) requireContext()
                        .getSystemService(Context.VIBRATOR_MANAGER_SERVICE);
                Vibrator vibrator = vibratorManager.getDefaultVibrator();
                vibrator.vibrate(VibrationEffect.createOneShot(100, VibrationEffect.DEFAULT_AMPLITUDE));
            } else {
                Vibrator vibrator = (Vibrator) requireContext()
                        .getSystemService(Context.VIBRATOR_SERVICE);
                if (vibrator != null) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        vibrator.vibrate(VibrationEffect.createOneShot(100, VibrationEffect.DEFAULT_AMPLITUDE));
                    } else {
                        vibrator.vibrate(100);
                    }
                }
            }
        } catch (Exception e) {
            // Vibration not available on this device
        }

        // Success sound (simple beep)
        try {
            MediaPlayer mediaPlayer = MediaPlayer.create(requireContext(),
                    android.provider.Settings.System.DEFAULT_NOTIFICATION_URI);
            if (mediaPlayer != null) {
                mediaPlayer.setVolume(0.3f, 0.3f); // Quiet beep
                mediaPlayer.start();
                mediaPlayer.setOnCompletionListener(MediaPlayer::release);
            }
        } catch (Exception e) {
            // Sound playback failed
        }

        // Visual flash animation on the reticle
        View reticle = getView() != null ? getView().findViewById(R.id.scanner_container) : null;
        if (reticle != null) {
            Animation flash = AnimationUtils.loadAnimation(requireContext(), android.R.anim.fade_in);
            flash.setDuration(200);
            reticle.startAnimation(flash);
        }
    }

    /**
     * Setup flashlight toggle button
     */
    private void setupFlashlightButton() {
        if (flashlightButton != null) {
            flashlightButton.setOnClickListener(v -> toggleFlashlight());
        }
    }

    /**
     * Toggle camera flashlight on/off
     */
    private void toggleFlashlight() {
        if (camera == null) {
            return;
        }

        try {
            isFlashlightOn = !isFlashlightOn;
            camera.getCameraControl().enableTorch(isFlashlightOn);

            // Update button icon based on flashlight state
            if (flashlightButton != null) {
                if (isFlashlightOn) {
                    flashlightButton.setImageResource(R.drawable.torch_on);
                } else {
                    flashlightButton.setImageResource(R.drawable.torch_off);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            if (isAdded() && getContext() != null) {
                Toast.makeText(getContext(), "Failed to toggle flashlight",
                        Toast.LENGTH_SHORT).show();
            }
        }
    }
}
