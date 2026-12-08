package com.sethmaisiri.tradingjournal;

import android.content.Context;
import android.content.SharedPreferences;

/** Freemium state kept in SharedPreferences. */
public final class Prefs {
    public static final int FREE_TRADE_LIMIT = 30;
    private static final String FILE = "journal_prefs";
    private static final String KEY_PREMIUM = "premium";

    private Prefs() { }

    private static SharedPreferences sp(Context c) {
        return c.getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    public static boolean isPremium(Context c) { return sp(c).getBoolean(KEY_PREMIUM, false); }

    public static void setPremium(Context c, boolean v) { sp(c).edit().putBoolean(KEY_PREMIUM, v).apply(); }
}
