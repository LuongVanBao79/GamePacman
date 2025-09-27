package com.example.pacmanpro;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class ModeSelectionActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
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
