package com.sethmaisiri.tradingjournal;

import android.os.Bundle;
import android.widget.Switch;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

/** Freemium plan screen. The switch simulates an upgrade; real billing would use Google Play Billing. */
public class SettingsActivity extends AppCompatActivity {
    private TextView tvPlanInfo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        tvPlanInfo = findViewById(R.id.tvPlanInfo);
        Switch sw = findViewById(R.id.swPremium);
        sw.setChecked(Prefs.isPremium(this));
        refresh();
        sw.setOnCheckedChangeListener((b, checked) -> { Prefs.setPremium(this, checked); refresh(); });
    }

    private void refresh() {
        tvPlanInfo.setText(Prefs.isPremium(this) ? "Current plan: Premium" : "Current plan: Free");
    }
}
