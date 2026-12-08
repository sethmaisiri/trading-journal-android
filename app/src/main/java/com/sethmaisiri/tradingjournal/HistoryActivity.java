package com.sethmaisiri.tradingjournal;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** Scrollable trade history. Long-press a row to delete it. */
public class HistoryActivity extends AppCompatActivity {
    private TradeDbHelper db;
    private final List<Trade> trades = new ArrayList<>();
    private TradeAdapter adapter;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);
        db = new TradeDbHelper(this);
        tvEmpty = findViewById(R.id.tvEmpty);
        ListView lv = findViewById(R.id.lvTrades);
        adapter = new TradeAdapter();
        lv.setAdapter(adapter);
        lv.setOnItemLongClickListener((parent, view, position, id) -> {
            Trade t = trades.get(position);
            new AlertDialog.Builder(this)
                    .setTitle("Delete trade?")
                    .setMessage(t.asset.getLabel() + " " + t.direction + " " + String.format(Locale.US, "%+.2f", t.profit))
                    .setPositiveButton("Delete", (d, w) -> { db.delete(t.id); reload(); })
                    .setNegativeButton("Cancel", null)
                    .show();
            return true;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        reload();
    }

    private void reload() {
        trades.clear();
        trades.addAll(db.getAll());
        adapter.notifyDataSetChanged();
        tvEmpty.setVisibility(trades.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    protected void onDestroy() {
        db.close();
        super.onDestroy();
    }

    private class TradeAdapter extends BaseAdapter {
        private final SimpleDateFormat fmt = new SimpleDateFormat("dd MMM yyyy HH:mm", Locale.getDefault());

        @Override public int getCount() { return trades.size(); }
        @Override public Object getItem(int i) { return trades.get(i); }
        @Override public long getItemId(int i) { return trades.get(i).id; }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            View v = convertView != null ? convertView
                    : LayoutInflater.from(HistoryActivity.this).inflate(R.layout.item_trade, parent, false);
            Trade t = trades.get(position);
            ((TextView) v.findViewById(R.id.tvTitle)).setText(t.asset.getLabel() + " · " + t.direction);
            TextView p = v.findViewById(R.id.tvProfit);
            p.setText(String.format(Locale.US, "%+.2f", t.profit));
            p.setTextColor(getColor(t.profit >= 0 ? R.color.profit : R.color.loss));
            ((TextView) v.findViewById(R.id.tvDetail)).setText(String.format(Locale.US,
                    "%s\n%.3f lots · %.2f → %.2f", fmt.format(new Date(t.openedAt)), t.lots, t.entry, t.exit));
            TextView n = v.findViewById(R.id.tvNotes);
            n.setText(t.notes);
            n.setVisibility(t.notes == null || t.notes.isEmpty() ? View.GONE : View.VISIBLE);
            return v;
        }
    }
}
