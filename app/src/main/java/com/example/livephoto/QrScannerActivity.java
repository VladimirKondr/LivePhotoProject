package com.example.livephoto;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.content.ContextCompat;

import com.google.common.util.concurrent.ListenableFuture;
import com.google.mlkit.vision.barcode.BarcodeScanner;
import com.google.mlkit.vision.barcode.BarcodeScannerOptions;
import com.google.mlkit.vision.barcode.BarcodeScanning;
import com.google.mlkit.vision.barcode.common.Barcode;
import com.google.mlkit.vision.common.InputImage;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class QrScannerActivity extends AppCompatActivity {

    public static final String EXTRA_QR_CODE_PATH = "qr_code_path";
    private static final String TAG = "QrScannerActivity";

    private ExecutorService cameraExecutor;
    private PreviewView previewView;
    private BarcodeScanner barcodeScanner;
    private final QrDataProcessor dataProcessor = new QrDataProcessor();

    // Launcher для запроса разрешений
    private final ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    startCamera();
                } else {
                    Toast.makeText(this, "Разрешение на использование камеры необходимо для сканирования QR-кодов", Toast.LENGTH_LONG).show();
                    finish(); // Закрываем Activity, если пользователь не дал разрешение
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_qr_scanner);

        previewView = findViewById(R.id.previewView);
        cameraExecutor = Executors.newSingleThreadExecutor();

        // Проверяем наличие разрешений
        if (allPermissionsGranted()) {
            startCamera();
        } else {
            requestPermissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    private void startCamera() {
        // Получаем экземпляр ProcessCameraProvider
        ListenableFuture<ProcessCameraProvider> cameraProviderFuture = ProcessCameraProvider.getInstance(this);

        cameraProviderFuture.addListener(() -> {
            try {
                ProcessCameraProvider cameraProvider = cameraProviderFuture.get();

                // Настраиваем Preview
                Preview preview = new Preview.Builder().build();
                preview.setSurfaceProvider(previewView.getSurfaceProvider());

                // Выбираем заднюю камеру
                CameraSelector cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA;

                // Настраиваем анализатор изображений
                ImageAnalysis imageAnalysis = new ImageAnalysis.Builder()
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build();

                setupBarcodeScanner();
                imageAnalysis.setAnalyzer(cameraExecutor, imageProxy -> {
                    // Анализируем каждый кадр на наличие QR-кода
                    if (imageProxy.getImage() != null) {
                        InputImage image = InputImage.fromMediaImage(imageProxy.getImage(), imageProxy.getImageInfo().getRotationDegrees());
                        barcodeScanner.process(image)
                                .addOnSuccessListener(barcodes -> {
                                    if (!barcodes.isEmpty()) {
                                        // QR-код найден!
                                        processBarcode(barcodes.get(0));
                                    }
                                })
                                .addOnFailureListener(e -> Log.e(TAG, "Ошибка сканирования", e))
                                .addOnCompleteListener(task -> imageProxy.close());
                    } else {
                        imageProxy.close();
                    }
                });

                // Отвязываем все предыдущие use-cases и привязываем новые
                cameraProvider.unbindAll();
                cameraProvider.bindToLifecycle(this, cameraSelector, preview, imageAnalysis);

            } catch (ExecutionException | InterruptedException e) {
                Log.e(TAG, "Ошибка при запуске камеры", e);
                Toast.makeText(this, "Не удалось запустить камеру", Toast.LENGTH_SHORT).show();
                finish();
            }
        }, ContextCompat.getMainExecutor(this));
    }

    private void setupBarcodeScanner() {
        BarcodeScannerOptions options = new BarcodeScannerOptions.Builder()
                .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
                .build();
        barcodeScanner = BarcodeScanning.getClient(options);
    }

    private synchronized void processBarcode(Barcode barcode) {
        // synchronized, чтобы избежать многократной обработки одного и того же кода
        if (isFinishing() || isDestroyed()) {
            return; // Не обрабатываем, если Activity уже закрывается
        }

        // Останавливаем анализ, чтобы не сканировать снова
        cameraExecutor.shutdown();
        if (barcodeScanner != null) {
            barcodeScanner.close();
        }
        
        String rawValue = barcode.getRawValue();
        String filePath = dataProcessor.process(rawValue);
        
        if (filePath != null) {
            Log.d(TAG, "QR-код распознан: " + filePath);
            // Возвращаем результат в вызывающую Activity
            Intent resultIntent = new Intent();
            resultIntent.putExtra(EXTRA_QR_CODE_PATH, filePath);
            setResult(RESULT_OK, resultIntent);
        } else {
            Log.w(TAG, "Некорректные данные в QR-коде: " + rawValue);
            setResult(RESULT_CANCELED);
        }
        finish(); // Закрываем сканер
    }

    private boolean allPermissionsGranted() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (cameraExecutor != null && !cameraExecutor.isShutdown()) {
            cameraExecutor.shutdown();
        }
        if (barcodeScanner != null) {
            barcodeScanner.close();
        }
    }
}