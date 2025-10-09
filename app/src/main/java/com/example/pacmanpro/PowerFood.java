package com.example.pacmanpro;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.Shader;

public class PowerFood extends Food {
    public int left, top, right, bottom;

    // x,y là vị trí trên bản đồ
    public PowerFood(Control control, int column, int row) {
        super(control, column, row);
        deltaPosition = Control.PIXEL / 2 - Control.POWER_SIZE / 2;
        this.x = Control.MAP_X + column * Control.PIXEL;
        this.y = Control.MAP_Y + row * Control.PIXEL;
        left = this.x + deltaPosition;
        top = this.y + deltaPosition;
        right = this.x + deltaPosition + Control.POWER_SIZE;
        bottom = this.y + deltaPosition + Control.POWER_SIZE;
    }

    @Override
    public void draw(Canvas canvas) {
        float cx = left + (right - left) / 2f;
        float cy = top + (bottom - top) / 2f;
        float radius = Control.POWER_SIZE / 2f;

        // === 1. VẼ BÓNG ĐỔ (Shadow) ===
        paint.setColor(Color.argb(80, 0, 0, 0));
        canvas.drawCircle(cx + 2, cy + 3, radius, paint);

        // === 2. VẼ VÒNG SÁNG NGOÀI (Outer Glow) - Animation ===
        long time = System.currentTimeMillis();
        float glowPulse = (float) (Math.sin(time / 200.0) * 0.5 + 0.5); // 0.0 -> 1.0

        paint.setColor(Color.argb((int)(100 * glowPulse), 255, 215, 0)); // Vàng gold
        canvas.drawCircle(cx, cy, radius + 4 * glowPulse, paint);

        // === 3. VẼ NỀN CHÍNH - GRADIENT VÀNG ===
        RadialGradient gradient = new RadialGradient(
                cx - radius * 0.3f,
                cy - radius * 0.3f,
                radius * 1.5f,
                new int[] {
                        Color.rgb(255, 255, 180),  // Vàng sáng ở giữa
                        Color.rgb(255, 215, 0),     // Vàng gold
                        Color.rgb(218, 165, 32)     // Vàng đậm viền
                },
                new float[] {0f, 0.6f, 1f},
                Shader.TileMode.CLAMP
        );
        paint.setShader(gradient);
        canvas.drawCircle(cx, cy, radius, paint);
        paint.setShader(null);

        // === 4. VẼ VIỀN NGOÀI (Border) ===
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2f);
        paint.setColor(Color.rgb(184, 134, 11)); // Vàng đậm
        canvas.drawCircle(cx, cy, radius, paint);

        // === 5. VẼ CHẤM SÁNG (Highlight) ===
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.argb(180, 255, 255, 220));
        canvas.drawCircle(
                cx - radius * 0.35f,
                cy - radius * 0.35f,
                radius * 0.3f,
                paint
        );

        // === 6. VẼ NGÔI SAO NHẤP NHÁY (Star Sparkle) ===
        float sparkleAlpha = (float) (Math.sin(time / 150.0) * 0.5 + 0.5);
        paint.setColor(Color.argb((int)(200 * sparkleAlpha), 255, 255, 255));

        // Vẽ ngôi sao 4 cánh
        paint.setStrokeWidth(2f);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);

        float sparkSize = radius * 0.4f;
        canvas.drawLine(cx - sparkSize, cy, cx + sparkSize, cy, paint); // Ngang
        canvas.drawLine(cx, cy - sparkSize, cx, cy + sparkSize, paint); // Dọc

        // Reset paint
        paint.setStyle(Paint.Style.FILL);
        paint.setStrokeCap(Paint.Cap.BUTT);
    }

    @Override
    public void update() {
        Rect rect = new Rect(pacman.x, pacman.y, pacman.x + Control.SIZE_PACMAN, pacman.y + Control.SIZE_PACMAN);
        if (rect.contains(x,y)) {
            control.setModeMove(Sentinel.ModeMove.SCARE);

            control.getSound().stop(control.soundId);
            control.soundId = control.getSound().playSoundBackground(control.getSound().pac6);
            control.getPowerFoods().remove(this);
        }
    }
}
