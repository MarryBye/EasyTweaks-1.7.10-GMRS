package com.marrybye.easytweaks.debug;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityMobSpawner;
import net.minecraft.world.World;

import com.marrybye.easytweaks.mixins.WorldServerInvoker;

/**
 * Speed factors of the debug commands. They live only until the server stops.
 *
 * <p>
 * The world clock is left alone: many mods run a job when the time is a multiple of something, and a clock that jumps
 * would skip those jobs. The extra ticks stop when they have used up their part of the server tick, so a factor that is
 * too high for the machine slows the test down instead of the server.
 */
public final class DebugSpeed {

    public static final int MAX_FACTOR = 1000;
    private static final long BUDGET_NANOS = 35_000_000L;

    private static int blocks = 1;
    private static int spawns = 1;
    private static long deadline;
    private static long wanted;
    private static long done;
    private static int spawnPasses;

    private DebugSpeed() {}

    public static int getBlocks() {
        return blocks;
    }

    public static int getSpawns() {
        return spawns;
    }

    public static void setBlocks(int factor) {
        blocks = factor;
        wanted = done = 0L;
    }

    public static void setSpawns(int factor) {
        spawns = factor;
        wanted = done = 0L;
    }

    public static void reset() {
        setBlocks(1);
        setSpawns(1);
    }

    /** Share of the wanted extra ticks the server had time for, in percent. */
    public static int getDonePercent() {
        return wanted == 0L ? 100 : (int) (done * 100L / wanted);
    }

    /** Called before the worlds tick. All worlds share the time. */
    public static void beginServerTick() {
        deadline = System.nanoTime() + BUDGET_NANOS;
    }

    /** Extra random block ticks and tile entity updates of a world. */
    public static void tickBlocks(World world) {
        if (blocks > 1 && !world.playerEntities.isEmpty()) {
            repeat(blocks - 1, () -> {
                ((WorldServerInvoker) world).easyTweaks$tickBlocks();
                updateTileEntities(world, false);
            });
        }
        if (spawns > 1 && !world.playerEntities.isEmpty()) {
            repeat(spawns - 1, () -> updateTileEntities(world, true));
        }
    }

    @SuppressWarnings("unchecked")
    private static void updateTileEntities(World world, boolean spawners) {
        List<TileEntity> tiles = new ArrayList<>();
        for (TileEntity tile : (List<TileEntity>) world.loadedTileEntityList) {
            // Spawner blocks belong to the speed of mob spawning.
            if (tile instanceof TileEntityMobSpawner == spawners) tiles.add(tile);
        }
        for (TileEntity tile : tiles) {
            if (!tile.isInvalid() && tile.hasWorldObj()
                && tile.canUpdate()
                && world.blockExists(tile.xCoord, tile.yCoord, tile.zCoord)) tile.updateEntity();
        }
    }

    /** Animals spawn in one pass of 400, as without the extra passes. */
    public static boolean isAnimalTurn() {
        return ++spawnPasses % 400 == 0;
    }

    /** Runs an extra step as often as the time of this server tick allows. */
    public static void repeat(int times, Runnable step) {
        wanted += times;
        for (int i = 0; i < times && System.nanoTime() < deadline; i++) {
            step.run();
            done++;
        }
    }
}
