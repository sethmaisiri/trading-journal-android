package com.sethmaisiri.tradingjournal;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import java.util.Locale;

/** Trade entry form with a live profit preview and a freemium gate. */
public class AddTradeActivity extends AppCompatActivity {
    private TradeDbHelper db;
    private Spinner spAsset;
    private RadioButton rbBuy;
    private EditText etLots, etEntry, etExit, etNotes;
    private TextView tvPreview;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_trade);
        db = new TradeDbHelper(this);

        spAsset = findViewById(R.id.spAsset);
        rbBuy = findViewById(R.id.rbBuy);
        etLots = findViewById(R.id.etLots);
        etEntry = findViewById(R.id.etEntry);
        etExit = findViewById(R.id.etExit);
        etNotes = findViewById(R.id.etNotes);
        tvPreview = findViewById(R.id.tvPreview);

        // Custom asset-type spinner: dark item layouts for both the closed and dropdown states
        ArrayAdapter<AssetType> adapter = new ArrayAdapter<AssetType>(this, R.layout.spinner_item, AssetType.values()) {
            @Override public View getDropDownView(int position, View convertView, ViewGroup parent) {
                return super.getView(position, convertView, parent);
            }
        };
        spAsset.setAdapter(adapter);

        TextWatcher refresh = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void afterTextChanged(Editable s) { updatePreview(); }
        };
        etLots.addTextChangedListener(refresh);
        etEntry.addTextChangedListener(refresh);
        etExit.addTextChangedListener(refresh);
        rbBuy.setOnCheckedChangeListener((b, checked) -> updatePreview());
        spAsset.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(android.widget.AdapterView<?> p, View v, int pos, long id) { updatePreview(); }
            @Override public void onNothingSelected(android.widget.AdapterView<?> p) { }
        });

        findViewById(R.id.btnSave).setOnClickListener(v -> save());
    }

    private Double parse(EditText e) {
        try {
            String s = e.getText().toString().trim();
            return s.isEmpty() ? null : Double.valueOf(s);
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private String direction() { return rbBuy.isChecked() ? Trade.BUY : Trade.SELL; }

    private void updatePreview() {
        Double lots = parse(etLots), entry = parse(etEntry), exit = parse(etExit);
        if (lots == null || entry == null || exit == null) {
            tvPreview.setText("Profit preview: –");
            tvPreview.setTextColor(getColor(R.color.text));
            return;
        }
        AssetType a = (AssetType) spAsset.getSelectedItem();
        double p = TradeCalculator.profit(direction(), entry, exit, lots, a.getContractSize());
        tvPreview.setText(String.format(Locale.US, "Profit preview: %+.2f", p));
        tvPreview.setTextColor(getColor(p >= 0 ? R.color.profit : R.color.loss));
    }

    private void save() {
        if (!Prefs.isPremium(this) && db.count() >= Prefs.FREE_TRADE_LIMIT) {
            new AlertDialog.Builder(this)
                    .setTitle("Free limit reached")
                    .setMessage("The free plan stores up to " + Prefs.FREE_TRADE_LIMIT + " trades. Upgrade for unlimited history.")
                    .setPositiveButton("See Premium", (d, w) -> startActivity(new Intent(this, SettingsActivity.class)))
                    .setNegativeButton("Cancel", null)
                    .show();
            return;
        }
        Double lots = parse(etLots), entry = parse(etEntry), exit = parse(etExit);
        if (lots == null || lots <= 0) { etLots.setError("Enter a lot size > 0"); return; }
        if (entry == null) { etEntry.setError("Enter the entry price"); return; }
        if (exit == null) { etExit.setError("Enter the exit price"); return; }

        AssetType asset = (AssetType) spAsset.getSelectedItem();
        Trade t = new Trade(asset, direction(), lots, entry, exit, etNotes.getText().toString().trim());
        db.insert(t);
        Toast.makeText(this, String.format(Locale.US, "Saved: %+.2f", t.profit), Toast.LENGTH_SHORT).show();
        finish();
    }

    @Override
    protected void onDestroy() {
        db.close();
        super.onDestroy();
    }
}
