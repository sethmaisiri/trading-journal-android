package com.sethmaisiri.tradingjournal;

/**
 * Deriv Synthetic Indices offered on MT5, with the contract size used for profit maths.
 *
 * IMPORTANT: contract sizes and lot steps differ per symbol and per broker account type.
 * The values below are defaults. Check each symbol's specification in your MT5 terminal
 * (right-click symbol -> Specification -> "Contract size") and edit them here.
 */
public enum AssetType {
    V75_1S("Volatility 75 (1s) Index", 1.0),
    V75("Volatility 75 Index", 1.0),
    JUMP_100("Jump 100 Index", 1.0),
    V100_1S("Volatility 100 (1s) Index", 1.0),
    BOOM_1000("Boom 1000 Index", 1.0),
    CRASH_1000("Crash 1000 Index", 1.0),
    OTHER("Other", 1.0);

    private final String label;
    private final double contractSize;

    AssetType(String label, double contractSize) {
        this.label = label;
        this.contractSize = contractSize;
    }

    public String getLabel() { return label; }

    public double getContractSize() { return contractSize; }

    @Override
    public String toString() { return label; }

    /** Safe lookup used when reading rows from the database. */
    public static AssetType fromName(String name) {
        for (AssetType t : values()) {
            if (t.name().equals(name)) return t;
        }
        return OTHER;
    }
}
