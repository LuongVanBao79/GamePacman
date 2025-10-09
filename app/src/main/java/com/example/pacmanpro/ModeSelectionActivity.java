package com.example.pacmanpro;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class ModeSelectionActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Toàn màn hình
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

        // CHẾ ĐỘ 1: CỔ ĐIỂN
        btnClassicMode.setOnClickListener(v -> showModeDialog(
                "Classic Mode",
                "Phong cách Pacman huyền thoại! 🟡\n\n" +
                        "- Ăn sạch toàn bộ các dot để thắng\n" +
                        "- Có 3 mạng, thua khi hết mạng\n" +
                        "- Không giới hạn thời gian\n" +
                        "- Đậu lớn giúp ma sợ trong 15 giây, có thể ăn ma để ghi nhiều điểm!",
                Control.GameMode.CLASSIC
        ));

        // CHẾ ĐỘ 2: TÍNH GIỜ
        btnMode2.setOnClickListener(v -> showModeDialog(
                "Time Mode",
                "Cuộc đua tốc độ 90 giây! ⏱️\n\n" +
                        "- Ăn dot và vật phẩm để đạt điểm cao nhất\n" +
                        "- Dot sẽ hồi sinh sau 4 giây, ăn lại được\n" +
                        "- Có 3 mạng, thua khi hết mạng hoặc hết giờ\n" +
                        "- Ưu tiên trái cây (+1000 điểm) và ăn ma thông minh!",
                Control.GameMode.TIME
        ));

        // CHẾ ĐỘ 3: HỒI SINH VÔ HẠN
        btnMode3.setOnClickListener(v -> showModeDialog(
                "Delay Mode",
                "Thử thách sinh tồn 90 giây! ♾️\n\n" +
                        "- Mạng vô hạn, chết sẽ hồi sinh sau 5 giây\n" +
                        "- Mỗi lần chết bị trừ -50 điểm\n" +
                        "- Dot hồi sinh sau 4 giây, có thể khai thác liên tục\n" +
                        "- Cân bằng giữa an toàn và mạo hiểm để đạt điểm cao!",
                Control.GameMode.DELAY
        ));
    }

    /**
     * Hiển thị hộp thoại hướng dẫn trước khi bắt đầu game
     */
    private void showModeDialog(String title, String message, Control.GameMode mode) {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_mode_info, null);

        TextView tvTitle = dialogView.findViewById(R.id.tvModeTitle);
        TextView tvMessage = dialogView.findViewById(R.id.tvModeMessage);
        Button btnOk = dialogView.findViewById(R.id.btnOk);
        Button btnCancel = dialogView.findViewById(R.id.btnCancel);

        tvTitle.setText(title);
        tvMessage.setText(message);

        AlertDialog dialog = new AlertDialog.Builder(this, R.style.PixelDialog)
                .setView(dialogView)
                .setCancelable(false)
                .create();

        btnOk.setOnClickListener(v -> {
            Intent intent = new Intent(ModeSelectionActivity.this, GameActivity.class);
            intent.putExtra("GAME_MODE", mode.name());
            startActivity(intent);
            dialog.dismiss();
            finish();
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

}
