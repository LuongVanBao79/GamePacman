package com.example.pacmanpro;

import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Matrix;

public class Picture {
    public int SIZE_PACMAN = Control.SIZE_PACMAN;
    public int SIZE_GHOST = Control.SIZE_GHOST;

    public Bitmap[] ghost, pacman, scare, food, endscare;
    public Bitmap background, title, eye, win, gameover;
    public Bitmap replayButton, menuButton, ratingButton, submitButton;

    public Picture(Resources resources) {
        // --------- Ghost sprites ----------
        loadGhostSprites(resources);
        loadScareGhostSprites(resources);
        loadEndScareGhostSprites(resources);

        // --------- Pacman sprites ----------
        loadPacmanSprites(resources);

        // --------- Map & UI ----------
        background = BitmapFactory.decodeResource(resources, R.drawable.map4);
        background = Bitmap.createScaledBitmap(background, Control.MAP_W, Control.MAP_H, true);

        food = new Bitmap[4];
        food[0] = BitmapFactory.decodeResource(resources, R.drawable.food1);
        food[0] = Bitmap.createScaledBitmap(food[0], Control.PIXEL, Control.PIXEL, true);
        food[1] = BitmapFactory.decodeResource(resources, R.drawable.food2);
        food[1] = Bitmap.createScaledBitmap(food[1], Control.PIXEL, Control.PIXEL, true);
        food[2] = BitmapFactory.decodeResource(resources, R.drawable.food3);
        food[2] = Bitmap.createScaledBitmap(food[2], Control.PIXEL, Control.PIXEL, true);
        food[3] = BitmapFactory.decodeResource(resources, R.drawable.food4);
        food[3] = Bitmap.createScaledBitmap(food[3], Control.PIXEL, Control.PIXEL, true);

        eye = BitmapFactory.decodeResource(resources, R.drawable.eye);
        eye = Bitmap.createScaledBitmap(eye, Control.PIXEL * 3 / 2, Control.PIXEL * 3 / 2, true);

        win = BitmapFactory.decodeResource(resources, R.drawable.victory);
        win = Bitmap.createScaledBitmap(win, Control.MAP_W, 400, true);
        gameover = BitmapFactory.decodeResource(resources, R.drawable.gameover);
        gameover = Bitmap.createScaledBitmap(gameover, Control.MAP_W, 400, true);

        // --------- Buttons for GameWinScreen and GameOverScreen ----------
        replayButton = BitmapFactory.decodeResource(resources, R.drawable.replay);
        replayButton = Bitmap.createScaledBitmap(replayButton, Control.WIDTH / 4, Control.HEIGHT / 10, true);
        menuButton = BitmapFactory.decodeResource(resources, R.drawable.menu);
        menuButton = Bitmap.createScaledBitmap(menuButton, Control.WIDTH / 4, Control.HEIGHT / 10, true);
        ratingButton = BitmapFactory.decodeResource(resources, R.drawable.rating);
        ratingButton = Bitmap.createScaledBitmap(ratingButton, Control.WIDTH / 4, Control.HEIGHT / 10, true);
        submitButton = BitmapFactory.decodeResource(resources, R.drawable.submit);
        submitButton = Bitmap.createScaledBitmap(submitButton, Control.WIDTH / 4, Control.HEIGHT / 10, true);
    }

    // --------- Load Pacman sprite sheet ----------
    private void loadPacmanSprites(Resources res) {
        Bitmap sheet = BitmapFactory.decodeResource(res, R.drawable.captain);

        int rows = 4; // 4 hướng
        int cols = 3; // 3 frame mỗi hướng
        int frameWidth = sheet.getWidth() / cols;
        int frameHeight = sheet.getHeight() / rows;

        pacman = new Bitmap[rows * cols]; // 12 frame

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                int index = row * cols + col;
                Bitmap frame = Bitmap.createBitmap(sheet,
                        col * frameWidth,
                        row * frameHeight,
                        frameWidth,
                        frameHeight);

                pacman[index] = Bitmap.createScaledBitmap(frame, SIZE_PACMAN, SIZE_PACMAN, true);
            }
        }
    }

    // --------- Load Ghost sprite sheet ----------
    private void loadGhostSprites(Resources res) {
        Bitmap sheet = BitmapFactory.decodeResource(res, R.drawable.trollbrown);

        int rows = 4; // lên, phải, xuống, trái
        int cols = 3; // mỗi hướng có 3 frame
        int frameWidth = sheet.getWidth() / cols;
        int frameHeight = sheet.getHeight() / rows;

        ghost = new Bitmap[rows * cols]; // 12 frame

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                int index = row * cols + col;
                Bitmap frame = Bitmap.createBitmap(sheet,
                        col * frameWidth,
                        row * frameHeight,
                        frameWidth,
                        frameHeight);

                ghost[index] = Bitmap.createScaledBitmap(frame, SIZE_GHOST, SIZE_GHOST, true);
            }
        }
    }

    // --------- Load Scare Ghost sprite sheet ----------
    private void loadScareGhostSprites(Resources res) {
        Bitmap sheet = BitmapFactory.decodeResource(res, R.drawable.trollgreen_3);

        int rows = 4; // lên, phải, xuống, trái
        int cols = 3; // mỗi hướng 3 frame
        int frameWidth = sheet.getWidth() / cols;
        int frameHeight = sheet.getHeight() / rows;

        scare = new Bitmap[rows * cols]; // 12 frame

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                int index = row * cols + col;
                Bitmap frame = Bitmap.createBitmap(sheet,
                        col * frameWidth,
                        row * frameHeight,
                        frameWidth,
                        frameHeight);

                scare[index] = Bitmap.createScaledBitmap(frame, SIZE_GHOST, SIZE_GHOST, true);
            }
        }
    }

    // --------- Load End Scare Ghost sprite sheet ----------
    private void loadEndScareGhostSprites(Resources res) {
        Bitmap sheet = BitmapFactory.decodeResource(res, R.drawable.trolldarkgreen);

        int rows = 4;
        int cols = 3;
        int frameWidth = sheet.getWidth() / cols;
        int frameHeight = sheet.getHeight() / rows;

        endscare = new Bitmap[rows * cols];

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                int index = row * cols + col;
                Bitmap frame = Bitmap.createBitmap(sheet,
                        col * frameWidth,
                        row * frameHeight,
                        frameWidth,
                        frameHeight);

                endscare[index] = Bitmap.createScaledBitmap(frame, SIZE_GHOST, SIZE_GHOST, true);
            }
        }
    }

    // --------- Draw background ----------
    public void drawBackground(Canvas canvas) {
        canvas.drawBitmap(background, Control.MAP_X, Control.MAP_Y, null);
    }
}
