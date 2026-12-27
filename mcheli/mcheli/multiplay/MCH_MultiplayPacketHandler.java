//Deobfuscated with https://github.com/SimplyProgrammer/Minecraft-Deobfuscator3000 using mappings "D:\mcp_stable-12-1.7.10"!

//Decompiled by Procyon!

package mcheli.multiplay;

import com.google.common.io.*;
import net.minecraft.server.*;
import mcheli.*;
import net.minecraft.entity.player.*;
import net.minecraft.command.*;
import net.minecraft.command.server.*;
import mcheli.aircraft.*;
import mcheli.command.*;
import java.util.*;
import java.io.*;
import net.minecraft.util.*;
import org.apache.logging.log4j.*;
import java.text.*;
import java.security.*;

public class MCH_MultiplayPacketHandler
{
    private static final Logger logger;
    private static DateFormat dateFormat;
    private static final int MAX_PENDING_SCREENSHOTS = 8;
    private static final long SCREENSHOT_TIMEOUT_MS = 30000L;
    private static final Map<String, ScreenshotTransfer> screenshotTransfers = new HashMap<String, ScreenshotTransfer>();
    // A screenshot upload is authorized by an operator's /mcheli sendss
    // request, not by the target player's own permissions.  The value is the
    // request creation time; entries expire along with incomplete transfers.
    private static final Map<String, Long> screenshotRequests = new HashMap<String, Long>();
    private static final int MAX_PENDING_MOD_LIST_REQUESTS = 8;
    private static final long MOD_LIST_REQUEST_TIMEOUT_MS = 30000L;
    private static final int MAX_MOD_LIST_CHUNKS = 512;
    private static final int MAX_MOD_LIST_CHARS = 1000000;
    private static final Map<Integer, ModListRequest> modListRequests = new HashMap<Integer, ModListRequest>();
    private static final SecureRandom modListRandom = new SecureRandom();

    private static final class ScreenshotTransfer {
        private final byte[] data;
        private final int totalSize;
        private int nextIndex;
        private long lastUpdate;
        private double lastPercent;

        private ScreenshotTransfer(final int totalSize) {
            this.data = new byte[totalSize];
            this.totalSize = totalSize;
            this.nextIndex = 0;
            this.lastUpdate = System.currentTimeMillis();
            this.lastPercent = 0.0;
        }
    }

    private static final class ModListRequest {
        private final EntityPlayer requester;
        private final String targetId;
        private long lastUpdate;
        private int chunks;
        private int chars;
        private boolean started;

        private ModListRequest(final EntityPlayer requester, final EntityPlayer target) {
            this.requester = requester;
            this.targetId = target.getUniqueID().toString();
            this.lastUpdate = System.currentTimeMillis();
        }
    }

    private static String getPlayerKey(final EntityPlayer player) {
        if (player == null || player.getUniqueID() == null) {
            return null;
        }
        return player.getUniqueID().toString();
    }

    private static boolean isOnline(final EntityPlayer player) {
        final String key = getPlayerKey(player);
        final MinecraftServer server = MinecraftServer.getServer();
        if (key == null || server == null) {
            return false;
        }
        for (final Object obj : server.getConfigurationManager().playerEntityList) {
            if (obj instanceof EntityPlayer && key.equals(getPlayerKey((EntityPlayer)obj))) {
                return true;
            }
        }
        return false;
    }

    private static void cleanupModListRequests(final long now) {
        final Iterator<Map.Entry<Integer, ModListRequest>> iterator = modListRequests.entrySet().iterator();
        while (iterator.hasNext()) {
            if (now - iterator.next().getValue().lastUpdate > MOD_LIST_REQUEST_TIMEOUT_MS) {
                iterator.remove();
            }
        }
    }

    public static int createModListRequest(final EntityPlayer requester, final EntityPlayer target) {
        if (target == null || getPlayerKey(target) == null) {
            return -1;
        }
        final long now = System.currentTimeMillis();
        synchronized (modListRequests) {
            cleanupModListRequests(now);
            if (modListRequests.size() >= MAX_PENDING_MOD_LIST_REQUESTS) {
                return -1;
            }
            int id;
            do {
                id = modListRandom.nextInt() & 0x7fffffff;
            } while (id == 0 || modListRequests.containsKey(id));
            modListRequests.put(id, new ModListRequest(requester, target));
            return id;
        }
    }

    /** Called only after the normal /mcheli sendss permission check.  The
     * target is bound to its UUID, and a raw upload cannot choose another
     * player or reuse an expired request.
     */
    public static void requestScreenshot(final EntityPlayer target) {
        final String key = getPlayerKey(target);
        if (key == null) {
            return;
        }
        final long now = System.currentTimeMillis();
        synchronized (screenshotTransfers) {
            cleanupScreenshotRequests(now);
            if (!screenshotRequests.containsKey(key)) {
                screenshotRequests.put(key, Long.valueOf(now));
            }
        }
    }

    private static boolean hasScreenshotRequest(final String playerKey, final long now) {
        final Long created = screenshotRequests.get(playerKey);
        if (created == null || now - created.longValue() > SCREENSHOT_TIMEOUT_MS || now < created.longValue()) {
            screenshotRequests.remove(playerKey);
            return false;
        }
        return true;
    }

    private static void cleanupScreenshotRequests(final long now) {
        final Iterator<Map.Entry<String, Long>> iterator = screenshotRequests.entrySet().iterator();
        while (iterator.hasNext()) {
            final Long created = iterator.next().getValue();
            if (created == null || now - created.longValue() > SCREENSHOT_TIMEOUT_MS || now < created.longValue()) {
                iterator.remove();
            }
        }
    }

    public static void onPacket_Command(final EntityPlayer player, final ByteArrayDataInput data) {
        if (player == null || player.worldObj.isRemote) {
            return;
        }
        final MinecraftServer minecraftServer = MinecraftServer.getServer();
        if (minecraftServer == null) {
            return;
        }
        final MCH_PacketIndMultiplayCommand pc = new MCH_PacketIndMultiplayCommand();
        pc.readData(data);
        if (!pc.valid) {
            return;
        }
        MCH_Lib.DbgLog(false, "MCH_MultiplayPacketHandler.onPacket_Command cmd:%d:%s", new Object[] { pc.CmdID, pc.CmdStr });
        switch (pc.CmdID) {
            case 256: {
                MCH_Multiplay.shuffleTeam(player);
                break;
            }
            case 512: {
                MCH_Multiplay.jumpSpawnPoint(player);
                break;
            }
            case 768: {
                // Execute as the sending player, never as a privileged dummy
                // sender.  CommandManager performs the command's normal
                // permission check before invoking it.
                if (!(player instanceof EntityPlayerMP) || pc.CmdStr == null
                        || pc.CmdStr.trim().length() == 0 || pc.CmdStr.length() > 4096) {
                    break;
                }
                final ICommandManager icommandmanager = minecraftServer.getCommandManager();
                icommandmanager.executeCommand((ICommandSender)player, pc.CmdStr);
                break;
            }
            case 1024: {
                if (new CommandScoreboard().canCommandSenderUseCommand((ICommandSender)player)) {
                    minecraftServer.setAllowPvp(!minecraftServer.isPVPEnabled());
                    MCH_PacketNotifyServerSettings.send((EntityPlayerMP)null);
                    break;
                }
                break;
            }
            case 1280: {
                destoryAllAircraft(player);
                break;
            }
            default: {
                MCH_Lib.DbgLog(false, "MCH_MultiplayPacketHandler.onPacket_Command unknown cmd:%d:%s", new Object[] { pc.CmdID, pc.CmdStr });
                break;
            }
        }
    }

    private static void destoryAllAircraft(final EntityPlayer player) {
        final CommandSummon cmd = new CommandSummon();
        if (cmd.canCommandSenderUseCommand((ICommandSender)player)) {
            for (final Object e : player.worldObj.loadedEntityList) {
                if (e instanceof MCH_EntityAircraft) {
                    ((MCH_EntityAircraft)e).setDead();
                }
            }
        }
    }

    public static void onPacket_NotifySpotedEntity(final EntityPlayer player, final ByteArrayDataInput data) {
        if (player == null || !player.worldObj.isRemote) {
            return;
        }
        final MCH_PacketNotifySpotedEntity pc = new MCH_PacketNotifySpotedEntity();
        pc.readData(data);
        if (!pc.valid) {
            return;
        }
        if (pc.count > 0 && pc.entityId != null) {
            for (int i = 0; i < pc.num && i < pc.entityId.length; ++i) {
                MCH_GuiTargetMarker.addSpotedEntity(pc.entityId[i], pc.count);
            }
        }
    }

    public static void onPacket_NotifyMarkPoint(final EntityPlayer player, final ByteArrayDataInput data) {
        if (player == null || !player.worldObj.isRemote) {
            return;
        }
        final MCH_PacketNotifyMarkPoint pc = new MCH_PacketNotifyMarkPoint();
        pc.readData(data);
        if (!pc.valid) {
            return;
        }
        MCH_GuiTargetMarker.markPoint(pc.px, pc.py, pc.pz);
    }

    public static synchronized void onPacket_LargeData(final EntityPlayer player, final ByteArrayDataInput data) {
        if (player == null || player.worldObj.isRemote) {
            return;
        }
        // Screenshots are requested through the permission-checked /mcheli
        // sendss command.  A raw packet must not bypass that authorization or
        // let any player fill the server disk with uploads.
        if (!MCH_Config.EnableCommand.prmBool) {
            return;
        }
        try {
            if (MinecraftServer.getServer() == null) {
                return;
            }
            final MCH_PacketLargeData pc = new MCH_PacketLargeData();
            pc.readData(data);
            if (!pc.valid || pc.imageDataIndex < 0 || pc.imageDataTotalSize <= 0
                    || pc.imageDataTotalSize > MCH_PacketLargeData.MAX_IMAGE_SIZE
                    || pc.imageDataSize <= 0 || pc.imageDataSize > MCH_PacketLargeData.MAX_CHUNK_SIZE
                    || pc.buf == null || pc.buf.length < pc.imageDataSize
                    || (long)pc.imageDataIndex + pc.imageDataSize > pc.imageDataTotalSize) {
                return;
            }
            final String playerKey = getPlayerKey(player);
            if (playerKey == null) {
                return;
            }
            final long now = System.currentTimeMillis();
            byte[] completedData = null;
            synchronized (screenshotTransfers) {
                final Iterator<Map.Entry<String, ScreenshotTransfer>> iterator = screenshotTransfers.entrySet().iterator();
                while (iterator.hasNext()) {
                    if (now - iterator.next().getValue().lastUpdate > SCREENSHOT_TIMEOUT_MS) {
                        iterator.remove();
                    }
                }
                cleanupScreenshotRequests(now);
                // The first chunk starts a new, explicitly requested upload.
                // Later chunks may only continue that same request.
                if (!hasScreenshotRequest(playerKey, now)) {
                    return;
                }
                if (pc.imageDataIndex != 0 && screenshotTransfers.containsKey(playerKey) == false) {
                    return;
                }

                ScreenshotTransfer transfer = screenshotTransfers.get(playerKey);
                if (pc.imageDataIndex == 0) {
                    if (transfer != null) {
                        LogError("[mcheli]Err1:Saving the %s screen shot to server FAILED!!!", player.getDisplayName());
                    }
                    if (transfer == null && screenshotTransfers.size() >= MAX_PENDING_SCREENSHOTS) {
                        LogError("[mcheli]Too many pending screen shots; rejecting %s", player.getDisplayName());
                        return;
                    }
                    transfer = new ScreenshotTransfer(pc.imageDataTotalSize);
                    screenshotTransfers.put(playerKey, transfer);
                }
                else if (transfer == null || transfer.totalSize != pc.imageDataTotalSize
                        || pc.imageDataIndex != transfer.nextIndex) {
                    // Missing, out-of-order or mismatched chunks invalidate the
                    // whole transfer instead of appending to another upload.
                    screenshotTransfers.remove(playerKey);
                    return;
                }

                if (transfer.totalSize != pc.imageDataTotalSize
                        || pc.imageDataIndex != transfer.nextIndex
                        || (long)pc.imageDataIndex + pc.imageDataSize > transfer.data.length) {
                    screenshotTransfers.remove(playerKey);
                    return;
                }
                System.arraycopy(pc.buf, 0, transfer.data, pc.imageDataIndex, pc.imageDataSize);
                transfer.nextIndex = pc.imageDataIndex + pc.imageDataSize;
                transfer.lastUpdate = now;
                final double dataPercent = transfer.nextIndex / (double)transfer.totalSize * 100.0;
                if (dataPercent - transfer.lastPercent >= 10.0 || transfer.lastPercent == 0.0) {
                    LogInfo("[mcheli]Saving the %s screen shot to server. %.0f%% : %dbyte / %dbyte", player.getDisplayName(), dataPercent, pc.imageDataIndex, pc.imageDataTotalSize);
                    transfer.lastPercent = dataPercent;
                }
                if (transfer.nextIndex == transfer.totalSize) {
                    screenshotTransfers.remove(playerKey);
                    screenshotRequests.remove(playerKey);
                    completedData = transfer.data;
                }
            }
            if (completedData != null) {
                saveScreenshot(player, completedData);
            }
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void saveScreenshot(final EntityPlayer player, final byte[] imageData) throws IOException {
        final String dt = MCH_MultiplayPacketHandler.dateFormat.format(new Date()).toString();
        final File directory = new File("screenshots_op");
        if (!directory.exists() && !directory.mkdir()) {
            throw new IOException("Cannot create screenshots_op");
        }
        String safeName = player.getDisplayName() == null ? "player" : player.getDisplayName().replaceAll("[^A-Za-z0-9_.-]", "_");
        if (safeName.length() == 0 || safeName.equals(".") || safeName.equals("..")) {
            safeName = "player";
        }
        if (safeName.length() > 32) {
            safeName = safeName.substring(0, 32);
        }
        final String playerKey = getPlayerKey(player);
        final String uniqueName = playerKey == null ? "player" : playerKey;
        final File file = new File(directory, safeName + "_" + uniqueName + "_" + dt + ".png");
        // Both components are sanitized above; keep the canonical-path check
        // as a final guard against a future filename change introducing a path.
        if (!file.getCanonicalFile().getParentFile().equals(directory.getCanonicalFile())) {
            throw new IOException("Invalid screenshot path");
        }
        final String path = file.getAbsolutePath();
        LogInfo("[mcheli]Save Screenshot has been completed: %s", path);
        FileOutputStream fos = null;
        DataOutputStream dos = null;
        try {
            fos = new FileOutputStream(file);
            dos = new DataOutputStream(fos);
            dos.write(imageData);
            dos.flush();
        }
        finally {
            if (dos != null) {
                dos.close();
            }
            else if (fos != null) {
                fos.close();
            }
        }
    }

    public static void LogInfo(final String format, final Object... args) {
        MCH_MultiplayPacketHandler.logger.info(String.format(format, args));
    }

    public static void LogError(final String format, final Object... args) {
        MCH_MultiplayPacketHandler.logger.error(String.format(format, args));
    }

    public static void onPacket_IndClient(final EntityPlayer player, final ByteArrayDataInput data) {
        if (player == null || !player.worldObj.isRemote) {
            return;
        }
        final MCH_PacketIndClient pc = new MCH_PacketIndClient();
        pc.readData(data);
        if (!pc.valid) {
            return;
        }
        if (pc.CmdID == 1) {
            MCH_MultiplayClient.startSendImageData();
        }
        else if (pc.CmdID == 2 && pc.CmdStr != null) {
            try {
                MCH_MultiplayClient.sendModsInfo(player.getDisplayName(), player.getFormattedCommandSenderName().getUnformattedText(), Integer.parseInt(pc.CmdStr));
            }
            catch (NumberFormatException e) {
                MCH_Lib.DbgLog(true, "MCH_MultiplayPacketHandler.onPacket_IndClient bad id: %s", new Object[] { pc.CmdStr });
            }
        }
    }

    public static void onPacket_ModList(final EntityPlayer player, final ByteArrayDataInput data) {
        if (player == null) {
            return;
        }
        final MCH_PacketModList pc = new MCH_PacketModList();
        pc.readData(data);
        MCH_Lib.DbgLog(player.worldObj, "MCH_MultiplayPacketHandler.onPacket_ModList : ID=%d, Num=%d", new Object[] { pc.id, pc.num });
        if (!pc.valid || pc.list == null || pc.num < 0 || pc.list.size() != pc.num) {
            return;
        }
        if (player.worldObj.isRemote) {
            if (pc.firstData) {
                MCH_Lib.Log(EnumChatFormatting.RED + "###### " + player.getDisplayName() + " ######", new Object[0]);
            }
            for (final String s : pc.list) {
                MCH_Lib.Log(s, new Object[0]);
                player.addChatMessage((IChatComponent)new ChatComponentText(s));
            }
            return;
        }

        final long now = System.currentTimeMillis();
        final ModListRequest request;
        synchronized (modListRequests) {
            cleanupModListRequests(now);
            request = modListRequests.get(pc.id);
            final String targetId = getPlayerKey(player);
            final boolean finished = pc.num == 0;
            if (request == null || pc.num < 0 || targetId == null || !targetId.equals(request.targetId)
                    || (request.chunks >= MAX_MOD_LIST_CHUNKS && !finished)
                    || (request.started && pc.firstData)
                    || (!request.started && !pc.firstData && pc.num != 0)) {
                return;
            }
            int packetChars = 0;
            for (final String s : pc.list) {
                if (s == null) {
                    return;
                }
                packetChars += s.length();
                if (packetChars > MAX_MOD_LIST_CHARS || request.chars + packetChars > MAX_MOD_LIST_CHARS) {
                    return;
                }
            }
            if (finished && !request.started && !pc.firstData) {
                return;
            }
            if (!finished) {
                request.started = true;
                request.chunks++;
                request.chars += packetChars;
            }
            request.lastUpdate = now;
            if (finished) {
                modListRequests.remove(pc.id);
            }
        }

        if (request.requester != null) {
            if (!isOnline(request.requester)) {
                synchronized (modListRequests) {
                    modListRequests.remove(pc.id);
                }
                return;
            }
            if (request.requester instanceof EntityPlayerMP) {
                MCH_PacketModList.send(request.requester, pc);
            }
        }
        else {
            if (pc.firstData) {
                LogInfo("###### " + player.getDisplayName() + " ######", new Object[0]);
            }
            for (final String s : pc.list) {
                LogInfo(s, new Object[0]);
            }
        }
    }

    static {
        logger = LogManager.getLogger();
        MCH_MultiplayPacketHandler.dateFormat = new SimpleDateFormat("yyyy-MM-dd_HH.mm.ss");
    }
}
