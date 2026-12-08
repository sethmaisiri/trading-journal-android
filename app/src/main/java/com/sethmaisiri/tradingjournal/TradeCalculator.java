package com.sethmaisiri.tradingjournal;

/** MT5-style profit maths. */
public final class TradeCalculator {
    private TradeCalculator() { }

    /**
     * MT5 profit for CFD-style symbols (account currency = quote currency):
     * <pre>
     *   BUY : (exit - entry) * lots * contractSize
     *   SELL: (entry - exit) * lots * contractSize
     * </pre>
     */
    public static double profit(String direction, double entry, double exit, double lots, double contractSize) {
        double move = Trade.SELL.equals(direction) ? (entry - exit) : (exit - entry);
        return move * lots * contractSize;
    }
}
