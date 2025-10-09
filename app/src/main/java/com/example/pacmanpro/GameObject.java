package com.example.pacmanpro;

import android.graphics.Canvas;
import android.util.Log;

public abstract class GameObject {
    public int deltaPosition;
    public int x, y;

    public void update() {

    }

    public void draw(Canvas canvas) {

    }

//    public void checkBorder() {
//        // Nếu đi ra bên trái khỏi map
//        if (this.x < Control.MAP_X) {
//            this.x = Control.MAP_X + 27 * Control.PIXEL;
//            Log.d("Teleport", "Teleport to RIGHT: x=" + this.x);
//        }
//        // Nếu đi ra bên phải khỏi map
//        else if (this.x > Control.MAP_X + 27 * Control.PIXEL) {
//            this.x = Control.MAP_X;
//            Log.d("Teleport", "Teleport to LEFT: x=" + this.x);
//        }
//    }

    public void checkBorder() {
        if (this.x < Control.MAP_X - Control.PIXEL) this.x = Control.MAP_X + 28 * Control.PIXEL;
        else if (this.x > Control.MAP_X + 28 * Control.PIXEL)
            this.x = Control.MAP_X - Control.PIXEL;
    }


    public int getX() {
        return x;
    }

    public void setX(int x) {
        this.x = x;
    }

    public int getY() {
        return y;
    }

    public void setY(int y) {
        this.y = y;
    }
}
