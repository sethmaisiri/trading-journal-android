package com.sethmaisiri.tradingjournal;

/** Plain data object for one journal entry (no Android dependencies). */
public class Trade {
    public static final String BUY = "BUY";
    public static final String SELL = "SELL";

    public long id;
    public AssetType asset;
    public String direction;   // BUY or SELL
    public double lots;
    public double entry;
    public double exit;
    public double profit;      // computed with TradeCalculator at save time
    public long openedAt;      // epoch millis
    public String notes;

    public Trade() { }

    public Trade(AssetType asset, String direction, double lots, double entry, double exit, String notes) {
        this.asset = asset;
        this.direction = direction;
        this.lots = lots;
        this.entry = entry;
        this.exit = exit;
        this.notes = notes == null ? "" : notes;
        this.openedAt = System.currentTimeMillis();
        this.profit = TradeCalculator.profit(direction, entry, exit, lots, asset.getContractSize());
    }
}
