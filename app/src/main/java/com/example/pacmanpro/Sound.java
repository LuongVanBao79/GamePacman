package com.example.pacmanpro;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.SoundPool;
import android.os.Build;

import java.util.HashSet;
import java.util.Set;

public class Sound {
    public int eat, eatFruit, eatGhost, intermission, lose, start, siren, pac6, soundBg;
    public SoundPool soundPool;
    private boolean soundPoolLoaded;

    private Set<Integer> activeStreams = new HashSet<>(); // Lưu tất cả streamId đang phát

    public Sound(Context context) {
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

        this.soundPool.setOnLoadCompleteListener(new SoundPool.OnLoadCompleteListener() {
            @Override
            public void onLoadComplete(SoundPool soundPool, int sampleId, int status) {
                soundPoolLoaded = true;
            }
        });

        this.eat = this.soundPool.load(context, R.raw.pacman_eat, 1);
        eatFruit = this.soundPool.load(context, R.raw.pacman_eatfruit, 1);
        eatGhost = this.soundPool.load(context, R.raw.pacman_eatghost, 1);
        pac6 = this.soundPool.load(context, R.raw.pac6, 1);
        siren = this.soundPool.load(context, R.raw.siren, 1);
        start = this.soundPool.load(context, R.raw.pacman_start, 1);
        lose = this.soundPool.load(context, R.raw.pacman_lose, 1);
        intermission = this.soundPool.load(context, R.raw.pacman_intermission, 1);
    }

    public int playSoundBackground(int id) {
        if (this.soundPoolLoaded) {
            float leftVolumn = 0.8f;
            float rightVolumn = 0.8f;
            soundBg = id;
            int streamId = this.soundPool.play(id, leftVolumn, rightVolumn, 1, -1, 1f);
            activeStreams.add(streamId); // lưu streamId
            return streamId;
        }
        return -1;
    }

    public int play(int id) {
        if (this.soundPoolLoaded) {
            float leftVolumn = 0.8f;
            float rightVolumn = 0.8f;
            int streamId = this.soundPool.play(id, leftVolumn, rightVolumn, 1, 0, 1f);
            activeStreams.add(streamId); // lưu streamId
            return streamId;
        }
        return -1;
    }

    public void stop(int streamId) {
        this.soundPool.stop(streamId);
        activeStreams.remove(streamId);
    }

    public void stopAll() {
        for (int streamId : activeStreams) {
            this.soundPool.stop(streamId);
        }
        activeStreams.clear(); // xóa hết streamId sau khi dừng
    }
}
