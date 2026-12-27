//Deobfuscated with https://github.com/SimplyProgrammer/Minecraft-Deobfuscator3000 using mappings "D:\mcp_stable-12-1.7.10"!

//Decompiled by Procyon!

package mcheli.aircraft;

import net.minecraft.server.*;
import net.minecraft.command.*;
import net.minecraft.util.*;
import net.minecraft.world.*;
import net.minecraft.entity.player.*;

/**
 * Compatibility holder for the old aircraft command hook.
 *
 * The old implementation used a sender whose permission check was hard-coded
 * to true.  That allowed an aircraft string to run administrative commands
 * without any player permissions.  Commands are now executed as the
 * authenticated player who saved them, so CommandManager applies that
 * player's normal permissions.
 */
public class MCH_DummyCommandSender implements ICommandSender
{
    public static MCH_DummyCommandSender instance;

    public static void execCommand(final String command, final EntityPlayer player) {
        if (command == null || !(player instanceof EntityPlayerMP) || player.isDead
                || player.worldObj == null || player.worldObj.isRemote) {
            return;
        }
        // CommandHandler checks the command's own permission requirement and
        // Forge's CommandEvent hooks using this player as the sender.
        final MinecraftServer server = MinecraftServer.getServer();
        if (server != null) {
            server.getCommandManager().executeCommand((ICommandSender)player, command);
        }
    }

    /** @deprecated Use the player-based overload; this entry point cannot authenticate a sender. */
    @Deprecated
    public static void execCommand(final String command) {
        // Keep the old binary entry point fail-closed for external callers.
    }

    public String getCommandSenderName() {
        return "";
    }

    public IChatComponent getFormattedCommandSenderName() {
        return null;
    }

    public void addChatMessage(final IChatComponent message) {
    }

    public boolean canCommandSenderUseCommand(final int permissionLevel, final String command) {
        // Fail closed if another caller uses the compatibility sender directly.
        return false;
    }

    public ChunkCoordinates getCommandSenderPosition() {
        return null;
    }

    public World getEntityWorld() {
        return null;
    }

    static {
        MCH_DummyCommandSender.instance = new MCH_DummyCommandSender();
    }
}
