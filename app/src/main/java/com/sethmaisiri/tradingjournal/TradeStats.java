package com.sethmaisiri.tradingjournal;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Aggregate statistics over a list of trades (no Android dependencies, easy to unit test). */
public class TradeStats {
    public int total, wins, losses;
    public double net, grossProfit, grossLoss, best, worst;
    public final Map<AssetType, double[]> byAsset = new EnumMap<>(AssetType.class); // {count, net}

    public static TradeStats from(List<Trade> trades) {
        TradeStats s = new TradeStats();
        s.total = trades.size();
        boolean first = true;
        for (Trade t : trades) {
            s.net += t.profit;
            if (t.profit > 0) { s.wins++; s.grossProfit += t.profit; }
            else if (t.profit < 0) { s.losses++; s.grossLoss += -t.profit; }
            if (first || t.profit > s.best) s.best = t.profit;
            if (first || t.profit < s.worst) s.worst = t.profit;
            first = false;
            double[] a = s.byAsset.get(t.asset);
            if (a == null) { a = new double[2]; s.byAsset.put(t.asset, a); }
            a[0] += 1;
            a[1] += t.profit;
        }
        return s;
    }

    /** Wins as a percentage of all trades (break-even trades count as non-wins). */
    public double winRate() { return total == 0 ? 0 : 100.0 * wins / total; }

    public double avgWin() { return wins == 0 ? 0 : grossProfit / wins; }

    public double avgLoss() { return losses == 0 ? 0 : grossLoss / losses; }

    /** Gross profit / gross loss. Returns 0 when there are no losses (undefined). */
    public double profitFactor() { return grossLoss == 0 ? 0 : grossProfit / grossLoss; }
}
