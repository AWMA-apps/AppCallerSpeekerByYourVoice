package com.doroob.usyc;

import static com.doroob.usyc.BroadK.TAG_FOLLOW_INCOMING_CALL;

import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.os.Handler;
import android.os.IBinder;
import android.telephony.TelephonyManager;
import android.util.Log;

import java.io.File;
import java.io.IOException;

public class MyService extends Service {
    private NumbersDatabaseClass DB;
    private String pth;
    private int ring, musicValue, currentSTREAM_MUSIC, maxRing,
            maxMusic, currentSTREAM_RING, delayTime, SoundValue, repeatDelayTime;
    String number;
    private boolean isWorking, repeat, mute_mode;
    private AudioManager audioManager;
    private boolean isMute = false, destroyed = false;

    public MyService() {
        Log.d(TAG_FOLLOW_INCOMING_CALL, "MyService Constructor called");
    }

    @Override
    public IBinder onBind(Intent intent) {
        Log.i(TAG_FOLLOW_INCOMING_CALL, "MyService: onBind");
        return null;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        number = intent.getStringExtra(TelephonyManager.EXTRA_INCOMING_NUMBER);
        Log.i(TAG_FOLLOW_INCOMING_CALL, "MyService: onStartCommand, Number: " + number);
        tryToWork();
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        Log.d(TAG_FOLLOW_INCOMING_CALL, "MyService: onDestroy");
        destroyed = true;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        Log.d(TAG_FOLLOW_INCOMING_CALL, "MyService: onCreate");
    }

    public void tryToWork() {
        Log.d(TAG_FOLLOW_INCOMING_CALL, "MyService: tryToWork");
        setValues();
        if (isWorking) {
            try {
                Thread.sleep(1000 * delayTime);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            DB = new NumbersDatabaseClass(getApplicationContext());
            if (currentSTREAM_RING > 0 || mute_mode) {
                speak(DB.correct(number));

            }
        }
    }

    public void setValues() {
        SharedPreferences settings = getSharedPreferences("Settings", Context.MODE_PRIVATE);
        mute_mode = settings.getBoolean("MuteMode", true);
        audioManager = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
        //maxMusic = audioManager != null ? audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC) : 10;
        maxRing = audioManager != null ? audioManager.getStreamMaxVolume(AudioManager.STREAM_RING) : 10;
        maxMusic = audioManager != null ? audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC) : 10;
        SoundValue = settings.getInt("SoundValue", maxMusic);
        delayTime = settings.getInt("DelayTime", 15);
        isWorking = settings.getBoolean("Work", true);
        repeat = settings.getBoolean("Repeat", true);
        repeatDelayTime = settings.getInt("RepeatDelay", 5);
        currentSTREAM_RING = audioManager.getStreamVolume(AudioManager.STREAM_RING);
        if (currentSTREAM_RING <= 0) isMute = true;
        currentSTREAM_MUSIC = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC);
    }

    public void speak(String comingCorrectedNumber) {
        if (this.currentSTREAM_RING > 0) ring = maxRing * 20 / 100;
        else ring = 0;
        musicValue = maxMusic * SoundValue / 10;
        // set value of musicValue and ring when speaking;;;
        pth = get_path(comingCorrectedNumber);
        Log.d(TAG_FOLLOW_INCOMING_CALL, "MyService: speak");
        try {
            MediaPlayer m = new MediaPlayer();
            m.setDataSource(pth);
            m.prepare();
            m.start();
            m.setOnCompletionListener(mediaPlayer -> {
                chickIfRepeat();
            });
        } catch (IOException e) {
            e.printStackTrace();
        } catch (IllegalStateException ignored) {

        }
    }

    private void chickIfRepeat() {
        Log.d(TAG_FOLLOW_INCOMING_CALL, "MyService: CheckIfRepeat");
        if (repeat & !destroyed) {
            try {
                final MediaPlayer m = new MediaPlayer();
                m.setDataSource(pth);
                m.prepare();
                audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, musicValue, 0);
                if (!isMute)
                    audioManager.setStreamVolume(AudioManager.STREAM_RING, ring, 0);
                m.start();
                m.setOnCompletionListener(mp -> {
                    if (!isMute)
                        audioManager.setStreamVolume(AudioManager.STREAM_RING, currentSTREAM_RING, 0);
                    audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, currentSTREAM_MUSIC, 0);
                    m.release();
                });
            } catch (IOException e) {
                e.printStackTrace();
            } catch (IllegalStateException ignored) {

            }

            Handler handler = new Handler();
            handler.postDelayed(this::chickIfRepeat, 1000L * delayTime);
        }
    }

    public String get_path(String N) {
        Log.d(TAG_FOLLOW_INCOMING_CALL, "MyService: getPath");
        String filepath = getFilesDir().getPath();
        File file = new File(filepath, ".Recs");
        if (!file.exists()) {
            file.mkdirs();
        }
        return (file.getAbsolutePath() + "/" + N + ".wav");
    }

}