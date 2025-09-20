package com.android.lostandfound.splash;

import android.os.Bundle;

import com.android.lostandfound.base.BaseActivity;
import com.android.lostandfound.home.HomeActivity;
import com.android.lostandfound.user.LoginActivity;

public class SplashActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        sharedPreferences = getSharedPreferences("MyPref", MODE_PRIVATE);
        if (sharedPreferences.getBoolean("Logged", false))
            moveIntent(HomeActivity.class, true);
        else
            moveIntent(LoginActivity.class, true);
    }
}
