package com.sethmaisiri.tradingjournal;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;
import java.util.Map;

/** Performance statistics. The per-asset breakdown is a Premium feature. */
public class StatsActivity extends AppCompatActivity {
    private TradeDbHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stats);
        db = new TradeDbHelper(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        TradeStats s = TradeStats.from(db.getAll());
        TextView tv = findViewById(R.id.tvStats);
        if (s.total == 0) {
            tv.setText("No trades yet.");
            ((TextView) findViewById(R.id.tvByAsset)).setText("");
            return;
        }
        tv.setText(String.format(Locale.US,
                "Total trades: %d\nWins / losses: %d / %d\nWin rate: %.1f%%\n\nNet P/L: %+.2f\n"
                        + "Average win: %.2f\nAverage loss: %.2f\nProfit factor: %s\n\nBest trade: %+.2f\nWorst trade: %+.2f",
                s.total, s.wins, s.losses, s.winRate(), s.net, s.avgWin(), s.avgLoss(),
                s.grossLoss == 0 ? "n/a" : String.format(Locale.US, "%.2f", s.profitFactor()), s.best, s.worst));

        TextView byAsset = findViewById(R.id.tvByAsset);
        if (!Prefs.isPremium(this)) {
            byAsset.setText("Per-asset breakdown is a Premium feature (Settings & Premium).");
            return;
        }
        StringBuilder sb = new StringBuilder("By asset\n\n");
        for (Map.Entry<AssetType, double[]> e : s.byAsset.entrySet()) {
            sb.append(String.format(Locale.US, "%s: %d trades, %+.2f\n", e.getKey().getLabel(), (int) e.getValue()[0], e.getValue()[1]));
        }
        byAsset.setText(sb.toString());
    }

    @Override
    protected void onDestroy() {
        db.close();
        super.onDestroy();
    }
}
