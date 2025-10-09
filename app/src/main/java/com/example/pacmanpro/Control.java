package com.example.pacmanpro;

import static com.example.pacmanpro.SettingsActivity.KEY_BACKGROUND_MUSIC;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.core.content.res.ResourcesCompat;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

@SuppressWarnings("serial")
public class Control extends SurfaceView implements SurfaceHolder.Callback {
    // constant game
    public static final int SCORE_FOOD = 1000;
    public static final int SPEED_PER_PIXEL_SCARE = 16;
    public static final int TIME_CHANGE_MODE_MOVE = 30; // 50
    public static final int TIME_SCARE = 15; //20
    public static final int TIME_END_SCARE = 3; // 5
    public static final int TIME_CHASE = 40; // 25
    public static final int DEFAULT_ROW = 23;
    public static final int DEFAULT_COLUMN = 13;

    // environment variable
    public static int WIDTH;
    public static int HEIGHT;
    public static int PIXEL = 28;
    public static int SPEED = 4;
    public static int SPEED_SCARE = 1;
    public static int SPEED_BACK = 4;
    public static int HUD_HEIGHT = 120;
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

    private Paint paint;
    long timePlay = 0, countDownModeMove = 0;
    private Rect up, down, left, right;
    private Hunter pacman;
    private ArrayList<Sentinel> ghosts;
    private ArrayList<PowerFood> powerFoods;
    private Food food;
    public Picture picture;
    Sound sound;
    public int soundId = 0;

    private Map level;
    private GameThread thread;
    private boolean endgame = false, danger = false, playsoundend = true;
    private boolean nameInputShown = false;
    private GameActivity gameActivity;

    public enum GameMode {
        CLASSIC, TIME, DELAY
    }

    static GameMode gameMode = GameMode.CLASSIC;

    private long timeLimit = 90;
    private long respawnDelay = 5;
    private long respawnCounter = 0;

    private static List<DotEaten> eatenDots = new ArrayList<>();
    private static class DotEaten {
        int row, col;
        long eatenTime;

        DotEaten(int row, int col, long eatenTime) {
            this.row = row;
            this.col = col;
            this.eatenTime = eatenTime;
        }
    }

    private boolean mapPositioned = false; // mặc định false


    private static final String PREFS_NAME = "pacman_prefs";
    private static final int TOP_SCORE_COUNT = 5;

    private final StringBuilder sb = new StringBuilder();


//    public Control(GameActivity context, GameMode mode) {
//        super(context);
//
//        DisplayMetrics displayMetrics = new DisplayMetrics();
//        context.getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
//        WIDTH = (displayMetrics.widthPixels / 28) * 28;
//        HEIGHT = (displayMetrics.heightPixels / 28) * 31;
//        SPEED_SCARE = (WIDTH / 28) / SPEED_PER_PIXEL_SCARE;
//        SPEED_BACK = 4 * SPEED_SCARE;
//        SPEED = 2 * SPEED_SCARE;
//        PIXEL = SPEED_PER_PIXEL_SCARE * SPEED_SCARE;
//        MAP_W = PIXEL * 28;
//        MAP_H = PIXEL * 31;
//        MAP_X = (WIDTH - MAP_W) / 2;
//        MAP_Y = (HEIGHT - MAP_H) / 3;
//        DOT_SIZE = PIXEL / 10 * 3;
//        POWER_SIZE = PIXEL / 10 * 8;
//        SIZE_GHOST = PIXEL / 10 * 15;
//        SIZE_PACMAN = PIXEL;
//        BTN_SIZE = (HEIGHT - MAP_H - 40) / 6;
//        BTN_X = (WIDTH / 2 - BTN_SIZE * 3 / 2);
//        BTN_Y = (MAP_Y + PIXEL * 31 + 10);
//
//        gameActivity = context;
//        this.setFocusable(true);
//        this.getHolder().addCallback(this);
//        picture = new Picture(this.getResources());
//        sound = new Sound(context);
//        paint = new Paint();
//
//        up = new Rect(BTN_X + BTN_SIZE, BTN_Y, BTN_X + 2 * BTN_SIZE, BTN_Y + BTN_SIZE);
//        down = new Rect(BTN_X + BTN_SIZE, BTN_Y + 2 * BTN_SIZE, BTN_X + 2 * BTN_SIZE, BTN_Y + 3 * BTN_SIZE);
//        left = new Rect(BTN_X, BTN_Y + BTN_SIZE, BTN_X + BTN_SIZE, BTN_Y + 2 * BTN_SIZE);
//        right = new Rect(BTN_X + 2 * BTN_SIZE, BTN_Y + BTN_SIZE, BTN_X + 3 * BTN_SIZE, BTN_Y + 2 * BTN_SIZE);
//
//        this.gameMode = mode;
//
//        Log.d("CONTROL", "PIXEL=" + PIXEL + " MAP_W=" + MAP_W + " MAP_H=" + MAP_H +
//                " MAP_X=" + MAP_X + " MAP_Y=" + MAP_Y +
//                " SPEED_SCARE=" + SPEED_SCARE + " SPEED=" + SPEED + " SPEED_BACK=" + SPEED_BACK);
//    }

    public Control(GameActivity context, GameMode mode) {
        super(context);

        DisplayMetrics displayMetrics = new DisplayMetrics();
        context.getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
        WIDTH = (displayMetrics.widthPixels / 28) * 28;
        HEIGHT = (displayMetrics.heightPixels / 28) * 31;

        // Set PIXEL cố định bằng 20
        PIXEL = 24;

        // Tính toán lại các giá trị dựa trên PIXEL = 20
        SPEED_SCARE = 2;
        SPEED_BACK = 6;
        SPEED = 4;

//        MAP_W = PIXEL * 28;
//        MAP_H = PIXEL * 31;
//        HUD_HEIGHT = 120; // vùng HUD chiếm chỗ phía trên
//        MAP_X = (WIDTH - MAP_W) / 2;   // vẫn căn giữa ngang
//        MAP_Y = HUD_HEIGHT + 40; // map nằm ngay dưới HUD

        if (!mapPositioned) {
            MAP_W = PIXEL * 28;
            MAP_H = PIXEL * 31;
            MAP_X = (WIDTH - MAP_W) / 2;   // căn giữa ngang
            MAP_Y = HUD_HEIGHT + 40;       // map nằm ngay dưới HUD
            mapPositioned = true;           // đã tính xong
        }


        DOT_SIZE = PIXEL / 10 * 3;
        POWER_SIZE = PIXEL / 10 * 8;
        SIZE_GHOST = PIXEL / 10 * 15;
        SIZE_PACMAN = PIXEL;
        BTN_SIZE = (HEIGHT - MAP_H - 40) / 6;
        BTN_X = (WIDTH / 2 - BTN_SIZE * 3 / 2);
//      BTN_Y = (MAP_Y + PIXEL * 31 + 10);

        BTN_Y = MAP_Y + MAP_H + 60; // ép nút luôn ở cuối màn hình


        gameActivity = context;
        this.setFocusable(true);
        this.getHolder().addCallback(this);
        picture = new Picture(this.getResources());
        sound = new Sound(context);
        paint = new Paint();
        paint.setAntiAlias(true);
        paint.setTextSize(20);
        paint.setColor(Color.WHITE);

        Typeface pressStart2P = ResourcesCompat.getFont(getContext(), R.font.press_start_2p);
        paint.setTypeface(pressStart2P);

        up = new Rect(BTN_X + BTN_SIZE, BTN_Y, BTN_X + 2 * BTN_SIZE, BTN_Y + BTN_SIZE);
        down = new Rect(BTN_X + BTN_SIZE, BTN_Y + 2 * BTN_SIZE, BTN_X + 2 * BTN_SIZE, BTN_Y + 3 * BTN_SIZE);
        left = new Rect(BTN_X, BTN_Y + BTN_SIZE, BTN_X + BTN_SIZE, BTN_Y + 2 * BTN_SIZE);
        right = new Rect(BTN_X + 2 * BTN_SIZE, BTN_Y + BTN_SIZE, BTN_X + 3 * BTN_SIZE, BTN_Y + 2 * BTN_SIZE);

        this.gameMode = mode;

        Log.d("CONTROL", "PIXEL=" + PIXEL + " MAP_W=" + MAP_W + " MAP_H=" + MAP_H +
                " MAP_X=" + MAP_X + " MAP_Y=" + MAP_Y +
                " SPEED_SCARE=" + SPEED_SCARE + " SPEED=" + SPEED + " SPEED_BACK=" + SPEED_BACK);
    }

    public static void registerEatenDot(int row, int col) {
        if (gameMode == GameMode.TIME || gameMode == GameMode.DELAY) {
            eatenDots.add(new DotEaten(row, col, System.currentTimeMillis()));
        }
    }

    public void resetPosition() {
        int i = 0;
        for (Sentinel gh : ghosts) {
            gh.setPosition(Control.MAP_X + (12 + i) * PIXEL, Control.MAP_Y + 13 * PIXEL);
            gh.resetState();
            i++;
        }
        pacman.setposition(Control.MAP_X + 13 * PIXEL, Control.MAP_Y + 23 * PIXEL);
    }

    public void setModeMove(Sentinel.ModeMove modeMove) {
        System.out.println("Control.setModeMove ..." + modeMove);
        for (Sentinel gh : ghosts) {
            gh.setModeMove(modeMove);
        }
    }

    public void updatePerSecond() {
        timePlay++;
        if (gameMode == GameMode.TIME || gameMode == GameMode.DELAY) {
            long now = System.currentTimeMillis();
            Iterator<DotEaten> it = eatenDots.iterator();
            while (it.hasNext()) {
                DotEaten dot = it.next();
                if (now - dot.eatenTime >= 4000) {
                    if (level.getMap(dot.row, dot.col) == 2) {
                        level.setMap(dot.row, dot.col, 0);
                    } else if (level.getMap(dot.row, dot.col) == 4) {
                        level.setMap(dot.row, dot.col, 3);
                    }
                    it.remove();
                }
            }
        }

        Sentinel.ModeMove mode = getGhostModeMove();
        if (mode == Sentinel.ModeMove.CHASE) {
            countDownModeMove--;
            if (countDownModeMove == 0) {
                setModeMove(Sentinel.ModeMove.SCATTER);
            }
        } else if (mode != Sentinel.ModeMove.BACK &&
                mode != Sentinel.ModeMove.SCARE &&
                timePlay % TIME_CHANGE_MODE_MOVE == 0) {
            setModeMove(Sentinel.ModeMove.CHASE);
            countDownModeMove = TIME_CHASE;
        }
    }

    public void update() {
        if (!endgame) {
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

            for (Sentinel gh : ghosts) {
                gh.update();
            }

            for (PowerFood powerFood : powerFoods) {
                powerFood.update();
            }
            food.update();

            switch (gameMode) {
                case CLASSIC:
                    if (pacman.live == 0 || pacman.countDot == 0) endgame = true;
                    break;
                case TIME:
                    if (timePlay >= timeLimit || pacman.live == 0) {
                        endgame = true;
                    }
                    break;
                case DELAY:
                    if (timePlay >= timeLimit) {
                        endgame = true;
                    }
                    if (pacman.live == 0 && respawnCounter == 0) {
                        pacman.score -= 50;
                        respawnCounter = respawnDelay;
                    }
                    if (respawnCounter > 0) {
                        respawnCounter--;
                        if (respawnCounter == 0) {
                            pacman.live = 1;
                            resetPosition();
                        }
                    }
                    break;
            }
        }
    }

    @Override
    public void draw(Canvas canvas) {
        super.draw(canvas);
        paint.setColor(Color.WHITE);
        picture.drawBackground(canvas);

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.YELLOW);

        for (int y = 0; y < 31; y++) {
            for (int x = 0; x < 28; x++) {
                if (level.checkMap(y, x, 0) || level.checkMap(y, x, 3)) {
                    float cx = MAP_X + x * PIXEL + PIXEL / 2f;
                    float cy = MAP_Y + y * PIXEL + PIXEL / 2f;
                    float radius = DOT_SIZE / 2f;

                    canvas.drawCircle(cx, cy, radius, paint);
                }
            }
        }


        paint.setColor(Color.rgb(100, 100, 100));
        canvas.drawRect(up, paint);
        canvas.drawRect(down, paint);
        canvas.drawRect(left, paint);
        canvas.drawRect(right, paint);


        paint.setColor(Color.WHITE);
        paint.setTextSize(20);

//        if (gameMode == GameMode.CLASSIC) {
//            for (int i = 0; i < pacman.live; i++) {
//                canvas.drawBitmap(pacman.image[2],
//                        WIDTH - MAP_X - (i + 1) * (SIZE_PACMAN + 10),
//                        (int) (WIDTH * 0.3) + SIZE_PACMAN, null);
//            }
//            canvas.drawText("Time: " + timePlay, MAP_X, (int) (WIDTH * 0.3), paint);
//        } else if (gameMode == GameMode.TIME) {
//            int remainTime = (int) Math.max(0, timeLimit - timePlay);
//            canvas.drawText("Time: " + remainTime, MAP_X, (int) (WIDTH * 0.3), paint);
//            for (int i = 0; i < pacman.live; i++) {
//                canvas.drawBitmap(pacman.image[2],
//                        WIDTH - MAP_X - (i + 1) * (SIZE_PACMAN + 10),
//                        (int) (WIDTH * 0.3) + SIZE_PACMAN, null);
//            }
//        } else if (gameMode == GameMode.DELAY) {
//            int remainTime = (int) Math.max(0, timeLimit - timePlay);
//            canvas.drawText("Time: " + remainTime, MAP_X, (int) (WIDTH * 0.3), paint);
//            canvas.drawText("Mạng: ∞",
//                    WIDTH - MAP_X - 200, (int) (WIDTH * 0.3) + 40, paint);
//        }
//
//        canvas.drawText("Score: " + pacman.score, MAP_X, (int) (WIDTH * 0.3) + 60, paint);
//
//        Sentinel.ModeMove mode = getGhostModeMove();
//        if (mode != Sentinel.ModeMove.SCATTER) {
//            paint.setColor(mode == Sentinel.ModeMove.CHASE
//                    ? Color.RED : mode == Sentinel.ModeMove.SCARE
//                    ? Color.BLUE : Color.GREEN);
//        } else {
//            paint.setColor(Color.GRAY);
//        }
//        canvas.drawText(getGhostModeMove().toString(),
//                WIDTH - MAP_X - 160, (int) (WIDTH * 0.3), paint);

        // Tính vị trí cơ bản cho HUD sát trên cùng màn hình
        int hudBaseY = 40;  // HUD cách mép trên màn hình

// Reset StringBuilder trước khi dùng
        sb.setLength(0);

        if (gameMode == GameMode.CLASSIC) {
            // Time góc trái
            sb.append("Time: ").append(timePlay);
            canvas.drawText(sb.toString(), MAP_X, hudBaseY, paint);

            // Vẽ mạng Pacman góc phải
            for (int i = 0; i < pacman.live; i++) {
                canvas.drawBitmap(pacman.image[2],
                        WIDTH - MAP_X - (i + 1) * (SIZE_PACMAN + 10),
                        hudBaseY + SIZE_PACMAN / 2, null);
            }

        } else if (gameMode == GameMode.TIME) {
            int remainTime = (int) Math.max(0, timeLimit - timePlay);
            sb.append("Time: ").append(remainTime);
            canvas.drawText(sb.toString(), MAP_X, hudBaseY, paint);

            for (int i = 0; i < pacman.live; i++) {
                canvas.drawBitmap(pacman.image[2],
                        WIDTH - MAP_X - (i + 1) * (SIZE_PACMAN + 10),
                        hudBaseY + SIZE_PACMAN / 2, null);
            }

        } else if (gameMode == GameMode.DELAY) {
            int remainTime = (int) Math.max(0, timeLimit - timePlay);
            sb.append("Time: ").append(remainTime);
            canvas.drawText(sb.toString(), MAP_X, hudBaseY, paint);

            sb.setLength(0);
            sb.append("Mạng: ∞");
            canvas.drawText(sb.toString(),
                    WIDTH - MAP_X - 200, hudBaseY + 40, paint);
        }

// Score nằm ngay dưới Time
        sb.setLength(0);
        sb.append("Score: ").append(pacman.score);
        canvas.drawText(sb.toString(), MAP_X, hudBaseY + 40, paint);

// Ghost mode góc phải
        Sentinel.ModeMove mode = getGhostModeMove();
        if (mode != Sentinel.ModeMove.SCATTER) {
            paint.setColor(mode == Sentinel.ModeMove.CHASE
                    ? Color.RED : mode == Sentinel.ModeMove.SCARE
                    ? Color.BLUE : Color.GREEN);
        } else {
            paint.setColor(Color.GRAY);
        }
        canvas.drawText(mode.toString(),
                WIDTH - MAP_X - 160, hudBaseY, paint);


        paint.setColor(Color.WHITE);
//        paint.setTypeface(pressStart2P);
        for (PowerFood powerFood : powerFoods) {
            powerFood.draw(canvas);
        }

        pacman.draw(canvas);
        food.draw(canvas);
        for (Sentinel gs : ghosts) {
            gs.draw(canvas);
        }

        paint.setColor(Color.WHITE);
//        paint.setTypeface(pressStart2P);

        if (endgame) {
            sound.stop(soundId);
            canvas.drawColor(Color.BLACK);

            int centerX = WIDTH / 2;
            int centerY = HEIGHT / 2;

            paint.setTextAlign(Paint.Align.CENTER);
//            paint.setTypeface(pressStart2P);
            paint.setTextSize(60);

            if (pacman.live == 0 && gameMode != GameMode.DELAY) {
                paint.setColor(Color.RED);
                canvas.drawText("GAME OVER", centerX, centerY - 400, paint);
                if (playsoundend) {
                    playsoundend = false;
                    sound.play(sound.lose);
                }
            } else {
                paint.setColor(Color.GREEN);
                canvas.drawText("VICTORY", centerX, centerY - 400, paint);
                if (playsoundend) {
                    playsoundend = false;
                    sound.play(sound.victory);
                }
            }

            List<HighScoreEntry> topScores = getTopScores(gameMode);
            int highScore = topScores.isEmpty() ? 0 : topScores.get(0).score;

            paint.setTextSize(30);
            paint.setColor(Color.YELLOW);
            canvas.drawText("Score: " + pacman.score, centerX, centerY - 200, paint);
            paint.setColor(Color.CYAN);
            canvas.drawText("High Score: " + highScore, centerX, centerY - 100, paint);

            int buttonSize = 150;
            int spacing = 60;
            int totalWidth = buttonSize * 3 + spacing * 2;
            int startX = centerX - totalWidth / 2;
            int buttonY = centerY + 50;

            canvas.drawBitmap(picture.replayButton, startX, buttonY, null);
            canvas.drawBitmap(picture.menuButton, startX + buttonSize + spacing, buttonY, null);
            canvas.drawBitmap(picture.ratingButton, startX + (buttonSize + spacing) * 2, buttonY, null);

            // Chỉ hiển thị hộp thoại nhập tên một lần
            if (!nameInputShown && isInTopScores(pacman.score, gameMode)) {
                nameInputShown = true;
                gameActivity.runOnUiThread(() -> showNameInputDialog(pacman.score, gameMode));
            }
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        int x = (int) e.getX();
        int y = (int) e.getY();

        if (e.getAction() == MotionEvent.ACTION_DOWN) {
            if (endgame) {
                int buttonSize = 150;
                int spacing = 60;
                int centerX = WIDTH / 2;
                int centerY = HEIGHT / 2;
                int totalWidth = buttonSize * 3 + spacing * 2;
                int startX = centerX - totalWidth / 2;
                int buttonY = centerY + 50;

                if (x >= startX && x <= startX + buttonSize &&
                        y >= buttonY && y <= buttonY + buttonSize) {
                    nameInputShown = true;
                    init(this.getHolder());
                    return true;
                }

                if (x >= startX + buttonSize + spacing &&
                        x <= startX + 2 * buttonSize + spacing &&
                        y >= buttonY && y <= buttonY + buttonSize) {

                    Intent intent = new Intent(gameActivity, MainActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    gameActivity.startActivity(intent);
                    gameActivity.finish();
                    return true;
                }


                if (x >= startX + 2 * (buttonSize + spacing) &&
                        x <= startX + 3 * buttonSize + 2 * spacing &&
                        y >= buttonY && y <= buttonY + buttonSize) {
                    Intent intent = new Intent(gameActivity, HighScoreActivity.class);
                    intent.putExtra("game_mode", gameMode.toString());
                    gameActivity.startActivity(intent);
                    return true;
                }

                return false;
            }

            if (up.contains(x, y)) {
                pacman.setModeMove(Hunter.ModeMove.UP);
                return true;
            }
            if (down.contains(x, y)) {
                pacman.setModeMove(Hunter.ModeMove.DOWN);
                return true;
            }
            if (left.contains(x, y)) {
                pacman.setModeMove(Hunter.ModeMove.LEFT);
                return true;
            }
            if (right.contains(x, y)) {
                pacman.setModeMove(Hunter.ModeMove.RIGHT);
                return true;
            }
        }
        return false;
    }

    public boolean checkPower() {
        for (Sentinel gh : ghosts) {
            if (gh.modemove == Sentinel.ModeMove.SCARE)
                return true;
        }
        return false;
    }

    public Sentinel.ModeMove getGhostModeMove() {
        boolean scare = false;
        boolean scatter = false;
        for (Sentinel gh : ghosts) {
            if (gh.modemove == Sentinel.ModeMove.CHASE)
                return Sentinel.ModeMove.CHASE;
            if (gh.modemove == Sentinel.ModeMove.SCARE)
                scare = true;
            if (gh.modemove == Sentinel.ModeMove.SCATTER)
                scatter = true;
        }
        if (scare) return Sentinel.ModeMove.SCARE;
        if (scatter) return Sentinel.ModeMove.SCATTER;
        return Sentinel.ModeMove.NORMAL;
    }

    public boolean checkChase() {
        for (Sentinel gh : ghosts) {
            if (gh.modemove == Sentinel.ModeMove.CHASE)
                return true;
        }
        return false;
    }

    @Override
    public void surfaceCreated(SurfaceHolder holder) {
        if (!endgame) {
            init(holder);
        }
        thread = new GameThread(this, holder);
        thread.setRunning(true);
        thread.start();
    }

    public void init(SurfaceHolder holder) {
        picture = new Picture(this.getResources());
        level = new Map();
        endgame = false;
        danger = false;
        playsoundend = true;
        nameInputShown = false; // Reset khi khởi tạo game mới
        timePlay = 0;

        pacman = new Hunter(picture.pacman);
        ghosts = new ArrayList<>();
        sound.play(sound.intermission);
        soundId = sound.playSoundBackground(sound.siren);

        int[] a = {1, 1, 1, 29, 26, 1, 26, 29};
        for (int i = 0; i < 4; i++) {
            Sentinel gh0 = new Sentinel(this, (12 + i), 14, a[i * 2], a[i * 2 + 1]);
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
            sound.stopAll();
        }
    }

    public void stopGame() {
        pauseGame();
    }

    public Hunter getPacman() {
        return pacman;
    }

    public Sound getSound() {
        return sound;
    }

    public GameThread getThread() {
        return thread;
    }

    public ArrayList<PowerFood> getPowerFoods() {
        return powerFoods;
    }

    public Map getLevel() {
        return level;
    }

    // ------------------- High Score Management -------------------

    private static class HighScoreEntry {
        String name;
        int score;

        HighScoreEntry(String name, int score) {
            this.name = name;
            this.score = score;
        }
    }

    private String getHighScoreKey(GameMode mode) {
        return "high_scores_" + mode.toString().toLowerCase();
    }

    private List<HighScoreEntry> getTopScores(GameMode mode) {
        SharedPreferences prefs = gameActivity.getSharedPreferences(PREFS_NAME, GameActivity.MODE_PRIVATE);
        String key = getHighScoreKey(mode);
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
        return scores;
    }

    private boolean isInTopScores(int newScore, GameMode mode) {
        List<HighScoreEntry> scores = getTopScores(mode);
        if (scores.size() < TOP_SCORE_COUNT) {
            return true;
        }
        for (HighScoreEntry entry : scores) {
            if (newScore > entry.score) {
                return true;
            }
        }
        return false;
    }

    private void showNameInputDialog(int score, GameMode mode) {
        LayoutInflater inflater = LayoutInflater.from(gameActivity);
        View dialogView = inflater.inflate(R.layout.dialog_name_input, null);

        TextView title = dialogView.findViewById(R.id.dialogTitle);
        TextView message = dialogView.findViewById(R.id.dialogMessage);
        EditText input = dialogView.findViewById(R.id.nameInput);
        Button btnSave = dialogView.findViewById(R.id.btnSave);
        Button btnCancel = dialogView.findViewById(R.id.btnCancel);

        Typeface pressStart2P = ResourcesCompat.getFont(gameActivity, R.font.press_start_2p);
        title.setTypeface(pressStart2P);
        message.setTypeface(pressStart2P);
        input.setTypeface(pressStart2P);
        btnSave.setTypeface(pressStart2P);
        btnCancel.setTypeface(pressStart2P);

        // Cập nhật điểm hiển thị
        message.setText("BẠN ĐÃ ĐẠT " + score + " ĐIỂM!\nNHẬP TÊN CỦA BẠN:");

        AlertDialog dialog = new AlertDialog.Builder(gameActivity)
                .setView(dialogView)
                .setCancelable(false)
                .create();

        dialog.show();
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

        // Sự kiện nút
        btnSave.setOnClickListener(v -> {
            String name = input.getText().toString().trim();
            if (name.isEmpty()) name = "NGƯỜI CHƠI";
            updateHighScores(score, name, mode);
            dialog.dismiss();
        });

        btnCancel.setOnClickListener(v -> {
            updateHighScores(score, "NGƯỜI CHƠI", mode);
            dialog.dismiss();
        });
    }




    private void updateHighScores(int newScore, String name, GameMode mode) {
        if (newScore <= 0) return;

        List<HighScoreEntry> scores = getTopScores(mode);
        scores.add(new HighScoreEntry(name, newScore));
        scores.sort((o1, o2) -> Integer.compare(o2.score, o1.score));
        if (scores.size() > TOP_SCORE_COUNT) {
            scores = scores.subList(0, TOP_SCORE_COUNT);
        }

        SharedPreferences prefs = gameActivity.getSharedPreferences(PREFS_NAME, GameActivity.MODE_PRIVATE);
        String key = getHighScoreKey(mode);
        JSONArray array = new JSONArray();
        for (HighScoreEntry entry : scores) {
            try {
                JSONObject obj = new JSONObject();
                obj.put("name", entry.name);
                obj.put("score", entry.score);
                array.put(obj);
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
        prefs.edit().putString(key, array.toString()).apply();
    }

    public void updateSoundSettings() {
        SharedPreferences prefs = gameActivity.getSharedPreferences(PREFS_NAME, GameActivity.MODE_PRIVATE);
        boolean backgroundMusicEnabled = prefs.getBoolean(KEY_BACKGROUND_MUSIC, true);
        if (!backgroundMusicEnabled && soundId != -1) {
            sound.stop(soundId);
            soundId = -1;
        } else if (backgroundMusicEnabled && soundId == -1 && !endgame) {
            soundId = sound.playSoundBackground(sound.siren);
        }
    }
}
