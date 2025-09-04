package com.doroob.usyc;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.widget.TextView;

public class SplashActivity extends AppCompatActivity {

TextView tvVer;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
        tvVer=findViewById(R.id.tvVer);
        tvVer.setText("v"+BuildConfig.VERSION_NAME);
        waitMe();
    }

    boolean waited = false;

    public void waitMe() {
        final int speed = 300;
        final Handler handler = new Handler();
        Runnable runnable = new Runnable() {
            @Override
            public void run() {
                if (!waited) {
                    waited = true;
                    handler.postDelayed(this, speed);
                } else {
                    startActivity(new Intent(SplashActivity.this,MainActivity.class));
                    SplashActivity.this.finish();
                }

            }
        };
        handler.postDelayed(runnable, speed);
    }
}