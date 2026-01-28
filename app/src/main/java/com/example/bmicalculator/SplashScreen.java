package com.example.bmicalculator;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class SplashScreen extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash_screen);

        // 1. অ্যানিমেশন লোড করা
        Animation splashAnim = AnimationUtils.loadAnimation(this, R.anim.splash_anim);

        // 2. ভিউ খুঁজে বের করা
        ImageView imgLogo = findViewById(R.id.imgLogo);
        TextView txtAppName = findViewById(R.id.txtAppName);

        // 3. ইমেজ এবং টেক্সটে অ্যানিমেশন সেট করা
        imgLogo.setAnimation(splashAnim);
        txtAppName.setAnimation(splashAnim);

        // 4. ৩ সেকেন্ড (3000ms) পর MainActivity তে যাওয়া
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                Intent intent = new Intent(SplashScreen.this, MainActivity.class);
                startActivity(intent);
                finish(); // ব্যাক বাটন চাপলে যেন আবার স্প্ল্যাশ স্ক্রিনে না আসে
            }
        }, 3000);
    }
}