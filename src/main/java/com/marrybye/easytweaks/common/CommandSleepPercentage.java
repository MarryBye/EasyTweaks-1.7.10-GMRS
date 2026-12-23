package com.marrybye.easytweaks.common;

import java.util.List;

import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

/** {@code /sleeppercentage [percent]}: shows or sets the share of players who have to sleep to skip the night. */
public class CommandSleepPercentage extends CommandBase {

    @Override
    public String getCommandName() {
        return "sleeppercentage";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getCommandUsage(ICommandSender sender) {
        return "commands.easytweaks.sleeppercentage.usage";
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args) {
        // All dimensions share the game rules of the overworld.
        World overworld = MinecraftServer.getServer()
            .worldServerForDimension(0);
        if (args.length == 0) {
            sender.addChatMessage(
                new ChatComponentTranslation(
                    "commands.easytweaks.sleeppercentage.query",
                    SleepPercentage.get(overworld)));
            return;
        }
        if (args.length != 1) throw new WrongUsageException(getCommandUsage(sender));

        int percentage = parseIntWithMin(sender, args[0], 0);
        overworld.getGameRules()
            .setOrCreateGameRule(SleepPercentage.RULE, String.valueOf(percentage));
        // Players who are already in bed may be enough now.
        for (WorldServer world : MinecraftServer.getServer().worldServers) {
            world.updateAllPlayersSleepingFlag();
        }
        func_152373_a(sender, this, "commands.easytweaks.sleeppercentage.success", percentage);
    }

    @Override
    @SuppressWarnings("rawtypes")
    public List addTabCompletionOptions(ICommandSender sender, String[] args) {
        return args.length == 1 ? getListOfStringsMatchingLastWord(args, "0", "50", "100") : null;
    }
}
