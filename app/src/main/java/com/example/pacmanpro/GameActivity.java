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

    @Override
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);

        DisplayMetrics displayMetrics = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
        WIDTH = displayMetrics.widthPixels;
        HEIGHT = displayMetrics.heightPixels;
        this.getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);

        control = new Control(this);
        setContentView(control);
    }
}


