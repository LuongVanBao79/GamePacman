package com.example.pacmanpro;

import android.media.MediaPlayer;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import android.content.Intent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;

public class MainActivity extends AppCompatActivity {

    private MediaPlayer mediaPlayer;  // MediaPlayer dùng cho nhạc nền

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);

        ImageView iv1 = findViewById(R.id.iv1);
        Glide.with(this)
                .asGif()
                .load(R.drawable.pacman)
                .transition(DrawableTransitionOptions.withCrossFade())
                .into(iv1);

        Button play = findViewById(R.id.btnPlay);
        Button exit = findViewById(R.id.btnExit);

        play.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(MainActivity.this, ModeSelectionActivity.class);
                startActivity(i);
            }
        });

        exit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Khởi tạo MediaPlayer và phát nhạc khi Activity hiển thị
        if (mediaPlayer == null) {
            mediaPlayer = MediaPlayer.create(this, R.raw.pacman_intro); // thay R.raw.intro bằng file nhạc của bạn
            mediaPlayer.setLooping(true); // lặp nhạc liên tục
        }
        mediaPlayer.start();
    }

    @Override
    protected void onPause() {
        super.onPause();
        // Dừng nhạc khi Activity không còn hiển thị
        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            mediaPlayer.pause();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Giải phóng MediaPlayer khi Activity bị destroy
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }
}
