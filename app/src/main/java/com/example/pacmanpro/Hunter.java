package com.example.pacmanpro;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.util.Log;

public class Hunter extends GameObject {
    public static final int PIXEL = Control.PIXEL;
    public static final int SPEED = Control.SPEED;

    Bitmap[] image;

    public int score = 0;
    public int countDot;
    public int count = 0;
    public int animateIndex = 0, directionImage = 0;
    private Map lv;
    public int level;
    public int live;
    private int idstream = 0;

    protected enum ModeMove {UP, DOWN, LEFT, RIGHT, NON}

    public ModeMove mode;
    public ModeMove moving;

    public boolean frozen = false;

    // phía trên class
    private static final int FRAMES_PER_DIRECTION = 3; // <-- sửa từ 4 -> 3
    private static final int ANIMATION_SPEED = 5;      // càng lớn càng chậm
    private int frameCounter = 0;

    Hunter(Bitmap[] bitmaps) {
        this.image = bitmaps;

        mode = ModeMove.NON;
        moving = ModeMove.NON;

        lv = new Map();
        this.countDot = getcountdot();
        this.level = 1;
        this.live = 3;

        this.deltaPosition = Control.PIXEL / 2 - Control.SIZE_PACMAN / 2;
        this.x = Control.MAP_X + Control.DEFAULT_COLUMN * Control.PIXEL;
        this.y = Control.MAP_Y + Control.DEFAULT_ROW * Control.PIXEL;

    }
    public void move() {
        if (frozen) return;
        int xInMap = x - Control.MAP_X;
        int yInMap = y - Control.MAP_Y;
        // throttle animation để mượt hơn
        frameCounter++;
        if (frameCounter >= ANIMATION_SPEED) {
            frameCounter = 0;
            animateIndex = (animateIndex + 1) % FRAMES_PER_DIRECTION;
        }
        if (lv.checkBorder(xInMap / PIXEL, yInMap / PIXEL)) {
            checkBorder();
        } else {
            checkWay(xInMap, yInMap);
        }
        // MAP ROWS của bạn (theo ảnh): row0 = DOWN, row1 = LEFT, row2 = RIGHT, row3 = UP
        // directionImage phải là SỐ HÀNG (row index)
        switch (moving) {
            case DOWN:
                y += SPEED;
                directionImage = 2; // row 0
                break;
            case LEFT:
                x -= SPEED;
                directionImage = 3; // row 1
                break;
            case RIGHT:
                x += SPEED;
                directionImage = 1; // row 2
                break;
            case UP:
                y -= SPEED;
                directionImage = 0; // row 3
                break;
            case NON:
                if (animateIndex != 0) animateIndex--; // dừng: miệng khép
                break;
        }
        if (frameCounter % 5 == 0) { // tránh spam log
            Log.d("HUNTER", "frame=" + frameCounter +
                    " x=" + x + " y=" + y +
                    " relX%PIXEL=" + (xInMap % Control.PIXEL) +
                    " relY%PIXEL=" + (yInMap % Control.PIXEL) +
                    " col=" + (xInMap / Control.PIXEL) +
                    " row=" + (yInMap / Control.PIXEL) +
                    " dir=" + moving + " desired=" + mode);
        }
    }
    public void checkWay(int xInMap, int yInMap) {

        boolean check = (xInMap % PIXEL == 0) && (yInMap % PIXEL == 0);

        int column = xInMap / PIXEL + 1;
        int row = yInMap / PIXEL;
        if (xInMap % PIXEL == 0)
            column--;

        if (mode != moving) switch (mode) {
            case LEFT:
                if (lv.canRun(column - 1, row, 1) && check) moving = mode;
                break;
            case RIGHT:
                if (lv.canRun(column + 1, row, 1) && check) moving = mode;
                break;
            case UP:
                if (lv.canRun(column, row - 1, 1) && check) moving = mode;
                break;
            case DOWN:
                if (lv.canRun(column, row + 1, 1) && check) moving = mode;
                break;
            case NON:
                break;
        }

        switch (moving) {
            case LEFT:
                if (lv.checkMap(row, column - 1, 1) && check) moving = ModeMove.NON;
                break;
            case RIGHT:
                if (lv.checkMap(row, column + 1, 1) && check) moving = ModeMove.NON;
                break;
            case UP:
                if (lv.checkMap(row - 1, column, 1) && check) moving = ModeMove.NON;
                break;
            case DOWN:
                if (lv.checkMap(row + 1, column, 1) && check) moving = ModeMove.NON;
                break;
            case NON:
                break;
        }

        if (moving == ModeMove.LEFT && mode == ModeMove.RIGHT) moving = ModeMove.RIGHT;
        else if (moving == ModeMove.RIGHT && mode == ModeMove.LEFT) moving = ModeMove.LEFT;
        else if (moving == ModeMove.DOWN && mode == ModeMove.UP) moving = ModeMove.UP;
        else if (moving == ModeMove.UP && mode == ModeMove.DOWN) moving = ModeMove.DOWN;
    }
    public void draw(Canvas canvas) {
        int index = directionImage * FRAMES_PER_DIRECTION + animateIndex;

        // Safety: tránh OOB / null gây mất hình hoặc crash
        if (index < 0 || index >= image.length) {
            index = 0;
        }
        Bitmap frame = image[index];
        if (frame == null) {
            return;
        }
        canvas.drawBitmap(frame, x + deltaPosition, y + deltaPosition, null);
    }
    public int getcountdot() {
        int count = 0;
        for (int i = 0; i < 31; i++)
            for (int j = 0; j < 28; j++) if (lv.checkMap(i, j, 0) || lv.checkMap(i, j, 3)) count++;
        return count;
    }
    public void setScore(Map lv, Sound sound) {
        int xInMap = x - Control.MAP_X;
        int yInMap = y - Control.MAP_Y;

        boolean check = (xInMap % PIXEL == 0) && (yInMap % PIXEL == 0);
        int column = xInMap / PIXEL;
        int row = yInMap / PIXEL;
        if (check)
            if (lv.checkMap(row, column, 0)) {
                if (idstream != 0)
                    sound.stop(idstream);
                idstream = sound.play(sound.eat);
                score += 10;
                this.countDot--;
                lv.setMap(row, column, 2); // đánh dấu ô đã ăn
                Control.registerEatenDot(row, column); // báo cho Control
            } else if (lv.checkMap(row, column, 3)) {
                sound.play(sound.eat);
                score += 10;
                this.countDot--;
                lv.setMap(row, column, 4);
                Control.registerEatenDot(row, column);
            }

    }

    public void setposition(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public void setModeMove(ModeMove m) {
        this.mode = m;
    }

}
