package com.example.pacmanpro;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.res.ResourcesCompat;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class HighScoreActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "pacman_prefs";
    private static final String HIGH_SCORE_CLASSIC = "high_scores_classic";
    private static final String HIGH_SCORE_TIME = "high_scores_time";
    private static final String HIGH_SCORE_DELAY = "high_scores_delay";

    private LinearLayout classicLayout, timeLayout, delayLayout;
    private Button btnClassic, btnTime, btnDelay, btnBack;
    private Typeface pressStart2P;

    public enum DisplayMode {
        CLASSIC, TIME, DELAY
    }

    private DisplayMode currentMode = DisplayMode.CLASSIC;

    private static class HighScoreEntry {
        String name;
        int score;

        HighScoreEntry(String name, int score) {
            this.name = name;
            this.score = score;
        }
    }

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
        setContentView(R.layout.activity_highscore);

        pressStart2P = ResourcesCompat.getFont(this, R.font.press_start_2p);
        khoiTaoGiaoDien();
        thietLapNutBam();

        String openMode = getIntent().getStringExtra("game_mode");
        if (openMode != null) {
            switch (openMode) {
                case "TIME":
                    hienThiCheDo(DisplayMode.TIME);
                    break;
                case "DELAY":
                    hienThiCheDo(DisplayMode.DELAY);
                    break;
                default:
                    hienThiCheDo(DisplayMode.CLASSIC);
                    break;
            }
        } else {
            hienThiCheDo(DisplayMode.CLASSIC);
        }
    }

    private void khoiTaoGiaoDien() {
        classicLayout = findViewById(R.id.classicScoresLayout);
        timeLayout = findViewById(R.id.timeScoresLayout);
        delayLayout = findViewById(R.id.delayScoresLayout);

        btnClassic = findViewById(R.id.btnClassicMode);
        btnTime = findViewById(R.id.btnTimeMode);
        btnDelay = findViewById(R.id.btnDelayMode);
        btnBack = findViewById(R.id.btnBack);

        btnClassic.setTypeface(pressStart2P);
        btnTime.setTypeface(pressStart2P);
        btnDelay.setTypeface(pressStart2P);
        btnBack.setTypeface(pressStart2P);
    }

    private void thietLapNutBam() {
        btnClassic.setOnClickListener(v -> hienThiCheDo(DisplayMode.CLASSIC));
        btnTime.setOnClickListener(v -> hienThiCheDo(DisplayMode.TIME));
        btnDelay.setOnClickListener(v -> hienThiCheDo(DisplayMode.DELAY));
        btnBack.setOnClickListener(v -> finish());
    }

    private void hienThiCheDo(DisplayMode mode) {
        currentMode = mode;

        classicLayout.setVisibility(View.GONE);
        timeLayout.setVisibility(View.GONE);
        delayLayout.setVisibility(View.GONE);

        btnClassic.setBackgroundColor(Color.GRAY);
        btnTime.setBackgroundColor(Color.GRAY);
        btnDelay.setBackgroundColor(Color.GRAY);

        switch (mode) {
            case CLASSIC:
                classicLayout.setVisibility(View.VISIBLE);
                btnClassic.setBackgroundColor(Color.rgb(255, 215, 0));
                taiVaHienThiDiem(HIGH_SCORE_CLASSIC, classicLayout);
                break;
            case TIME:
                timeLayout.setVisibility(View.VISIBLE);
                btnTime.setBackgroundColor(Color.rgb(255, 215, 0));
                taiVaHienThiDiem(HIGH_SCORE_TIME, timeLayout);
                break;
            case DELAY:
                delayLayout.setVisibility(View.VISIBLE);
                btnDelay.setBackgroundColor(Color.rgb(255, 215, 0));
                taiVaHienThiDiem(HIGH_SCORE_DELAY, delayLayout);
                break;
        }
    }

    private void taiVaHienThiDiem(String key, LinearLayout layout) {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String json = prefs.getString(key, "[]");

        List<HighScoreEntry> scores = new ArrayList<>();
        try {
            JSONArray array = new JSONArray(json);
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                scores.add(new HighScoreEntry(
                        obj.getString("name"),
                        obj.getInt("score")
                ));
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }

        Collections.sort(scores, (o1, o2) -> Integer.compare(o2.score, o1.score));
        if (scores.size() > 5) {
            scores = scores.subList(0, 5);
        }

        int childCount = layout.getChildCount();
        if (childCount > 1) {
            layout.removeViews(1, childCount - 1);
        }

        if (scores.isEmpty()) {
            TextView emptyText = new TextView(this);
            emptyText.setText("Chưa có điểm số nào!");
            emptyText.setTypeface(pressStart2P);
            emptyText.setTextSize(20);
            emptyText.setTextColor(Color.GRAY);
            emptyText.setPadding(0, 40, 0, 0);
            layout.addView(emptyText);
        } else {
            for (int i = 0; i < scores.size(); i++) {
                HighScoreEntry entry = scores.get(i);

                LinearLayout rowLayout = new LinearLayout(this);
                rowLayout.setOrientation(LinearLayout.HORIZONTAL);
                rowLayout.setPadding(20, 20, 20, 20);

                TextView rankText = new TextView(this);
                rankText.setText((i + 1) + ". ");
                rankText.setTypeface(pressStart2P);
                rankText.setTextSize(20);
                rankText.setLayoutParams(new LinearLayout.LayoutParams(0,
                        LinearLayout.LayoutParams.WRAP_CONTENT, 2));

                TextView nameText = new TextView(this);
                nameText.setText(entry.name);
                nameText.setTypeface(pressStart2P);
                nameText.setTextSize(20);
                nameText.setLayoutParams(new LinearLayout.LayoutParams(0,
                        LinearLayout.LayoutParams.WRAP_CONTENT, 4));

                TextView scoreText = new TextView(this);
                scoreText.setText(String.valueOf(entry.score));
                scoreText.setTypeface(pressStart2P);
                scoreText.setTextSize(20);
                scoreText.setLayoutParams(new LinearLayout.LayoutParams(0,
                        LinearLayout.LayoutParams.WRAP_CONTENT, 4));

                int color;
                switch (i) {
                    case 0: color = Color.rgb(255, 215, 0); break;
                    case 1: color = Color.rgb(192, 192, 192); break;
                    case 2: color = Color.rgb(205, 127, 50); break;
                    default: color = Color.WHITE; break;
                }

                rankText.setTextColor(color);
                nameText.setTextColor(color);
                scoreText.setTextColor(color);

                rowLayout.addView(rankText);
                rowLayout.addView(nameText);
                rowLayout.addView(scoreText);

                layout.addView(rowLayout);
            }
        }
    }
}