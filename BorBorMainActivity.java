package com.example.livephoto;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;

import com.example.livephoto.databinding.ActivityMainBinding;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;

    // 1. Объявляем Launcher для получения результата от QrScannerActivity.
    // Это "приемник", который ждет, когда сканер закроется и вернет данные.
    // Он описывает, ЧТО ДЕЛАТЬ с результатом.
    private final ActivityResultLauncher<Intent> qrScannerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                // Этот callback вызовется, когда QrScannerActivity закроется
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    // Успешно! Получаем путь к файлу из Intent'а
                    String filePath = result.getData().getStringExtra(QrScannerActivity.EXTRA_QR_CODE_PATH);
                    
                    // !!! ЗДЕСЬ ВЫЗЫВАЙ ПЛЕЕР С ПОЛУЧЕННЫМ filePath !!!
                    Toast.makeText(this, "Видеофайл: " + filePath, Toast.LENGTH_LONG).show();
                    
                } else {
                    // Сканирование было отменено или произошла ошибка
                    Toast.makeText(this, "Сканирование QR-кода отменено", Toast.LENGTH_SHORT).show();
                }
            });
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        BottomNavigationView navView = binding.navView;

        AppBarConfiguration appBarConfiguration = new AppBarConfiguration.Builder(
                R.id.navigation_home, R.id.navigation_dashboard, R.id.navigation_notifications
        ).build();

        NavHostFragment navHostFragment =
                (NavHostFragment) getSupportFragmentManager()
                        .findFragmentById(R.id.nav_host_fragment_activity_main);


        if (navHostFragment != null) {
            NavigationUI.setupActionBarWithNavController(this,
                    navHostFragment.getNavController(), appBarConfiguration);
            NavigationUI.setupWithNavController(navView, navHostFragment.getNavController());
        }

        // 2. Устанавливаем обработчик нажатия на кнопку для запуска сканера.
        // Это "триггер", который говорит, КОГДА запускать сканирование.
        //
        binding.fabScanQr.setOnClickListener(view -> {
            // Запускаем сканер по нажатию на кнопку
            startQrCodeScan();
        });



        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_FULLSCREEN |
                        View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN |
                        View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        );
    }

    /**
     * 3. Вспомогательный метод, который создает Intent и запускает сканирование.
     */
    private void startQrCodeScan() {
        Intent intent = new Intent(this, QrScannerActivity.class);
        qrScannerLauncher.launch(intent);
    }
}