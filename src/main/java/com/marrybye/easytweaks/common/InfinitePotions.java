package com.marrybye.easytweaks.common;

import com.marrybye.easytweaks.Config;

/**
 * Infinite potion effects of modern Minecraft for 1.7.10, where mods fake them with a huge number of ticks.
 *
 * <p>
 * 26.4 marks such an effect with a duration of -1. Mods for 1.7.10 take that for an expired effect, so an effect counts
 * as infinite from a configured length on and keeps a large positive duration that never leaves this range.
 */
public final class InfinitePotions {

    /** The sign of the 26.4 translation {@code effect.duration.infinite}. */
    public static final String SIGN = "\u221E";
    private static final int TICKS_PER_HOUR = 72000;

    private InfinitePotions() {}

    public static boolean isInfinite(int duration) {
        return Config.isInfinitePotions() && duration >= Config.infinitePotionHours * TICKS_PER_HOUR;
    }

    /**
     * Duration to count down from. At the end of the infinite range it starts again one hour higher. It is not frozen,
     * because poison, regeneration and the updates for the client depend on the ticks going by.
     */
    public static int beforeCountdown(int duration) {
        return isInfinite(duration) && !isInfinite(duration - 1) ? duration + TICKS_PER_HOUR : duration;
    }
}
