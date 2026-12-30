package com.lml.util;

/** 两个入口共用的游戏参数。 */
public final class GameConfig {
    private GameConfig() {}

    public static final int INITIAL_MP = 100;
    public static final int SKILL_COST = 10;
    public static final int MP_RECOVERY_PERCENT = 30;
    public static final int WINS_UNTIL_DROP = 3;
    public static final int PASSWORD_ATTEMPTS = 3;
}
