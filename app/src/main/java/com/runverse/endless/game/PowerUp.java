package com.runverse.endless.game;

/** Things the runner can pick up. Chance is relative to the others. */
public enum PowerUp {
    /** Pulls in coins from every lane. */
    MAGNET(10f, 25),
    /** Absorbs one crash. Lasts until it is used. */
    SHIELD(0f, 20),
    /** Dashes forward and smashes through everything. */
    ROCKET(4.5f, 15),
    DOUBLE_COINS(12f, 22),
    /** Jumps high enough to clear cars, boulders and gates. */
    JUMP_BOOST(10f, 18);

    public final float seconds;
    final int chance;

    PowerUp(float seconds, int chance) {
        this.seconds = seconds;
        this.chance = chance;
    }
}
