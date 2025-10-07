package com.example.pacmanpro;

import android.content.Context;
import android.content.SharedPreferences;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.SoundPool;
import android.os.Build;

import java.util.HashSet;
import java.util.Set;

public class Sound {
    public int eat, eatFruit, eatGhost, intermission, lose, start, siren, pac6, victory, soundBg;
    public SoundPool soundPool;
    private boolean soundPoolLoaded;
    private Set<Integer> activeStreams = new HashSet<>();
    private Context context; // Lưu context làm field

    private static final String PREFS_NAME = "pacman_prefs";
    private static final String KEY_SOUND_EFFECTS = "sound_effects_enabled";
    private static final String KEY_BACKGROUND_MUSIC = "background_music_enabled";

    public Sound(Context context) {
        this.context = context; // Lưu context
        if (Build.VERSION.SDK_INT >= 21) {
            AudioAttributes audioAttrib = new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build();
            SoundPool.Builder builder = new SoundPool.Builder();
            builder.setAudioAttributes(audioAttrib).setMaxStreams(100);
            this.soundPool = builder.build();
        } else {
            this.soundPool = new SoundPool(100, AudioManager.STREAM_MUSIC, 0);
        }

        this.soundPool.setOnLoadCompleteListener((soundPool, sampleId, status) -> {
            soundPoolLoaded = true;
        });

        this.eat = this.soundPool.load(context, R.raw.pacman_eat, 1);
        eatFruit = this.soundPool.load(context, R.raw.pacman_eatfruit, 1);
        eatGhost = this.soundPool.load(context, R.raw.pacman_eatghost, 1);
        pac6 = this.soundPool.load(context, R.raw.pac6, 1);
        siren = this.soundPool.load(context, R.raw.siren, 1);
        start = this.soundPool.load(context, R.raw.pacman_start, 1);
        lose = this.soundPool.load(context, R.raw.pacman_lose, 1);
        intermission = this.soundPool.load(context, R.raw.pacman_intermission, 1);
        victory = this.soundPool.load(context, R.raw.victory, 1);
    }

    public int playSoundBackground(int id) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        boolean backgroundMusicEnabled = prefs.getBoolean(KEY_BACKGROUND_MUSIC, true);

        if (soundPoolLoaded && backgroundMusicEnabled) {
            float leftVolume = 0.8f;
            float rightVolume = 0.8f;
            soundBg = id;
            int streamId = this.soundPool.play(id, leftVolume, rightVolume, 1, -1, 1f);
            if (streamId != 0) {
                activeStreams.add(streamId);
            }
            return streamId;
        }
        return -1;
    }

    public int play(int id) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        boolean soundEffectsEnabled = prefs.getBoolean(KEY_SOUND_EFFECTS, true);

        if (soundPoolLoaded && soundEffectsEnabled) {
            float leftVolume = 0.8f;
            float rightVolume = 0.8f;
            int streamId = this.soundPool.play(id, leftVolume, rightVolume, 1, 0, 1f);
            if (streamId != 0) {
                activeStreams.add(streamId);
            }
            return streamId;
        }
        return -1;
    }

    public void stop(int streamId) {
        if (streamId != -1) {
            this.soundPool.stop(streamId);
            activeStreams.remove(streamId);
        }
    }

    public void stopAll() {
        for (int streamId : activeStreams) {
            this.soundPool.stop(streamId);
        }
        activeStreams.clear();
    }
}
