package com.example.christmas;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/** A thunderstorm where it is cold enough to snow is a blizzard. */
public final class Blizzard {
    private Blizzard() {
    }

    public static boolean at(Level level, BlockPos pos) {
        return level.isThundering() && level.getBiome(pos).value().coldEnoughToSnow(pos) && level.canSeeSky(pos);
    }
}
