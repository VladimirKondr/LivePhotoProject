package com.example.livephoto;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    // Launcher для получения результата от QrScannerActivity.
    private final ActivityResultLauncher<Intent> qrScannerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                // Этот callback вызовется, когда QrScannerActivity закроется
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    // Успешно! Получаем путь к файлу
                    String filePath = result.getData().getStringExtra(QrScannerActivity.EXTRA_QR_CODE_PATH);
                    
                    // TODO: Здесь ваш коллега будет вызывать плеер с полученным filePath
                    Toast.makeText(this, "Видеофайл: " + filePath, Toast.LENGTH_LONG).show();
                    
                } else {
                    // Сканирование было отменено или произошла ошибка
                    Toast.makeText(this, "Сканирование QR-кода отменено", Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Устанавливаем наш простой layout-файл
        setContentView(R.layout.activity_main);

        // Находим кнопку по ID, который мы задали в XML
        Button scanButton = findViewById(R.id.btn_scan_qr);

        // Устанавливаем обработчик нажатия
        scanButton.setOnClickListener(view -> {
            // Запускаем сканер
            startQrCodeScan();
        });
    }

    /**
     * Метод, который запускает сканирование.
     */
    private void startQrCodeScan() {
        Intent intent = new Intent(this, QrScannerActivity.class);
        qrScannerLauncher.launch(intent);
    }
}