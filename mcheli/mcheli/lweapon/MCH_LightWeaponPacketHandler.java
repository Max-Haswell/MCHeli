//Deobfuscated with https://github.com/SimplyProgrammer/Minecraft-Deobfuscator3000 using mappings "D:\mcp_stable-12-1.7.10"!

//Decompiled by Procyon!

package mcheli.lweapon;

import net.minecraft.entity.player.*;
import com.google.common.io.*;
import net.minecraft.potion.*;
import mcheli.*;
import net.minecraft.util.*;
import mcheli.wrapper.*;
import net.minecraft.item.*;
import mcheli.weapon.*;
import net.minecraft.entity.*;
import java.util.*;

public class MCH_LightWeaponPacketHandler
{
    private static final long LOCK_STATE_TIMEOUT_MS = 10000L;
    private static final long LOCK_FIRE_MAX_AGE_MS = 1000L;
    private static final long LIGHT_WEAPON_RELOAD_TICKS = 40L;
    private static final int MAX_LOCK_STATES = 64;
    private static final int MAX_RELOAD_STATES = 256;
    private static final double DEFAULT_LOCK_RANGE = MCH_Config.DEFAULT_STINGER_LOCK_RANGE;
    private static final Map<String, LightWeaponLock> lightWeaponLocks = new HashMap<String, LightWeaponLock>();
    private static final Map<String, Long> lightWeaponReloadReady = new HashMap<String, Long>();

    /** Server-side state.  A client packet can request a shot, but cannot create
     * or advance this state: it is advanced by EntityPlayer's item-use ticks. */
    private static final class LightWeaponLock
    {
        private final String weaponName;
        private final MCH_WeaponBase weapon;
        private long lastSeen;

        private LightWeaponLock(final String weaponName, final MCH_WeaponBase weapon, final long now) {
            this.weaponName = weaponName;
            this.weapon = weapon;
            this.lastSeen = now;
        }
    }

    public static void onPacket_PlayerControl(final EntityPlayer player, final ByteArrayDataInput data) {
        if (player == null || player.worldObj == null || player.worldObj.isRemote || player.isDead) {
            return;
        }
        final MCH_PacketLightWeaponPlayerControl pc = new MCH_PacketLightWeaponPlayerControl();
        pc.readData(data);
        if (!pc.valid || pc.camMode < 0 || pc.camMode > 2 || pc.cmpReload < 0 || pc.cmpReload > 1) {
            return;
        }
        if (pc.camMode == 1) {
            player.removePotionEffect(Potion.nightVision.getId());
        }
        final ItemStack is = player.getHeldItem();
        if (is == null) {
            clearLock(player);
            return;
        }
        if (!(is.getItem() instanceof MCH_ItemLightWeaponBase)) {
            clearLock(player);
            return;
        }
        final MCH_ItemLightWeaponBase lweapon = (MCH_ItemLightWeaponBase)is.getItem();
        if (pc.camMode == 2 && MCH_ItemLightWeaponBase.isHeld(player)
                && MCH_ItemLightWeaponBase.getItemUseDuration(player, is) > 60) {
            // Match the client's camera-mode gate.  A raw packet must not be
            // able to grant night vision immediately after starting to use the
            // weapon or keep refreshing it without the normal hold time.
            player.addPotionEffect(new PotionEffect(Potion.nightVision.getId(), 255, 0, false));
        }
        if (pc.camMode > 0) {
            MCH_Lib.DbgLog(false, "MCH_LightWeaponPacketHandler NV=%s", (pc.camMode == 2) ? "ON" : "OFF");
        }
        if (!isLightWeaponInUse(player, is)) {
            clearLock(player);
        }
        if (pc.useWeapon && is.getMetadata() < is.getMaxDurability()) {
            // The client only locks while the item is being used.  Do not allow
            // a raw packet to fire without that server-side item state.
            if (MCH_ItemLightWeaponBase.getItemUseDuration(player, is) <= 10) {
                return;
            }
            final String name = MCH_ItemLightWeaponBase.getName(player.getHeldItem());
            final MCH_WeaponBase w = MCH_WeaponCreator.createWeapon(player.worldObj, name, Vec3.createVectorHelper(0.0, 0.0, 0.0), 0.0f, 0.0f, null, false);
            if (w == null) {
                // The client asked to fire a light weapon whose table entry is
                // missing; without this check the server crashed on w.shot().
                return;
            }
            final int modeCount = Math.max(1, w.numMode);
            if (pc.useWeaponOption2 < 0 || pc.useWeaponOption2 >= modeCount
                    || !isValidWeaponMode(player, w, pc.useWeaponOption2, pc.useWeaponOption1)
                    || !hasCompletedLock(player, w, pc.useWeaponOption1)) {
                return;
            }
            // The light-weapon mode is a per-shot choice (unlike an aircraft
            // weapon, it has no persistent server mode switch).  Validate it
            // above, then keep the transient weapon consistent with the shot.
            w.setCurrentMode(pc.useWeaponOption2);
            final MCH_WeaponParam prm = new MCH_WeaponParam();
            prm.entity = (Entity)player;
            prm.user = (Entity)player;
            // Never trust a client-supplied projectile origin.
            prm.setPosAndRot(player.posX, player.posY + player.getEyeHeight(), player.posZ, player.rotationYaw, player.rotationPitch);
            prm.option1 = pc.useWeaponOption1;
            prm.option2 = pc.useWeaponOption2;
            if (!w.shot(prm)) {
                return;
            }
            clearLock(player);
            if (!player.capabilities.isCreativeMode && is.getMaxDurability() == 1) {
                final ItemStack itemStack = is;
                --itemStack.stackSize;
            }
            if (is.getMaxDurability() > 1) {
                is.setMetadata(is.getMaxDurability());
                recordLightWeaponReload(player);
            }
        }
        else if (pc.cmpReload > 0 && is.getMetadata() >= is.getMaxDurability()
                && MCH_ItemLightWeaponBase.getItemUseDuration(player, is) <= 0
                && W_EntityPlayer.hasItem(player, (Item)lweapon.bullet)
                && tryAcquireLightWeaponReload(player)) {
            if (!player.capabilities.isCreativeMode
                    && !W_EntityPlayer.consumeInventoryItem(player, (Item)lweapon.bullet)) {
                return;
            }
            is.setMetadata(0);
            clearLightWeaponReload(player);
            clearLock(player);
        }
    }

    /** Called by MCH_ItemLightWeaponBase while the server is using the item.
     * This is the only path which advances a light-weapon lock. */
    public static void onUsingTick(final EntityPlayer player, final ItemStack is, final int count) {
        if (player == null || player.worldObj == null || player.worldObj.isRemote || player.isDead) {
            return;
        }
        if (!isLightWeaponInUse(player, is)) {
            clearLock(player);
            return;
        }
        final String key = getLockKey(player);
        if (key == null) {
            return;
        }
        final String name = MCH_ItemLightWeaponBase.getName(is);
        final long now = System.currentTimeMillis();
        synchronized (lightWeaponLocks) {
            cleanupLocks(now);
            LightWeaponLock state = lightWeaponLocks.get(key);
            if (state == null || !state.weaponName.equals(name) || state.weapon.worldObj != player.worldObj) {
                state = createLock(player, name, now);
                if (state == null) {
                    lightWeaponLocks.remove(key);
                    return;
                }
                if (lightWeaponLocks.size() >= MAX_LOCK_STATES) {
                    String oldestKey = null;
                    long oldest = Long.MAX_VALUE;
                    for (final Map.Entry<String, LightWeaponLock> entry : lightWeaponLocks.entrySet()) {
                        if (entry.getValue().lastSeen < oldest) {
                            oldest = entry.getValue().lastSeen;
                            oldestKey = entry.getKey();
                        }
                    }
                    if (oldestKey != null) {
                        lightWeaponLocks.remove(oldestKey);
                    }
                }
                lightWeaponLocks.put(key, state);
            }
            state.lastSeen = now;
            final MCH_WeaponGuidanceSystem guidance = state.weapon.getGuidanceSystem();
            if (guidance == null) {
                lightWeaponLocks.remove(key);
                return;
            }
            // MCH_WeaponGuidanceSystem performs its normal range, angle,
            // visibility and target-selection checks on the server as well.
            guidance.lock((Entity)player);
        }
    }

    /** A stopped item-use sequence must not leave a usable lock behind. */
    public static void onPlayerStoppedUsing(final EntityPlayer player) {
        if (player != null && !player.worldObj.isRemote) {
            clearLock(player);
        }
    }

    private static LightWeaponLock createLock(final EntityPlayer player, final String name, final long now) {
        try {
            final MCH_WeaponBase weapon = MCH_WeaponCreator.createWeapon(player.worldObj, name,
                    Vec3.createVectorHelper(0.0, 0.0, 0.0), 0.0f, 0.0f, null, false);
            if (!(weapon instanceof MCH_WeaponEntitySeeker) || weapon.getInfo() == null) {
                return null;
            }
            final MCH_WeaponGuidanceSystem guidance = ((MCH_WeaponEntitySeeker)weapon).guidanceSystem;
            if (guidance == null) {
                return null;
            }
            guidance.setWorld(player.worldObj);
            // Keep the weapon's own lock flags and lock time.  The client
            // replaces its initial guidance object with this weapon's object;
            // only the server-provided range is overridden there.
            guidance.lockRange = getConfiguredLockRange();
            return new LightWeaponLock(name, weapon, now);
        }
        catch (RuntimeException ex) {
            return null;
        }
    }

    private static double getConfiguredLockRange() {
        double range = DEFAULT_LOCK_RANGE;
        if (MCH_Config.StingerLockRange != null) {
            range = MCH_Config.StingerLockRange.prmDouble;
        }
        if (Double.isNaN(range) || Double.isInfinite(range) || range <= 0.0) {
            return DEFAULT_LOCK_RANGE;
        }
        return range;
    }

    private static boolean isLightWeaponInUse(final EntityPlayer player, final ItemStack is) {
        return is != null && is.getItem() instanceof MCH_ItemLightWeaponBase
                && is.getMetadata() < is.getMaxDurability()
                && MCH_ItemLightWeaponBase.getItemUseDuration(player, is) > 10;
    }

    private static String getLockKey(final EntityPlayer player) {
        return player == null || player.getUniqueID() == null ? null : player.getUniqueID().toString();
    }

    private static String getReloadKey(final EntityPlayer player) {
        if (player == null || player.worldObj == null) {
            return null;
        }
        final String key = getLockKey(player);
        return key == null ? null : key + ":" + player.dimension + ":"
                + System.identityHashCode(player.worldObj);
    }

    private static void recordLightWeaponReload(final EntityPlayer player) {
        final String key = getReloadKey(player);
        if (key == null || player.worldObj == null) {
            return;
        }
        final long ready = player.worldObj.getTotalWorldTime() + LIGHT_WEAPON_RELOAD_TICKS;
        synchronized (lightWeaponReloadReady) {
            cleanupLightWeaponReloads(player.worldObj.getTotalWorldTime());
            final Long previous = lightWeaponReloadReady.get(key);
            if (previous == null || ready > previous.longValue()) {
                if (lightWeaponReloadReady.size() >= MAX_RELOAD_STATES && previous == null) {
                    removeOldestLightWeaponReload();
                }
                lightWeaponReloadReady.put(key, Long.valueOf(ready));
            }
        }
    }

    /** Returns true only after the server has observed the full reload delay. */
    private static boolean tryAcquireLightWeaponReload(final EntityPlayer player) {
        final String key = getReloadKey(player);
        if (key == null || player.worldObj == null) {
            return false;
        }
        final long now = player.worldObj.getTotalWorldTime();
        synchronized (lightWeaponReloadReady) {
            cleanupLightWeaponReloads(now);
            final Long ready = lightWeaponReloadReady.get(key);
            if (ready == null) {
                // Items loaded from an older save have no in-memory timestamp.
                // Start a fresh delay instead of trusting the item metadata.
                if (lightWeaponReloadReady.size() >= MAX_RELOAD_STATES) {
                    removeOldestLightWeaponReload();
                }
                lightWeaponReloadReady.put(key, Long.valueOf(now + LIGHT_WEAPON_RELOAD_TICKS));
                return false;
            }
            return now >= ready.longValue();
        }
    }

    private static void clearLightWeaponReload(final EntityPlayer player) {
        final String key = getReloadKey(player);
        if (key != null) {
            synchronized (lightWeaponReloadReady) {
                lightWeaponReloadReady.remove(key);
            }
        }
    }

    private static void cleanupLightWeaponReloads(final long now) {
        final Iterator<Map.Entry<String, Long>> iterator = lightWeaponReloadReady.entrySet().iterator();
        while (iterator.hasNext()) {
            final long ready = iterator.next().getValue().longValue();
            if (now >= ready && now - ready > 1200L) {
                iterator.remove();
            }
        }
    }

    private static void removeOldestLightWeaponReload() {
        String oldestKey = null;
        long oldest = Long.MAX_VALUE;
        for (final Map.Entry<String, Long> entry : lightWeaponReloadReady.entrySet()) {
            if (entry.getValue().longValue() < oldest) {
                oldest = entry.getValue().longValue();
                oldestKey = entry.getKey();
            }
        }
        if (oldestKey != null) {
            lightWeaponReloadReady.remove(oldestKey);
        }
    }

    private static void clearLock(final EntityPlayer player) {
        final String key = getLockKey(player);
        if (key != null) {
            synchronized (lightWeaponLocks) {
                lightWeaponLocks.remove(key);
            }
        }
    }

    private static void cleanupLocks(final long now) {
        final Iterator<Map.Entry<String, LightWeaponLock>> iterator = lightWeaponLocks.entrySet().iterator();
        while (iterator.hasNext()) {
            if (now - iterator.next().getValue().lastSeen > LOCK_STATE_TIMEOUT_MS) {
                iterator.remove();
            }
        }
    }

    /** Validates the per-shot mode without trusting a client-supplied mode
     * for a restricted firing envelope.  Javelin's top-attack mode has the
     * same minimum horizontal distance as the client-side check. */
    private static boolean isValidWeaponMode(final EntityPlayer player, final MCH_WeaponBase weapon,
            final int mode, final int targetId) {
        if (player == null || weapon == null || mode < 0 || mode >= Math.max(1, weapon.numMode)) {
            return false;
        }
        if (weapon instanceof MCH_WeaponATMissile && mode > 0) {
            final Entity target = player.worldObj.getEntityByID(targetId);
            if (target == null || target.isDead) {
                return false;
            }
            final double dx = target.posX - player.posX;
            final double dz = target.posZ - player.posZ;
            return dx * dx + dz * dz >= 40.0 * 40.0;
        }
        return true;
    }

    /**
     * Checks the server-side light-weapon lock without trusting a packet's
     * target id.  This is used to authorize lock-alert notifications.
     */
    public static boolean hasActiveLock(final EntityPlayer player, final Entity target) {
        if (player == null || target == null || player.worldObj != target.worldObj
                || player.isDead || target.isDead || !isLightWeaponInUse(player, player.getHeldItem())) {
            return false;
        }
        final String key = getLockKey(player);
        if (key == null) {
            return false;
        }
        final long now = System.currentTimeMillis();
        synchronized (lightWeaponLocks) {
            cleanupLocks(now);
            final LightWeaponLock state = lightWeaponLocks.get(key);
            if (state == null || state.weapon.worldObj != player.worldObj
                    || now < state.lastSeen || now - state.lastSeen > LOCK_FIRE_MAX_AGE_MS) {
                return false;
            }
            final MCH_WeaponGuidanceSystem guidance = state.weapon.getGuidanceSystem();
            return guidance != null && guidance.getLockCount() > 0
                    && guidance.isLockOwnedBy(player) && guidance.getTargetEntity() == target;
        }
    }

    private static boolean hasCompletedLock(final EntityPlayer player, final MCH_WeaponBase weapon, final int targetId) {
        if (weapon == null || targetId < 0) {
            return false;
        }
        final String key = getLockKey(player);
        if (key == null) {
            return false;
        }
        final long now = System.currentTimeMillis();
        synchronized (lightWeaponLocks) {
            cleanupLocks(now);
            final LightWeaponLock state = lightWeaponLocks.get(key);
            if (state == null || !state.weaponName.equals(weapon.name)
                    || state.weapon.worldObj != player.worldObj || now - state.lastSeen > LOCK_FIRE_MAX_AGE_MS) {
                lightWeaponLocks.remove(key);
                return false;
            }
            final MCH_WeaponGuidanceSystem guidance = state.weapon.getGuidanceSystem();
            if (guidance == null || !guidance.isLockComplete() || !guidance.isLockOwnedBy(player)) {
                lightWeaponLocks.remove(key);
                return false;
            }
            final Entity lockedTarget = guidance.getTargetEntity();
            // Both the current target and the target used to complete the lock
            // must be the same server entity as the requested shot target.
            if (lockedTarget == null || lockedTarget != guidance.lastLockEntity
                    || lockedTarget.getEntityId() != targetId || !isValidTarget(player, guidance, targetId)) {
                lightWeaponLocks.remove(key);
                return false;
            }
            return true;
        }
    }

    private static boolean isValidTarget(final EntityPlayer player, final MCH_WeaponGuidanceSystem guidance, final int targetId) {
        if (guidance == null) {
            return false;
        }
        final Entity target = player.worldObj.getEntityByID(targetId);
        if (target == null || target.isDead || target == player) {
            return false;
        }
        if (!guidance.canLockEntity(target)) {
            return false;
        }
        final Entity locker = guidance.getLockEntity((Entity)player);
        if (locker == null || locker.isDead || locker == target) {
            return false;
        }
        final double range = guidance.getEffectiveLockRange(target);
        if (range <= 0.0 || Double.isNaN(range) || Double.isInfinite(range)
                || target.getDistanceSqToEntity(locker) > range * range) {
            return false;
        }
        if (!MCH_WeaponGuidanceSystem.inLockRange(locker, player.rotationYaw, player.rotationPitch, target, guidance.lockAngle)) {
            return false;
        }
        // Use the same origin and target point as the guidance system's client
        // lock calculation, so the server does not reject a valid client lock.
        final Vec3 from = Vec3.createVectorHelper(locker.posX, locker.posY, locker.posZ);
        final Vec3 to = Vec3.createVectorHelper(target.posX, target.posY + target.height / 2.0, target.posZ);
        final MovingObjectPosition hit = W_WorldFunc.clip(player.worldObj, from, to, false, true, false);
        return hit == null || hit.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK;
    }
}
