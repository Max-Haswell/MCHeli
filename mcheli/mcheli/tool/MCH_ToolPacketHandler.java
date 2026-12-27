//Deobfuscated with https://github.com/SimplyProgrammer/Minecraft-Deobfuscator3000 using mappings "D:\mcp_stable-12-1.7.10"!

//Decompiled by Procyon!

package mcheli.tool;

import net.minecraft.entity.player.*;
import com.google.common.io.*;
import mcheli.tool.rangefinder.*;
import mcheli.multiplay.*;
import mcheli.wrapper.*;
import mcheli.*;
import net.minecraft.entity.*;
import net.minecraft.item.*;
import mcheli.aircraft.*;
import java.util.*;

public class MCH_ToolPacketHandler
{
    private static final long RANGE_FINDER_COOLDOWN_TICKS = 60L;
    private static final int MAX_COOLDOWN_ENTRIES = 256;
    private static final Map<String, Long> rangeFinderCooldowns = new HashMap<String, Long>();
    public static void onPacket_IndSpotEntity(final EntityPlayer player, final ByteArrayDataInput data) {
        if (player == null || player.worldObj == null || player.worldObj.isRemote || player.isDead) {
            return;
        }
        final MCH_PacketIndSpotEntity pc = new MCH_PacketIndSpotEntity();
        pc.readData(data);
        if (!pc.valid) {
            return;
        }
        // The range finder has three server-visible modes: mark a point (0),
        // spot mobs/monsters (3), or spot players/vehicles/aircraft (60).
        // Reject arbitrary masks instead of letting them enable every type.
        if (pc.targetFilter != 0 && pc.targetFilter != 3 && pc.targetFilter != 60) {
            return;
        }
        final ItemStack itemStack = player.getHeldItem();
        if (!MCH_ItemRangeFinder.canUse(player) || itemStack == null
                || player.getCurrentEquippedItem() != itemStack
                || MCH_ItemRangeFinder.getItemUseDuration(player, itemStack) <= 8
                || !tryAcquireRangeFinderCooldown(player)) {
            return;
        }
        if (itemStack.getItem() instanceof MCH_ItemRangeFinder) {
            if (pc.targetFilter == 0) {
                if (MCH_Multiplay.markPoint(player, player.posX, player.posY + player.getEyeHeight(), player.posZ)) {
                    W_WorldFunc.MOD_playSoundAtEntity((Entity)player, "pi", 1.0f, 1.0f);
                }
                else {
                    W_WorldFunc.MOD_playSoundAtEntity((Entity)player, "ng", 1.0f, 1.0f);
                }
            }
            else if (itemStack.getMetadata() < itemStack.getMaxDurability()) {
                final MCH_Config config = MCH_MOD.config;
                if (MCH_Config.RangeFinderConsume.prmBool) {
                    itemStack.damageItem(1, (EntityLivingBase)player);
                }
                int prmInt;
                if ((pc.targetFilter & 0xFC) == 0x0) {
                    prmInt = 60;
                }
                else {
                    final MCH_Config config2 = MCH_MOD.config;
                    prmInt = MCH_Config.RangeFinderSpotTime.prmInt;
                }
                final int time = prmInt;
                final MCH_EntityAircraft mch_EntityAircraft = null;
                final double posX = player.posX;
                final double n = player.posY + player.getEyeHeight();
                final double posZ = player.posZ;
                final int targetFilter = pc.targetFilter;
                final MCH_Config config3 = MCH_MOD.config;
                if (MCH_Multiplay.spotEntity((EntityLivingBase)player, mch_EntityAircraft, posX, n, posZ, targetFilter, (float)MCH_Config.RangeFinderSpotDist.prmInt, time, 20.0f)) {
                    W_WorldFunc.MOD_playSoundAtEntity((Entity)player, "pi", 1.0f, 1.0f);
                }
                else {
                    W_WorldFunc.MOD_playSoundAtEntity((Entity)player, "ng", 1.0f, 1.0f);
                }
            }
        }
    }

    /** Atomically checks and records the server-side rangefinder cooldown. */
    private static boolean tryAcquireRangeFinderCooldown(final EntityPlayer player) {
        if (player == null || player.worldObj == null || player.getUniqueID() == null) {
            return false;
        }
        final String key = player.getUniqueID().toString() + ":" + player.dimension;
        final long now = player.worldObj.getTotalWorldTime();
        synchronized (rangeFinderCooldowns) {
            cleanupRangeFinderCooldowns(now);
            final Long previous = rangeFinderCooldowns.get(key);
            if (previous != null) {
                final long elapsed = now - previous.longValue();
                if (elapsed < 0L || elapsed < RANGE_FINDER_COOLDOWN_TICKS) {
                    return false;
                }
            }
            if (rangeFinderCooldowns.size() >= MAX_COOLDOWN_ENTRIES) {
                removeOldestRangeFinderCooldown();
            }
            rangeFinderCooldowns.put(key, Long.valueOf(now));
            return true;
        }
    }

    private static void cleanupRangeFinderCooldowns(final long now) {
        final Iterator<Map.Entry<String, Long>> iterator = rangeFinderCooldowns.entrySet().iterator();
        while (iterator.hasNext()) {
            final long last = iterator.next().getValue().longValue();
            if (now < last || now - last > 1200L) {
                iterator.remove();
            }
        }
    }

    private static void removeOldestRangeFinderCooldown() {
        String oldestKey = null;
        long oldest = Long.MAX_VALUE;
        for (final Map.Entry<String, Long> entry : rangeFinderCooldowns.entrySet()) {
            if (entry.getValue().longValue() < oldest) {
                oldest = entry.getValue().longValue();
                oldestKey = entry.getKey();
            }
        }
        if (oldestKey != null) {
            rangeFinderCooldowns.remove(oldestKey);
        }
    }
}
