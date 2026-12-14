package com.example.oblaco;

import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

public class LoadedUserDataActivity extends AppCompatActivity {

    private static final long SPLASH_DELAY_MS = 3000L;

    MediaPlayer mPlayer;
    Handler handler;
    Runnable goToMainRunnable;
    boolean navigated = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_loaded_user_data);
        Init();
        ScheduleNavigation();
    }

    private void Init() {
        mPlayer = MediaPlayer.create(this, R.raw.noise);
        if (mPlayer != null) {
            mPlayer.setVolume(0.2f, 0.2f);
            mPlayer.setLooping(true);
            mPlayer.start();
        }
    }

    private void ScheduleNavigation() {
        handler = new Handler(Looper.getMainLooper());
        goToMainRunnable = () -> {
            if (!navigated) {
                navigated = true;
                startActivity(new Intent(this, MainActivity.class));
                finish();
            }
        };
        handler.postDelayed(goToMainRunnable, SPLASH_DELAY_MS);
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (mPlayer != null) mPlayer.start();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (mPlayer != null && mPlayer.isPlaying()) mPlayer.pause();
    }

    @Override
    public void onStop() {
        super.onStop();
        if (mPlayer != null && mPlayer.isPlaying()) mPlayer.stop();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (handler != null && goToMainRunnable != null) {
            handler.removeCallbacks(goToMainRunnable);
        }
        if (mPlayer != null) {
            if (mPlayer.isPlaying()) mPlayer.stop();
            mPlayer.release();
            mPlayer = null;
        }
    }
}