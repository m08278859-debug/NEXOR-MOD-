package com.nexor.watcher.item;

/** The NEXOR hydration item; retained under its original registry ID. */
public class WaterFlaskItem extends SurvivalDrinkItem {
    public static final String THIRST_KEY = "nexor_earth_thirst";
    public static final int MAX_THIRST = 20;

    public WaterFlaskItem() {
        super(8, 0);
    }
}
