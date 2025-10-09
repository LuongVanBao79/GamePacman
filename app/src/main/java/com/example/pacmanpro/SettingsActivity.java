package com.example.pacmanpro;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.Switch;
import androidx.appcompat.app.AppCompatActivity;

public class SettingsActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "pacman_prefs";
    private static final String KEY_SOUND_EFFECTS = "sound_effects_enabled";
    static final String KEY_BACKGROUND_MUSIC = "background_music_enabled";

    private Switch switchSoundEffects;
    private Switch switchBackgroundMusic;
    private Button btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Thiết lập toàn màn hình
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);

        setContentView(R.layout.activity_settings);



        // Khởi tạo các view
        switchSoundEffects = findViewById(R.id.switchSoundEffects);
        switchBackgroundMusic = findViewById(R.id.switchBackgroundMusic);
        btnBack = findViewById(R.id.btnBack);

        // Tải trạng thái từ SharedPreferences
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        boolean soundEffectsEnabled = prefs.getBoolean(KEY_SOUND_EFFECTS, true);
        boolean backgroundMusicEnabled = prefs.getBoolean(KEY_BACKGROUND_MUSIC, true);

        switchSoundEffects.setChecked(soundEffectsEnabled);
        switchBackgroundMusic.setChecked(backgroundMusicEnabled);

        // Thiết lập sự kiện cho các Switch
        switchSoundEffects.setOnCheckedChangeListener((buttonView, isChecked) -> {
            SharedPreferences.Editor editor = prefs.edit();
            editor.putBoolean(KEY_SOUND_EFFECTS, isChecked);
            editor.apply();
        });

        switchBackgroundMusic.setOnCheckedChangeListener((buttonView, isChecked) -> {
            SharedPreferences.Editor editor = prefs.edit();
            editor.putBoolean(KEY_BACKGROUND_MUSIC, isChecked);
            editor.apply();
        });

        // Sự kiện nút quay lại
        btnBack.setOnClickListener(v -> finish());
    }
}