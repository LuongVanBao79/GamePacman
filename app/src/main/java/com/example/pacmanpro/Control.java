package com.example.pacmanpro;

import static com.example.pacmanpro.GameActivity.GAME_MODE;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.util.DisplayMetrics;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

@SuppressWarnings("serial")
public class Control extends SurfaceView implements SurfaceHolder.Callback {
    // constant game
    public static final int SCORE_FOOD = 1000;
    public static final int SPEED_PER_PIXEL_SCARE = 16;
    // thời gian để thay đổi các trạng thái: (NORMAL, SCATTER, CHASE)
    public static final int TIME_CHANGE_MODE_MOVE = 50;
    // sợ hãi trong bao lâu (giây)
    public static final int TIME_SCARE = 20;
    // thời điểm chuyển sang sắp hết sợ hãi(giây)
    public static final int TIME_END_SCARE = 5;
    // đuổi trong thời gian bao lâu(giây)
    public static final int TIME_CHASE = 25;
    public static final int DEFAULT_ROW = 23;
    public static final int DEFAULT_COLUMN = 13;
    //-------------------------------------------------------


    // environment variable
    // setup with screen device in constructor
    public static int WIDTH;
    public static int HEIGHT;
    public static int PIXEL = 28;
    public static int SPEED = 4;
    public static int SPEED_SCARE = 1;
    public static int SPEED_BACK = 4;
    public static int MAP_X = 0;
    public static int MAP_Y = 0;
    public static int MAP_W = 0;
    public static int MAP_H = 0;
    public static int DOT_SIZE = 0;
    public static int POWER_SIZE = 0;
    public static int SIZE_GHOST = 0;
    public static int SIZE_PACMAN = 0;

    public static int BTN_X;
    public static int BTN_Y;
    public static int BTN_SIZE;

    //---------------------------------------
    private Paint paint;

    long timePlay = 0, countDownModeMove = 0; // giây
    private Rect up, down, left, right;
    private Pacman pacman;
    private ArrayList<Ghost> ghosts;
    private ArrayList<PowerFood> powerFoods;
    private Food food;
    public Picture picture;
    Sound sound;
    public int soundId = 0;

    private Level level;
    private GameThread thread;
    private boolean endgame = false, danger = false, playsoundend = true;
    private GameActivity gameActivity;

    public enum GameMode {
        CLASSIC, TIME, DELAY
    }

    static GameMode gameMode = GameMode.CLASSIC;
    private long timeLimit = 20; // 3 phút = 180 giây
    private long respawnDelay = 3; // 3 giây khi chết ở chế độ DELAY
    private long respawnCounter = 0;

    // trong Control
    private static List<DotEaten> eatenDots = new ArrayList<>();

    // class nhỏ lưu thông tin dot bị ăn
    private static class DotEaten {
        int row, col;
        long eatenTime;

        DotEaten(int row, int col, long eatenTime) {
            this.row = row;
            this.col = col;
            this.eatenTime = eatenTime;
        }
    }

    //Luu diem cao
    private static final String PREFS_NAME = "pacman_prefs";
    private static final String HIGH_SCORE_KEY = "high_score";
    private int highScore = 0;



    public Control(GameActivity context, GameMode mode) {
        super(context);

        DisplayMetrics displayMetrics = new DisplayMetrics();
        context.getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
        WIDTH = (displayMetrics.widthPixels / 28) * 28;
        HEIGHT = (displayMetrics.heightPixels / 28) * 31;
        SPEED_SCARE = (WIDTH / 28) / SPEED_PER_PIXEL_SCARE;
        SPEED_BACK = 4 * SPEED_SCARE;
        SPEED = 2 * SPEED_SCARE;
        PIXEL = SPEED_PER_PIXEL_SCARE * SPEED_SCARE;
        MAP_W = PIXEL * 28;
        MAP_H = PIXEL * 31;
        MAP_X = (WIDTH - MAP_W) / 2;
        MAP_Y = (HEIGHT - MAP_H) / 3;
        DOT_SIZE = PIXEL / 10 * 3;
        POWER_SIZE = PIXEL / 10 * 8;
        SIZE_GHOST = PIXEL / 10 * 15;
        SIZE_PACMAN = PIXEL;
        BTN_SIZE = (HEIGHT - MAP_H - 40) / 6;
        BTN_X = (WIDTH / 2 - BTN_SIZE * 3 / 2);
        BTN_Y = (MAP_Y + PIXEL * 31 + 10);

        System.out.println("SCREEN WIDTH = " + WIDTH + " PIXEL=" + PIXEL + " SPEED=" + SPEED + " SCARE=" + SPEED_SCARE + " BACK=" + SPEED_BACK);

        gameActivity = context;
        this.setFocusable(true);
        this.getHolder().addCallback(this);
        picture = new Picture(this.getResources());
        sound = new Sound(context);
        paint = new Paint();

        up = new Rect(BTN_X + BTN_SIZE, BTN_Y, BTN_X + 2 * BTN_SIZE, BTN_Y + BTN_SIZE);
        down = new Rect(BTN_X + BTN_SIZE, BTN_Y + 2 * BTN_SIZE, BTN_X + 2 * BTN_SIZE, BTN_Y + 3 * BTN_SIZE);
        left = new Rect(BTN_X, BTN_Y + BTN_SIZE, BTN_X + BTN_SIZE, BTN_Y + 2 * BTN_SIZE);
        right = new Rect(BTN_X + 2 * BTN_SIZE, BTN_Y + BTN_SIZE, BTN_X + 3 * BTN_SIZE, BTN_Y + 2 * BTN_SIZE);

        this.gameMode = mode;

        highScore = gameActivity.getSharedPreferences(PREFS_NAME, GameActivity.MODE_PRIVATE)
                .getInt(HIGH_SCORE_KEY, 0);

    }

    // gọi từ Pacman khi ăn dot
    public static void registerEatenDot(int row, int col) {
        if (gameMode == GameMode.TIME || gameMode == GameMode.DELAY) {
            eatenDots.add(new DotEaten(row, col, System.currentTimeMillis()));
        }
    }



    public void resetPosition() {
        int i = 0;
        for (Ghost gh : ghosts) {
            gh.setPosition(Control.MAP_X + (12 + i) * PIXEL, Control.MAP_Y + 13 * PIXEL);
            i++;
        }
        pacman.setposition(Control.MAP_X + 13 * PIXEL, Control.MAP_Y + 23 * PIXEL);
    }

    public void setModeMove(Ghost.ModeMove modeMove) {
        System.out.println("Control.setModeMove ..." + modeMove);
        for (Ghost gh : ghosts) {
            gh.setModeMove(modeMove);
        }
    }

    public void updateModeMove() {
    }

//    public void updatePerSecond() {
//        timePlay++;
//        Ghost.ModeMove mode = getGhostModeMove();
//        if (mode == Ghost.ModeMove.CHASE) {
//            countDownModeMove--;
//            if (countDownModeMove == 0) {
//                setModeMove(Ghost.ModeMove.SCATTER);
//            }
//        } else if (mode != Ghost.ModeMove.BACK &&
//                mode != Ghost.ModeMove.SCARE &&
//                timePlay % TIME_CHANGE_MODE_MOVE == 0) {
//            // không phải rượt đuổi
//            setModeMove(Ghost.ModeMove.CHASE);
//            countDownModeMove = TIME_CHASE;
//        }
//    }

    public void updatePerSecond() {
        timePlay++;

        // xử lý hồi sinh dot cho TimeMode & DelayMode
        if (gameMode == GameMode.TIME || gameMode == GameMode.DELAY) {
            long now = System.currentTimeMillis();
            Iterator<DotEaten> it = eatenDots.iterator();
            while (it.hasNext()) {
                DotEaten dot = it.next();
                if (now - dot.eatenTime >= 4000) { // 10 giây hồi sinh
                    // hồi sinh lại dot thường (0) hoặc power dot (3)
                    if (level.getMap(dot.row, dot.col) == 2) {
                        level.setMap(dot.row, dot.col, 0);
                    } else if (level.getMap(dot.row, dot.col) == 4) {
                        level.setMap(dot.row, dot.col, 3);
                    }
                    it.remove(); // xóa khỏi danh sách theo dõi
                }
            }
        }

        // xử lý ghost mode
        Ghost.ModeMove mode = getGhostModeMove();
        if (mode == Ghost.ModeMove.CHASE) {
            countDownModeMove--;
            if (countDownModeMove == 0) {
                setModeMove(Ghost.ModeMove.SCATTER);
            }
        } else if (mode != Ghost.ModeMove.BACK &&
                mode != Ghost.ModeMove.SCARE &&
                timePlay % TIME_CHANGE_MODE_MOVE == 0) {
            // không phải rượt đuổi
            setModeMove(Ghost.ModeMove.CHASE);
            countDownModeMove = TIME_CHASE;
        }
    }


//    public void update() {
//        if (!endgame) {
//            updateModeMove();
//            pacman.move();
//            pacman.setScore(level, sound);
//            if (checkChase()) {
//                danger = true;
//            } else {
//                danger = false;
//            }
//            if (!checkPower()) {
//                pacman.count = 0;
//                if (sound.soundBg == sound.pac6) {
//                    sound.stopId(soundId);
//                    soundId = sound.playSoundBackground(sound.siren);
//                }
//            }
//
//            for (Ghost gh : ghosts) {
//                gh.update();
//            }
//
//            for (PowerFood powerFood : powerFoods) {
//                powerFood.update();
//            }
//            food.update();
//
//            if (pacman.live == 0 || pacman.countDot == 0) endgame = true;
//        }
//    }

    public void update() {
        if (!endgame) {
            updateModeMove();
            pacman.move();
            pacman.setScore(level, sound);

            if (checkChase()) {
                danger = true;
            } else {
                danger = false;
            }
            if (!checkPower()) {
                pacman.count = 0;
                if (sound.soundBg == sound.pac6) {
                    sound.stop(soundId);
                    soundId = sound.playSoundBackground(sound.siren);
                }
            }

            for (Ghost gh : ghosts) {
                gh.update();
            }

            for (PowerFood powerFood : powerFoods) {
                powerFood.update();
            }
            food.update();

            // -------------------------------
            // Xử lý theo chế độ
            // -------------------------------
            switch (gameMode) {
                case CLASSIC:
                    if (pacman.live == 0 || pacman.countDot == 0) endgame = true;
                    break;

                case TIME:
                    if (timePlay >= timeLimit) { // hết giờ
                        endgame = true;
                    }
                    if (pacman.live == 0) { // hết mạng trước giờ
                        endgame = true;
                    }
                    break;

                case DELAY:
                    if (timePlay >= timeLimit) {
                        endgame = true;
                    }
                    // mạng vô hạn → nếu chết thì respawn sau 3 giây
                    if (pacman.live == 0 && respawnCounter == 0) {
                        pacman.score -= 50;
                        respawnCounter = respawnDelay;
                    }
                    if (respawnCounter > 0) {
                        respawnCounter--;
                        if (respawnCounter == 0) {
                            pacman.live = 1; // hồi sinh lại
                            resetPosition();
                        }
                    }
                    break;
            }
        }
    }

//    public void draw(Canvas canvas) {
//        super.draw(canvas);
//        paint.setColor(Color.WHITE);
//        picture.drawBackground(canvas);
//
//        for (int y = 0; y < 30; y++)
//            for (int x = 0; x < 28; x++) {
//                if (level.checkMap(y, x, 0) || level.checkMap(y, x, 3)) {
//                    canvas.drawRect(MAP_X + x * PIXEL + PIXEL / 2 - DOT_SIZE / 2,
//                            MAP_Y + y * PIXEL + PIXEL / 2 - DOT_SIZE / 2,
//                            MAP_X + x * PIXEL + PIXEL / 2 + DOT_SIZE / 2,
//                            MAP_Y + y * PIXEL + PIXEL / 2 + DOT_SIZE / 2, paint);
//                }
//            }
//
//        // nút điều khiển
//        paint.setColor(Color.rgb(100, 100, 100));
//        canvas.drawRect(up, paint);
//        canvas.drawRect(down, paint);
//        canvas.drawRect(left, paint);
//        canvas.drawRect(right, paint);
//
//        // số mạng còn lại
//        for (int i = 0; i < pacman.live; i++) {
//            canvas.drawBitmap(pacman.image[2],
//                    WIDTH - MAP_X - (i + 1) * (SIZE_PACMAN + 10),
//                    (int) (WIDTH * 0.3) + SIZE_PACMAN, null);
//        }
//
//        paint.setTextSize(40);
//        canvas.drawText("Time : " + timePlay, MAP_X, (int) (WIDTH * 0.3), paint);
//        Ghost.ModeMove mode = getGhostModeMove();
//        /**
//         * scatter: gray
//         * normal: green
//         * chase: red
//         * scare: blue
//         */
//        if (mode != Ghost.ModeMove.SCATTER)
//            paint.setColor(mode == Ghost.ModeMove.CHASE
//                    ? Color.RED : mode == Ghost.ModeMove.SCARE
//                    ? Color.BLUE : Color.GREEN);
//        canvas.drawText(getGhostModeMove().toString(), WIDTH - MAP_X - 160, (int) (WIDTH * 0.3), paint);
//        paint.setColor(Color.WHITE);
//        canvas.drawText("Score : " + pacman.score, MAP_X, (int) (WIDTH * 0.3) + 60, paint);
//
//        for (PowerFood powerFood : powerFoods) {
//            powerFood.draw(canvas);
//        }
//
//        for (int i = 0; i < pacman.live; i++) {
//            canvas.drawBitmap(pacman.image[2], i * (PIXEL + 2), HEIGHT - PIXEL, null);
//        }
//
//        pacman.draw(canvas);
//        food.draw(canvas);
//        for (Ghost gs : ghosts) {
//            gs.draw(canvas);
//        }
//
//        paint.setColor(Color.WHITE);
//        if (endgame) {
//            sound.stopId(soundId);
//            if (pacman.live == 0) {
//                canvas.drawBitmap(picture.gameover, MAP_X, (int) ((HEIGHT - MAP_H) / 2), null);
//                if (playsoundend) {
//                    playsoundend = false;
//                    sound.play(sound.lose);
//                }
//            } else {
//                canvas.drawBitmap(picture.win, MAP_X, (int) ((HEIGHT - MAP_H) / 2), null);
//                if (playsoundend) {
//                    playsoundend = false;
//                    sound.play(sound.intermission);
//                }
//            }
//            paint.setColor(Color.YELLOW);
//            paint.setTextSize(60);
//            canvas.drawText("Touch to restart game",
//                    (int) ((WIDTH - MAP_W) + 50),
//                    (int) ((HEIGHT + MAP_H) / 3), paint);
//        }
//    }

    @Override
    public void draw(Canvas canvas) {
        super.draw(canvas);
//        paint.setColor(Color.WHITE);
//        picture.drawBackground(canvas);
//
//        // vẽ bóng nhỏ trên map
//        for (int y = 0; y < 30; y++) {
//            for (int x = 0; x < 28; x++) {
//                if (level.checkMap(y, x, 0) || level.checkMap(y, x, 3)) {
//                    canvas.drawRect(MAP_X + x * PIXEL + PIXEL / 2 - DOT_SIZE / 2,
//                            MAP_Y + y * PIXEL + PIXEL / 2 - DOT_SIZE / 2,
//                            MAP_X + x * PIXEL + PIXEL / 2 + DOT_SIZE / 2,
//                            MAP_Y + y * PIXEL + PIXEL / 2 + DOT_SIZE / 2, paint);
//                }
//            }
//        }
//
//        // nút điều khiển
//        paint.setColor(Color.rgb(100, 100, 100));
//        canvas.drawRect(up, paint);
//        canvas.drawRect(down, paint);
//        canvas.drawRect(left, paint);
//        canvas.drawRect(right, paint);
        // Vẽ background (hàm này đã cập nhật MAP_X, MAP_Y, PIXEL)
        paint.setColor(Color.WHITE);
        picture.drawBackground(canvas);

        // ================== VẼ DOT TRÊN MAP ==================
        for (int y = 0; y < 31; y++) {   // chú ý: map cao 31 ô, đừng để 30
            for (int x = 0; x < 28; x++) {
                if (level.checkMap(y, x, 0) || level.checkMap(y, x, 3)) {
                    float cx = MAP_X + x * PIXEL + PIXEL / 2f;
                    float cy = MAP_Y + y * PIXEL + PIXEL / 2f;
                    canvas.drawRect(
                            cx - DOT_SIZE / 2f,
                            cy - DOT_SIZE / 2f,
                            cx + DOT_SIZE / 2f,
                            cy + DOT_SIZE / 2f,
                            paint
                    );
                }
            }
        }

        // ================== VẼ NÚT ĐIỀU KHIỂN ==================
        paint.setColor(Color.rgb(100, 100, 100));
        canvas.drawRect(up, paint);
        canvas.drawRect(down, paint);
        canvas.drawRect(left, paint);
        canvas.drawRect(right, paint);

        // ---------------- HIỂN THỊ UI THEO GAME MODE ----------------
        paint.setColor(Color.WHITE);
        paint.setTextSize(40);

        if (gameMode == GameMode.CLASSIC) {
            // số mạng còn lại
            for (int i = 0; i < pacman.live; i++) {
                canvas.drawBitmap(pacman.image[2],
                        WIDTH - MAP_X - (i + 1) * (SIZE_PACMAN + 10),
                        (int) (WIDTH * 0.3) + SIZE_PACMAN, null);
            }
            // thời gian chơi (đếm lên)
            canvas.drawText("Time : " + timePlay, MAP_X, (int) (WIDTH * 0.3), paint);

        } else if (gameMode == GameMode.TIME) {
            int remainTime = (int) Math.max(0, timeLimit - timePlay); // TIME_LIMIT = 180
            canvas.drawText("Time left : " + remainTime, MAP_X, (int) (WIDTH * 0.3), paint);

            // số mạng còn lại
            for (int i = 0; i < pacman.live; i++) {
                canvas.drawBitmap(pacman.image[2],
                        WIDTH - MAP_X - (i + 1) * (SIZE_PACMAN + 10),
                        (int) (WIDTH * 0.3) + SIZE_PACMAN, null);
            }

        } else if (gameMode == GameMode.DELAY) {
            int remainTime = (int) Math.max(0, timeLimit - timePlay);
            canvas.drawText("Time left : " + remainTime, MAP_X, (int) (WIDTH * 0.3), paint);

            // Delay Mode: mạng vô hạn → chỉ hiển thị số lần chết
            canvas.drawText("Mạng vô hạn",
                    WIDTH - MAP_X - 200, (int) (WIDTH * 0.3) + 40, paint);
        }

        // điểm số chung cho cả 3 mode
        canvas.drawText("Score : " + pacman.score, MAP_X, (int) (WIDTH * 0.3) + 60, paint);

        // trạng thái ghost
        Ghost.ModeMove mode = getGhostModeMove();
        if (mode != Ghost.ModeMove.SCATTER) {
            paint.setColor(mode == Ghost.ModeMove.CHASE
                    ? Color.RED : mode == Ghost.ModeMove.SCARE
                    ? Color.BLUE : Color.GREEN);
        } else {
            paint.setColor(Color.GRAY);
        }
        canvas.drawText(getGhostModeMove().toString(),
                WIDTH - MAP_X - 160, (int) (WIDTH * 0.3), paint);

        // vẽ power food
        paint.setColor(Color.WHITE);
        for (PowerFood powerFood : powerFoods) {
            powerFood.draw(canvas);
        }

        // vẽ Pac-Man, food, ghosts
        pacman.draw(canvas);
        food.draw(canvas);
        for (Ghost gs : ghosts) {
            gs.draw(canvas);
        }

//        // màn hình kết thúc
//        paint.setColor(Color.WHITE);
//        if (endgame) {
//            sound.stop(soundId);
//            if (pacman.live == 0 && gameMode != GameMode.DELAY) {
//                canvas.drawBitmap(picture.gameover, MAP_X, (int) ((HEIGHT - MAP_H) / 2), null);
//                if (playsoundend) {
//                    playsoundend = false;
//                    sound.play(sound.lose);
//                }
//            } else {
//                canvas.drawBitmap(picture.win, MAP_X, (int) ((HEIGHT - MAP_H) / 2), null);
//                if (playsoundend) {
//                    playsoundend = false;
//                    sound.play(sound.intermission);
//                }
//            }
//            paint.setColor(Color.YELLOW);
//            paint.setTextSize(60);
//            canvas.drawText("Touch to restart game",
//                    (int) ((WIDTH - MAP_W) + 50),
//                    (int) ((HEIGHT + MAP_H) / 3), paint);
//        }

        // Vẽ màn hình kết thúc game
        paint.setColor(Color.WHITE);

        if (endgame) {
            // Dừng nhạc nền game
            sound.stop(soundId);

            //Kiem tra highScore
            if (pacman.score > highScore) {
                highScore = pacman.score;
                // Lưu vào SharedPreferences
                gameActivity.getSharedPreferences(PREFS_NAME, GameActivity.MODE_PRIVATE)
                        .edit()
                        .putInt(HIGH_SCORE_KEY, highScore)
                        .apply();
            }


            // Vẽ nền toàn màn hình
            canvas.drawColor(Color.BLACK); // hoặc dùng Bitmap background mới
            // Nếu bạn có ảnh background riêng:
            // canvas.drawBitmap(picture.endBackground, 0, 0, null);

            int centerX = WIDTH / 2;
            int centerY = HEIGHT / 2;

            Bitmap endBitmap;
            int textY;

            if (pacman.live == 0 && gameMode != GameMode.DELAY) {
                // Game Over
                endBitmap = picture.gameover; // ảnh Game Over mới
                if (playsoundend) {
                    playsoundend = false;
                    sound.play(sound.lose);
                }
                textY = centerY + endBitmap.getHeight() / 2 + 80;
            } else {
                // Victory
                endBitmap = picture.win; // ảnh Victory mới
                if (playsoundend) {
                    playsoundend = false;
                    sound.play(sound.intermission);
                }
                textY = centerY + endBitmap.getHeight() / 2 + 80;
            }

            // Vẽ ảnh kết thúc chính giữa
            canvas.drawBitmap(
                    endBitmap,
                    centerX - endBitmap.getWidth() / 2,
                    centerY - endBitmap.getHeight() / 2,
                    null
            );

            // Vẽ điểm số
            paint.setColor(Color.YELLOW);
            paint.setTextSize(80);
            paint.setTextAlign(Paint.Align.CENTER);
            canvas.drawText("Score: " + pacman.score, centerX, centerY - endBitmap.getHeight() / 2 - 20, paint);

            // Vẽ high score
            paint.setTextSize(60);
            paint.setColor(Color.CYAN);
            canvas.drawText("High Score: " + highScore, centerX, centerY - endBitmap.getHeight() / 2 + 40, paint);

            // Vẽ dòng chữ "Touch to restart game"
            paint.setTextSize(60);
            canvas.drawText("Touch to restart game", centerX, textY, paint);
        }


    }


    @Override
    public boolean onTouchEvent(MotionEvent e) {
        if (e.getAction() == MotionEvent.ACTION_DOWN) {
            if (endgame) {
                init(this.getHolder());
            }
            int x = (int) e.getX();
            int y = (int) e.getY();
            if (up.contains(x, y)) {
                pacman.setModeMove(Pacman.ModeMove.UP);
                return true;
            }
            if (down.contains(x, y)) {
                pacman.setModeMove(Pacman.ModeMove.DOWN);
                return true;
            }
            if (left.contains(x, y)) {
                pacman.setModeMove(Pacman.ModeMove.LEFT);
                return true;
            }
            if (right.contains(x, y)) {
                pacman.setModeMove(Pacman.ModeMove.RIGHT);
                return true;
            }
        }
        return false;
    }

    public boolean checkPower() {
        for (Ghost gh : ghosts) {
            if (gh.modemove == Ghost.ModeMove.SCARE)
                return true;
        }
        return false;
    }

    public Ghost.ModeMove getGhostModeMove() {
        boolean scare = false;
        boolean scatter = false;
        for (Ghost gh : ghosts) {
            if (gh.modemove == Ghost.ModeMove.CHASE)
                return Ghost.ModeMove.CHASE;
            if (gh.modemove == Ghost.ModeMove.SCARE)
                scare = true;
            if (gh.modemove == Ghost.ModeMove.SCATTER)
                scatter = true;
        }
        if (scare) return Ghost.ModeMove.SCARE;
        if (scatter) return Ghost.ModeMove.SCATTER;
        return Ghost.ModeMove.NORMAL;
    }

    public boolean checkChase() {
        for (Ghost gh : ghosts) {
            if (gh.modemove == Ghost.ModeMove.CHASE)
                return true;
        }
        return false;
    }

    @Override
    public void surfaceCreated(SurfaceHolder holder) {
        init(holder);

        thread = new GameThread(this, holder);
        thread.setRunning(true);
        thread.start();
    }

    public void init(SurfaceHolder holder) {
        picture = new Picture(this.getResources());
        level = new Level();

        endgame = false;
        danger = false;
        playsoundend = true;
        timePlay = 0;

        pacman = new Pacman(picture.pacman);
        ghosts = new ArrayList<>();

        sound.play(sound.intermission);

        soundId = sound.playSoundBackground(sound.siren);

        int[] a = {1, 1, 1, 29, 26, 1, 26, 29};

        for (int i = 0; i < 4; i++) {
            Ghost gh0 = new Ghost(this, (12 + i), 14, a[i * 2], a[i * 2 + 1]);
            ghosts.add(gh0);
        }

        powerFoods = new ArrayList<>();
        powerFoods.add(new PowerFood(this, 1, 3));
        powerFoods.add(new PowerFood(this, 1, 28));
        powerFoods.add(new PowerFood(this, 26, 3));
        powerFoods.add(new PowerFood(this, 26, 28));
        food = new Food(this, 13 * PIXEL, 17 * PIXEL);
    }

    @Override
    public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {
        System.out.println("Change .......................");
    }

    @Override
    public void surfaceDestroyed(SurfaceHolder holder) {
        boolean retry = true;
        while (retry) {
            try {
                this.thread.setRunning(false);
                // Parent thread must wait until the end of GameThread.
                this.thread.join();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    public void pauseGame() {
        if (thread != null) {
            thread.setRunning(false);
            try {
                thread.join();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            thread = null;
        }
        if (sound != null) {
            sound.stopAll(); // dừng nhạc nền
        }
    }

    public void stopGame() {
        pauseGame(); // đã dừng thread + nhạc
        // Giải phóng thêm nếu cần (bitmap, đối tượng, ...)
    }


    public Pacman getPacman() {
        return pacman;
    }

    public Sound getSound() {
        return sound;
    }

    public GameThread getThread() {
        return thread;
    }

    public ArrayList<Ghost> getGhosts() {
        return ghosts;
    }

    public ArrayList<PowerFood> getPowerFoods() {
        return powerFoods;
    }

    public Level getLevel() {
        return level;
    }

}
