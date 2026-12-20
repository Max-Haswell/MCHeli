//Deobfuscated with https://github.com/SimplyProgrammer/Minecraft-Deobfuscator3000 using mappings "D:\mcp_stable-12-1.7.10"!

//Decompiled by Procyon!

package mcheli;

import cpw.mods.fml.relauncher.*;
import java.io.*;
import java.net.*;
import java.util.regex.*;
import net.minecraft.util.*;
import net.minecraft.event.*;

/**
 * Checks the project's public release feed for a version newer than the one
 * that is currently running and tells the player about it in chat, with a
 * clickable link to the download page.
 *
 * The mod ships as a jar from GitHub Releases, so the release list is the
 * authoritative place to look: it is a fixed, public URL that survives mod
 * updates and needs no extra server-side component.
 *
 * The check runs on its own daemon thread, so it never blocks the game, and it
 * is completely silent when offline or when the request fails - a mod must not
 * break or spam the game just because GitHub is unreachable.
 */
// The class itself is server-safe: only the client-only methods below carry
// @SideOnly(Side.CLIENT), so FMLServerStartedEvent can start the lookup on a
// dedicated server (the result is logged there; chat stays client-side).
public class MCH_UpdateChecker
{
    /** Where releases are downloaded from (shown to the player). */
    public static final String DOWNLOAD_URL = "https://github.com/Max-Haswell/MCHeli/releases";
    /** Machine readable feed of the same releases. */
    private static final String API_URL = "https://api.github.com/repos/Max-Haswell/MCHeli/releases/latest";
    /** Re-check interval for long sessions, in ticks (~10 minutes). */
    private static final int CHECK_INTERVAL_TICKS = 12000;
    /** A version check must never hold up the game. */
    private static final int TIMEOUT_MS = 8000;

    private static Thread worker;
    private static String latestVersion;
    private static boolean notifying;
    private static int scheduledDelay = 200;
    private static int tickCounter;
    private static boolean checked;

    /**
     * Called from the client tick handler. The lookup runs once the player is
     * in a world (armed by {@link #onPlayerJoinedWorld()}), then periodically
     * for long sessions; the chat message appears as soon as the worker
     * finishes instead of waiting for the next slow pass.
     */
    @SideOnly(Side.CLIENT)
    public static void onClientTick() {
        if (++MCH_UpdateChecker.tickCounter >= MCH_UpdateChecker.scheduledDelay) {
            MCH_UpdateChecker.tickCounter = 0;
            MCH_UpdateChecker.scheduledDelay = MCH_UpdateChecker.CHECK_INTERVAL_TICKS;
            if (!MCH_UpdateChecker.checked
                    || (MCH_UpdateChecker.latestVersion != null && !MCH_UpdateChecker.notifying)) {
                // Only re-announce in the same session if the answer changes.
                MCH_UpdateChecker.checkNow();
            }
        }
        MCH_UpdateChecker.showMessageIfNeeded();
    }

    /**
     * Dedicated/internal server finished starting (FMLServerStartedEvent):
     * run the lookup once for the whole session. The result goes to the log;
     * players are told in chat by the client-side check when they join.
     */
    public static void onServerStarted() {
        MCH_UpdateChecker.checkNow();
    }

    /**
     * The local player joined a world (EntityJoinWorldEvent): start the check
     * immediately instead of waiting for the periodic tick, and show the
     * message as soon as the answer arrives (one second later at most).
     */
    public static void onPlayerJoinedWorld() {
        MCH_UpdateChecker.tickCounter = 0;
        MCH_UpdateChecker.scheduledDelay = 20;
        MCH_UpdateChecker.checkNow();
    }

    /**
     * Config-gated entry point shared by the server and the join triggers:
     * players who do not want the mod to talk to GitHub can switch the check
     * off with "EnableUpdateCheck = false" in config/mcheli.cfg.
     */
    private static void checkNow() {
        if (MCH_MOD.config != null && MCH_Config.EnableUpdateCheck != null
                && !MCH_Config.EnableUpdateCheck.prmBool) {
            return;
        }
        MCH_UpdateChecker.startCheck();
    }

    private static void startCheck() {
        if (MCH_UpdateChecker.worker != null && MCH_UpdateChecker.worker.isAlive()) {
            return;
        }
        MCH_UpdateChecker.checked = true;
        final String current = MCH_MOD.VER;
        if (current == null || current.isEmpty()) {
            return;
        }
        MCH_UpdateChecker.worker = new Thread(new Runnable() {
            public void run() {
                try {
                    final String tag = MCH_UpdateChecker.fetchLatestTag();
                    if (tag == null) {
                        return;
                    }
                    final String latest = MCH_UpdateChecker.normalise(tag);
                    if (latest.isEmpty() || !MCH_UpdateChecker.isNewer(latest, MCH_UpdateChecker.normalise(current))) {
                        return;
                    }
                    MCH_UpdateChecker.latestVersion = latest;
                    MCH_Lib.Log("[mcheli] Update available: " + latest + " (running " + current + ")", new Object[0]);
                }
                catch (Throwable t) {
                    // Offline, rate-limited, DNS failure - none of that is the
                    // player's problem, so stay quiet.
                    MCH_Lib.Log("[mcheli] Update check skipped: " + t, new Object[0]);
                }
            }
        }, "MCHeli-UpdateCheck");
        MCH_UpdateChecker.worker.setDaemon(true);
        MCH_UpdateChecker.worker.start();
    }

    private static String fetchLatestTag() {
        HttpURLConnection conn = null;
        BufferedReader reader = null;
        try {
            final URL url = new URL(MCH_UpdateChecker.API_URL);
            conn = (HttpURLConnection)url.openConnection();
            conn.setConnectTimeout(MCH_UpdateChecker.TIMEOUT_MS);
            conn.setReadTimeout(MCH_UpdateChecker.TIMEOUT_MS);
            conn.setRequestProperty("Accept", "application/vnd.github+json");
            conn.setRequestProperty("User-Agent", "MCHeli-UpdateChecker");
            if (conn.getResponseCode() != 200) {
                return null;
            }
            reader = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));
            final StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            // The response is a small JSON document; the tag is the only field
            // that is needed, so it is picked out without a JSON library (the
            // mod has to stay compatible with plain 1.7.10).
            final Matcher m = Pattern.compile("\"tag_name\"\\s*:\\s*\"([^\"]+)\"").matcher(sb.toString());
            return m.find() ? m.group(1) : null;
        }
        catch (Throwable t) {
            return null;
        }
        finally {
            if (reader != null) {
                try {
                    reader.close();
                }
                catch (IOException ignored) {
                }
            }
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    /** "v1.2.3" / "MCHeli-v1.2.3" / "1.2.3" -> "1.2.3". */
    private static String normalise(final String version) {
        String s = version.trim();
        if (s.startsWith("v") || s.startsWith("V")) {
            s = s.substring(1);
        }
        final int dash = s.lastIndexOf('-');
        if (dash >= 0) {
            s = s.substring(dash + 1);
        }
        return s;
    }

    /**
     * Numeric comparison of dotted versions: 1.0.10 is newer than 1.0.9, and
     * 1.1 is newer than 1.0.99.
     */
    private static boolean isNewer(final String a, final String b) {
        if (a.isEmpty()) {
            return false;
        }
        if (b.isEmpty()) {
            return true;
        }
        final String[] pa = a.split("\\.");
        final String[] pb = b.split("\\.");
        final int n = Math.max(pa.length, pb.length);
        for (int i = 0; i < n; ++i) {
            final int x = i < pa.length ? MCH_UpdateChecker.toInt(pa[i]) : 0;
            final int y = i < pb.length ? MCH_UpdateChecker.toInt(pb[i]) : 0;
            if (x != y) {
                return x > y;
            }
        }
        return false;
    }

    private static int toInt(final String s) {
        final StringBuilder digits = new StringBuilder();
        for (int i = 0; i < s.length(); ++i) {
            final char c = s.charAt(i);
            if (c < '0' || c > '9') {
                break;
            }
            digits.append(c);
        }
        if (digits.length() == 0) {
            return 0;
        }
        try {
            return Integer.parseInt(digits.toString());
        }
        catch (NumberFormatException e) {
            return 0;
        }
    }

    @SideOnly(Side.CLIENT)
    private static void showMessageIfNeeded() {
        if (MCH_UpdateChecker.latestVersion == null || MCH_UpdateChecker.notifying) {
            return;
        }
        MCH_UpdateChecker.notifying = true;
        final ChatComponentText head = new ChatComponentText("[MCHeli] Доступна новая версия: ");
        head.getChatStyle().setColor(EnumChatFormatting.GOLD);
        final ChatComponentText version = new ChatComponentText(MCH_UpdateChecker.latestVersion);
        version.getChatStyle().setColor(EnumChatFormatting.YELLOW);
        final ChatComponentText hint = new ChatComponentText(" (у вас " + MCH_MOD.VER + ") — ");
        hint.getChatStyle().setColor(EnumChatFormatting.GRAY);
        final ChatComponentText link = new ChatComponentText("скачать");
        link.getChatStyle().setColor(EnumChatFormatting.AQUA);
        link.getChatStyle().setUnderlined(Boolean.valueOf(true));
        link.getChatStyle().setChatClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL, MCH_UpdateChecker.DOWNLOAD_URL));
        final ChatComponentText tail = new ChatComponentText(" или ");
        tail.getChatStyle().setColor(EnumChatFormatting.GRAY);
        // The bare URL is shown as well, so it can be copied from the log or
        // typed manually when clicking is not possible.
        final ChatComponentText url = new ChatComponentText(MCH_UpdateChecker.DOWNLOAD_URL);
        url.getChatStyle().setColor(EnumChatFormatting.DARK_AQUA);
        url.getChatStyle().setChatClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL, MCH_UpdateChecker.DOWNLOAD_URL));

        final ChatComponentText line = new ChatComponentText("");
        line.appendSibling((IChatComponent)head);
        line.appendSibling((IChatComponent)version);
        line.appendSibling((IChatComponent)hint);
        line.appendSibling((IChatComponent)link);
        line.appendSibling((IChatComponent)tail);
        line.appendSibling((IChatComponent)url);

        final net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getMinecraft();
        if (mc != null && mc.thePlayer != null) {
            mc.thePlayer.addChatMessage((IChatComponent)line);
        }
        MCH_Lib.Log("[mcheli] Update available: " + MCH_UpdateChecker.latestVersion + " -> " + MCH_UpdateChecker.DOWNLOAD_URL, new Object[0]);
    }
}
