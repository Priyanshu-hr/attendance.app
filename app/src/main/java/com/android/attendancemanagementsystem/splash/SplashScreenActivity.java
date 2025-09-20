package com.android.attendancemanagementsystem.splash;

import android.os.Bundle;

import com.android.attendancemanagementsystem.base.BaseActivity;
import com.android.attendancemanagementsystem.home.HomeActivity;

public class SplashScreenActivity extends BaseActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        moveIntent(HomeActivity.class, true);
    }
}
