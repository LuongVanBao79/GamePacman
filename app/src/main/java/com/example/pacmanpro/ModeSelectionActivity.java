package com.example.pacmanpro;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class ModeSelectionActivity extends AppCompatActivity {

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
        setContentView(R.layout.activity_mode_selection);

        Button btnClassicMode = findViewById(R.id.btnClassicMode);
        Button btnMode2 = findViewById(R.id.btnMode2);
        Button btnMode3 = findViewById(R.id.btnMode3);

        btnClassicMode.setOnClickListener(v -> {
            Intent intent = new Intent(ModeSelectionActivity.this, GameActivity.class);
            intent.putExtra("GAME_MODE", Control.GameMode.CLASSIC.name());
            startActivity(intent);
            finish();
        });

        btnMode2.setOnClickListener(v -> {
            Intent intent = new Intent(ModeSelectionActivity.this, GameActivity.class);
            intent.putExtra("GAME_MODE", Control.GameMode.TIME.name());
            startActivity(intent);
            finish();
        });

        btnMode3.setOnClickListener(v -> {
            Intent intent = new Intent(ModeSelectionActivity.this, GameActivity.class);
            intent.putExtra("GAME_MODE", Control.GameMode.DELAY.name());
            startActivity(intent);
            finish();
        });

    }
}