package com.marrybye.easytweaks.debug;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.INpc;
import net.minecraft.entity.boss.IBossDisplayData;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.ChatComponentTranslation;

/** {@code /easytweaks}: tools for testing a world. */
public class CommandEasyTweaks extends CommandBase {

    /** The area whose mobs count towards the mob cap of a player. */
    private static final int DEFAULT_RADIUS = 128;
    private static final int MAX_RADIUS = 512;

    @Override
    public String getCommandName() {
        return "easytweaks";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getCommandUsage(ICommandSender sender) {
        return "commands.easytweaks.debug.usage";
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args) {
        String action = args.length == 0 ? "status" : args[0];
        switch (action) {
            case "status" -> showStatus(sender);
            case "tickspeed" -> {
                if (args.length != 2) throw new WrongUsageException(getCommandUsage(sender));
                DebugSpeed.setBlocks(parseIntBounded(sender, args[1], 1, DebugSpeed.MAX_FACTOR));
                func_152373_a(sender, this, "commands.easytweaks.debug.tickspeed", DebugSpeed.getBlocks());
            }
            case "spawnspeed" -> {
                if (args.length != 2) throw new WrongUsageException(getCommandUsage(sender));
                DebugSpeed.setSpawns(parseIntBounded(sender, args[1], 1, DebugSpeed.MAX_FACTOR));
                func_152373_a(sender, this, "commands.easytweaks.debug.spawnspeed", DebugSpeed.getSpawns());
            }
            case "clearmobs" -> clearMobs(sender, args);
            default -> throw new WrongUsageException(getCommandUsage(sender));
        }
    }

    private static void showStatus(ICommandSender sender) {
        sender.addChatMessage(
            new ChatComponentTranslation(
                "commands.easytweaks.debug.status",
                DebugSpeed.getBlocks(),
                DebugSpeed.getSpawns(),
                DebugSpeed.getDonePercent()));
    }

    private void clearMobs(ICommandSender sender, String[] args) {
        boolean all = args.length > 1 && args[args.length - 1].equals("all");
        int numbers = args.length - 1 - (all ? 1 : 0);
        if (numbers > 1) throw new WrongUsageException(getCommandUsage(sender));
        int radius = numbers == 0 ? DEFAULT_RADIUS : parseIntBounded(sender, args[1], 1, MAX_RADIUS);
        EntityPlayerMP player = getCommandSenderAsPlayer(sender);

        int removed = 0;
        int kept = 0;
        for (Object entity : new ArrayList<Object>(player.worldObj.loadedEntityList)) {
            if (!(entity instanceof EntityLiving mob) || mob.isDead) continue;
            double dx = mob.posX - player.posX;
            double dz = mob.posZ - player.posZ;
            if (dx * dx + dz * dz > (double) radius * radius) continue;
            if (!all && isValuable(mob)) {
                kept++;
                continue;
            }
            mob.setDead();
            removed++;
        }
        func_152373_a(sender, this, "commands.easytweaks.debug.clearmobs", removed, radius, kept);
    }

    /** Villagers, bosses, pets, mounts and named mobs. Hostile mobs stay only when a player has named them. */
    private static boolean isValuable(EntityLiving mob) {
        if (mob instanceof INpc || mob instanceof IBossDisplayData || mob.getLeashed()) return true;
        if (mob instanceof EntityTameable pet && pet.isTamed() || mob instanceof EntityHorse horse && horse.isTame()) {
            return true;
        }
        // A mob that has picked up an item never despawns either, but nobody misses it.
        return mob.isNoDespawnRequired() && (!(mob instanceof IMob) || mob.hasCustomNameTag());
    }

    @Override
    @SuppressWarnings({ "rawtypes", "unchecked" })
    public List addTabCompletionOptions(ICommandSender sender, String[] args) {
        if (args.length == 1) {
            return getListOfStringsMatchingLastWord(args, "status", "tickspeed", "spawnspeed", "clearmobs");
        }
        if (args[0].equals("clearmobs")) return getListOfStringsMatchingLastWord(args, "32", "64", "128", "all");
        return args.length == 2 && !args[0].equals("status")
            ? getListOfStringsMatchingLastWord(args, "1", "10", "50", "100")
            : null;
    }
}
