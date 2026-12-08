package com.sethmaisiri.tradingjournal;

import static org.junit.Assert.assertEquals;

import java.util.Arrays;
import org.junit.Test;

public class TradeCalculatorTest {
    private static final double EPS = 1e-9;

    @Test public void buyProfitsWhenPriceRises() {
        assertEquals(10.0, TradeCalculator.profit(Trade.BUY, 100, 110, 1, 1), EPS);
    }

    @Test public void sellProfitsWhenPriceFalls() {
        assertEquals(10.0, TradeCalculator.profit(Trade.SELL, 110, 100, 1, 1), EPS);
    }

    @Test public void lossesAreNegative() {
        assertEquals(-5.0, TradeCalculator.profit(Trade.BUY, 100, 95, 1, 1), EPS);
        assertEquals(-5.0, TradeCalculator.profit(Trade.SELL, 100, 105, 1, 1), EPS);
    }

    @Test public void scalesWithLotsAndContractSize() {
        assertEquals(2 * 0.5 * 10, TradeCalculator.profit(Trade.BUY, 100, 102, 0.5, 10), EPS);
    }

    @Test public void statsAggregate() {
        Trade a = new Trade(AssetType.V75, Trade.BUY, 1, 100, 110, "");   // +10
        Trade b = new Trade(AssetType.V75, Trade.BUY, 1, 100, 96, "");    // -4
        Trade c = new Trade(AssetType.JUMP_100, Trade.SELL, 1, 50, 40, ""); // +10
        TradeStats s = TradeStats.from(Arrays.asList(a, b, c));
        assertEquals(3, s.total);
        assertEquals(2, s.wins);
        assertEquals(1, s.losses);
        assertEquals(16.0, s.net, EPS);
        assertEquals(5.0, s.profitFactor(), EPS);
        assertEquals(200.0 / 3, s.winRate(), 1e-6);
    }
}
