package com.example.pacmanpro;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.view.WindowManager;

public class GameActivity extends Activity {

    public static int WIDTH = 720;
    public static int HEIGHT = 1280;
    public Control control;
    public static String GAME_MODE = "CLASSIC"; // mặc định

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Lấy thông tin chế độ chơi từ Intent
        Control.GameMode selectedMode = Control.GameMode.CLASSIC; // mặc định
        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("GAME_MODE")) {
            String modeStr = intent.getStringExtra("GAME_MODE");
            try {
                selectedMode = Control.GameMode.valueOf(modeStr);
            } catch (IllegalArgumentException e) {
                selectedMode = Control.GameMode.CLASSIC; // fallback
            }
        }

        // Lấy kích thước màn hình
        DisplayMetrics displayMetrics = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
        WIDTH = displayMetrics.widthPixels;
        HEIGHT = displayMetrics.heightPixels;

        // Hiển thị toàn màn hình
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);

        // Khởi tạo Control với enum
        control = new Control(this, selectedMode);
        setContentView(control);
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (control != null) {
            control.pauseGame(); // dừng thread + tắt nhạc
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        control.updateSoundSettings(); // Cập nhật trạng thái âm thanh khi quay lại
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (control != null) {
            control.stopGame(); // giải phóng hoàn toàn resources
        }
    }
}
