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

        btnClassicMode.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Chuyển sang GameActivity cho chế độ Classic
                Intent intent = new Intent(ModeSelectionActivity.this, GameActivity.class);
                // Bạn có thể truyền thêm dữ liệu về chế độ chơi nếu cần
                // intent.putExtra("GAME_MODE", "CLASSIC");
                startActivity(intent);
                finish(); // Đóng ModeSelectionActivity sau khi chọn
            }
        });

        btnMode2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(ModeSelectionActivity.this, GameActivity.class);
                intent.putExtra("GAME_MODE", "TIME_MODE"); // Hoặc một hằng số
                // Bạn có thể truyền thêm thời gian giới hạn nếu người chơi được chọn
                // intent.putExtra("TIME_LIMIT_SECONDS", 180); // Ví dụ: 3 phút
                startActivity(intent);
                finish();
            }
        });

        btnMode3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Xử lý cho Chế độ 3 khi bạn đã sẵn sàng
            }
        });
    }
}

