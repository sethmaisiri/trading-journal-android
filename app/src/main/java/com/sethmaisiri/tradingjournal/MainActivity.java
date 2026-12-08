package com.sethmaisiri.tradingjournal;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

/** Dashboard: headline numbers plus navigation to the other four screens. */
public class MainActivity extends AppCompatActivity {
    private TradeDbHelper db;
    private TextView tvNet, tvSummary, tvPlan;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        db = new TradeDbHelper(this);
        tvNet = findViewById(R.id.tvNet);
        tvSummary = findViewById(R.id.tvSummary);
        tvPlan = findViewById(R.id.tvPlan);

        findViewById(R.id.btnAdd).setOnClickListener(v -> startActivity(new Intent(this, AddTradeActivity.class)));
        findViewById(R.id.btnHistory).setOnClickListener(v -> startActivity(new Intent(this, HistoryActivity.class)));
        findViewById(R.id.btnStats).setOnClickListener(v -> startActivity(new Intent(this, StatsActivity.class)));
        findViewById(R.id.btnSettings).setOnClickListener(v -> startActivity(new Intent(this, SettingsActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        TradeStats s = TradeStats.from(db.getAll());
        tvNet.setText(String.format(Locale.US, "%+.2f", s.net));
        tvNet.setTextColor(s.net > 0 ? getColor(R.color.profit) : s.net < 0 ? getColor(R.color.loss) : Color.WHITE);
        tvSummary.setText(String.format(Locale.US, "%d trades · win rate %.1f%%", s.total, s.winRate()));
        tvPlan.setText(Prefs.isPremium(this)
                ? "Premium plan"
                : String.format(Locale.US, "Free plan: %d / %d trades used", s.total, Prefs.FREE_TRADE_LIMIT));
    }

    @Override
    protected void onDestroy() {
        db.close();
        super.onDestroy();
    }
}
