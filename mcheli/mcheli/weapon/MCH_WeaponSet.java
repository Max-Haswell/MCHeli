//Deobfuscated with https://github.com/SimplyProgrammer/Minecraft-Deobfuscator3000 using mappings "D:\mcp_stable-12-1.7.10"!

//Decompiled by Procyon!

package mcheli.weapon;

import java.util.*;
import mcheli.*;
import mcheli.wrapper.*;
import net.minecraft.entity.*;
import mcheli.vehicle.*;
import mcheli.aircraft.*;
import net.minecraft.util.*;
import net.minecraft.entity.player.*;
import mcheli.mob.*;

public class MCH_WeaponSet
{
    private static Random rand;
    private final String name;
    protected MCH_WeaponBase[] weapons;
    private int currentWeaponIndex;
    public float rotationYaw;
    public float rotationPitch;
    public float prevRotationYaw;
    public float prevRotationPitch;
    public float defaultRotationYaw;
    public float rotationTurretYaw;
    public float rotBay;
    public float prevRotBay;
    public Recoil[] recoilBuf;
    protected int numAmmo;
    protected int numRestAllAmmo;
    public int currentHeat;
    public int cooldownSpeed;
    public int countWait;
    public int countReloadWait;
    protected int[] lastUsedCount;
    private static final int WAIT_CLEAR_USED_COUNT = 4;
    public int soundWait;
    private int lastUsedOptionParameter1;
    private int lastUsedOptionParameter2;
    public float rotBarrelSpd;
    public float rotBarrel;
    public float prevRotBarrel;
    
    public MCH_WeaponSet(final MCH_WeaponBase[] weapon) {
        this.lastUsedOptionParameter1 = 0;
        this.lastUsedOptionParameter2 = 0;
        this.name = weapon[0].name;
        this.weapons = weapon;
        this.currentWeaponIndex = 0;
        this.countWait = 0;
        this.countReloadWait = 0;
        this.lastUsedCount = new int[weapon.length];
        this.rotationYaw = 0.0f;
        this.prevRotationYaw = 0.0f;
        this.rotationPitch = 0.0f;
        this.prevRotationPitch = 0.0f;
        this.setAmmoNum(0);
        this.setRestAllAmmoNum(0);
        this.currentHeat = 0;
        this.soundWait = 0;
        this.cooldownSpeed = 1;
        this.rotBarrelSpd = 0.0f;
        this.rotBarrel = 0.0f;
        this.prevRotBarrel = 0.0f;
        this.recoilBuf = new Recoil[weapon.length];
        for (int i = 0; i < this.recoilBuf.length; ++i) {
            this.recoilBuf[i] = new Recoil(weapon[i].getInfo().recoilBufCount, weapon[i].getInfo().recoilBufCountSpeed);
        }
        this.defaultRotationYaw = 0.0f;
    }
    
    public MCH_WeaponSet(final MCH_WeaponBase weapon) {
        this(new MCH_WeaponBase[] { weapon });
    }
    
    public boolean isEqual(final String s) {
        return this.name.equalsIgnoreCase(s);
    }
    
    public int getAmmoNum() {
        return this.numAmmo;
    }
    
    public int getAmmoNumMax() {
        final MCH_WeaponBase w = this.getFirstWeapon();
        return (w != null) ? w.getNumAmmoMax() : 0;
    }
    
    public int getRestAllAmmoNum() {
        return this.numRestAllAmmo;
    }
    
    public int getAllAmmoNum() {
        final MCH_WeaponBase w = this.getFirstWeapon();
        return (w != null) ? w.getAllAmmoNum() : 0;
    }
    
    public void setAmmoNum(final int n) {
        this.numAmmo = n;
    }
    
    public void setRestAllAmmoNum(final int n) {
        final int debugBefore = this.numRestAllAmmo;
        final MCH_WeaponInfo info = this.getInfo();
        if (info == null) {
            this.numRestAllAmmo = n;
            return;
        }
        final int m = info.maxAmmo - this.getAmmoNum();
        this.numRestAllAmmo = ((n <= m) ? n : m);
        MCH_Lib.DbgLog(this.getFirstWeapon().worldObj, "MCH_WeaponSet.setRestAllAmmoNum:%s %d->%d (%d)", new Object[] { this.getName(), debugBefore, this.numRestAllAmmo, n });
    }
    
    public void supplyRestAllAmmo() {
        final MCH_WeaponInfo info = this.getInfo();
        if (info == null) {
            return;
        }
        final int m = info.maxAmmo;
        if (this.getRestAllAmmoNum() + this.getAmmoNum() < m) {
            this.setRestAllAmmoNum(this.getRestAllAmmoNum() + this.getAmmoNum() + info.suppliedNum);
        }
    }
    
    public boolean isInPreparation() {
        return this.countWait < 0 || this.countReloadWait > 0;
    }
    
    public String getName() {
        final MCH_WeaponBase w = this.getCurrentWeapon();
        return (w != null) ? w.getName() : "";
    }
    
    public boolean canUse() {
        return this.countWait == 0;
    }
    
    public boolean isLongDelayWeapon() {
        final MCH_WeaponInfo info = this.getInfo();
        return info != null && info.delay > 4;
    }
    
    public void reload() {
        final MCH_WeaponBase crtWpn = this.getCurrentWeapon();
        if (crtWpn == null) {
            return;
        }
        if (this.getAmmoNumMax() > 0 && this.getAmmoNum() < this.getAmmoNumMax() && crtWpn.getReloadCount() > 0) {
            this.countReloadWait = crtWpn.getReloadCount();
            if (crtWpn.worldObj.isRemote) {
                this.setAmmoNum(0);
            }
            if (!crtWpn.worldObj.isRemote) {
                this.countReloadWait -= 20;
                if (this.countReloadWait <= 0) {
                    this.countReloadWait = 1;
                }
            }
        }
    }
    
    public void reloadMag() {
        final int restAmmo = this.getRestAllAmmoNum();
        int nAmmo = this.getAmmoNumMax() - this.getAmmoNum();
        if (nAmmo > 0) {
            if (nAmmo > restAmmo) {
                nAmmo = restAmmo;
            }
            this.setAmmoNum(this.getAmmoNum() + nAmmo);
            this.setRestAllAmmoNum(this.getRestAllAmmoNum() - nAmmo);
        }
    }
    
    private void refillInfinityAmmo() {
        final MCH_WeaponInfo info = this.getInfo();
        if (info == null) {
            return;
        }
        // InfinityAmmo is a property of the shot, not a permanent property of
        // the vehicle: a creative shooter gets a full magazine and reserve,
        // while a survival shooter continues to spend the stored ammunition.
        this.countReloadWait = 0;
        if (this.getAmmoNumMax() > 0 && this.getAmmoNum() != this.getAmmoNumMax()) {
            this.setAmmoNum(this.getAmmoNumMax());
        }
        final int restNumMax = Math.max(0, info.maxAmmo - this.getAmmoNum());
        if (this.getRestAllAmmoNum() != restNumMax) {
            this.setRestAllAmmoNum(restNumMax);
        }
    }

    public void switchMode() {
        boolean isChanged = false;
        for (final MCH_WeaponBase w : this.weapons) {
            if (w != null) {
                isChanged = (w.switchMode() || isChanged);
            }
        }
        if (isChanged) {
            final int cntSwitch = 15;
            if (this.countWait >= -cntSwitch) {
                if (this.countWait > cntSwitch) {
                    this.countWait = -this.countWait;
                }
                else {
                    this.countWait = -cntSwitch;
                }
            }
            final MCH_WeaponBase cur = this.getCurrentWeapon();
            if (cur != null && cur.worldObj.isRemote) {
                W_McClient.DEF_playSoundFX("random.click", 1.0f, 1.0f);
            }
        }
    }
    
    public void onSwitchWeapon(final boolean isRemote, final boolean infinityAmmo) {
        int cntSwitch = 15;
        if (isRemote) {
            cntSwitch += 10;
        }
        if (this.countWait >= -cntSwitch) {
            if (this.countWait > cntSwitch) {
                this.countWait = -this.countWait;
            }
            else {
                this.countWait = -cntSwitch;
            }
        }
        this.currentWeaponIndex = 0;
        if (infinityAmmo) {
            this.refillInfinityAmmo();
        }
    }
    
    public boolean isUsed(final int index) {
        final MCH_WeaponBase w = this.getFirstWeapon();
        if (w != null && index < this.lastUsedCount.length) {
            final int cnt = this.lastUsedCount[index];
            return (w.interval >= 4 && cnt > w.interval / 2) || cnt >= 4;
        }
        return false;
    }
    
    public void update(final Entity shooter, final boolean isSelected, final boolean isUsed) {
        // getCurrentWeapon() returns null when the set has no weapon at all.
        final MCH_WeaponBase cur = this.getCurrentWeapon();
        if (cur == null || cur.getInfo() == null) {
            return;
        }
        if (this.countReloadWait > 0) {
            --this.countReloadWait;
            if (this.countReloadWait == 0) {
                this.reloadMag();
            }
        }
        for (int i = 0; i < this.lastUsedCount.length; ++i) {
            if (this.lastUsedCount[i] > 0) {
                if (this.lastUsedCount[i] == 4) {
                    if (0 == this.getCurrentWeaponIndex() && this.canUse() && (this.getAmmoNum() > 0 || this.getAllAmmoNum() <= 0)) {
                        final int[] lastUsedCount = this.lastUsedCount;
                        final int n = i;
                        --lastUsedCount[n];
                    }
                }
                else {
                    final int[] lastUsedCount2 = this.lastUsedCount;
                    final int n2 = i;
                    --lastUsedCount2[n2];
                }
            }
        }
        if (this.currentHeat > 0) {
            if (cur.getInfo() != null && this.currentHeat < cur.getInfo().maxHeatCount) {
                ++this.cooldownSpeed;
            }
            this.currentHeat -= this.cooldownSpeed / 20 + 1;
            if (this.currentHeat < 0) {
                this.currentHeat = 0;
            }
        }
        if (this.countWait > 0) {
            --this.countWait;
        }
        if (this.countWait < 0) {
            ++this.countWait;
        }
        this.prevRotationYaw = this.rotationYaw;
        this.prevRotationPitch = this.rotationPitch;
        if (this.weapons != null && this.weapons.length > 0) {
            for (final MCH_WeaponBase w : this.weapons) {
                if (w != null) {
                    w.update(this.countWait);
                }
            }
        }
        if (this.soundWait > 0) {
            --this.soundWait;
        }
        if (isUsed && this.rotBarrelSpd < 75.0f) {
            this.rotBarrelSpd += 25 + MCH_WeaponSet.rand.nextInt(3);
            if (this.rotBarrelSpd > 74.0f) {
                this.rotBarrelSpd = 74.0f;
            }
        }
        this.prevRotBarrel = this.rotBarrel;
        this.rotBarrel += this.rotBarrelSpd;
        if (this.rotBarrel >= 360.0f) {
            this.rotBarrel -= 360.0f;
            this.prevRotBarrel -= 360.0f;
        }
        if (this.rotBarrelSpd > 0.0f) {
            this.rotBarrelSpd -= 1.48f;
            if (this.rotBarrelSpd < 0.0f) {
                this.rotBarrelSpd = 0.0f;
            }
        }
    }
    
    public void updateWeapon(final Entity shooter, final boolean isUsed, final int index) {
        final MCH_WeaponBase crtWpn = this.getWeapon(index);
        if (isUsed && shooter.worldObj.isRemote && crtWpn != null && crtWpn.cartridge != null) {
            final Vec3 v = crtWpn.getShotPos(shooter);
            final float yaw = shooter.rotationYaw;
            final float pitch = shooter.rotationPitch;
            if (!(shooter instanceof MCH_EntityVehicle) || shooter.riddenByEntity != null) {}
            MCH_EntityCartridge.spawnCartridge(shooter.worldObj, crtWpn.cartridge, shooter.posX + v.xCoord, shooter.posY + v.yCoord, shooter.posZ + v.zCoord, shooter.motionX, shooter.motionY, shooter.motionZ, yaw + this.rotationYaw, pitch + this.rotationPitch);
        }
        if (index < this.recoilBuf.length) {
            final Recoil r = this.recoilBuf[index];
            r.prevRecoilBuf = r.recoilBuf;
            if (isUsed && r.recoilBufCount <= 0) {
                r.recoilBufCount = r.recoilBufCountMax;
            }
            if (r.recoilBufCount > 0) {
                if (r.recoilBufCountMax <= 1) {
                    r.recoilBuf = 1.0f;
                }
                else if (r.recoilBufCountMax == 2) {
                    r.recoilBuf = ((r.recoilBufCount == 2) ? 1.0f : 0.6f);
                }
                else {
                    if (r.recoilBufCount > r.recoilBufCountMax / 2) {
                        final Recoil recoil = r;
                        recoil.recoilBufCount -= r.recoilBufCountSpeed;
                    }
                    final float rb = r.recoilBufCount / (float)r.recoilBufCountMax;
                    r.recoilBuf = MathHelper.sin(rb * 3.1415927f);
                }
                final Recoil recoil2 = r;
                --recoil2.recoilBufCount;
            }
            else {
                r.recoilBuf = 0.0f;
            }
        }
    }
    
    public boolean use(final MCH_WeaponParam prm) {
        final MCH_WeaponBase crtWpn = this.getCurrentWeapon();
        if (crtWpn != null && crtWpn.getInfo() != null) {
            if (!crtWpn.worldObj.isRemote && !isValidServerOptions(prm, crtWpn)) {
                return false;
            }
            final MCH_WeaponInfo info = crtWpn.getInfo();
            if (prm.isInfinity) {
                // Creative shooters (and the global InfinityAmmo option) do not
                // spend rounds or wait for a magazine change. The weapon's
                // normal firing interval and heating below still apply.
                this.refillInfinityAmmo();
                prm.reload = false;
            }
            if ((this.getAmmoNumMax() <= 0 || this.getAmmoNum() > 0) && (info.maxHeatCount <= 0 || this.currentHeat < info.maxHeatCount)) {
                crtWpn.canPlaySound = (this.soundWait == 0);
                prm.rotYaw = ((prm.entity != null) ? prm.entity.rotationYaw : 0.0f);
                prm.rotPitch = ((prm.entity != null) ? prm.entity.rotationPitch : 0.0f);
                prm.rotYaw += this.rotationYaw + crtWpn.fixRotationYaw;
                prm.rotPitch += this.rotationPitch + crtWpn.fixRotationPitch;
                if (info.accuracy > 0.0f) {
                    prm.rotYaw += (MCH_WeaponSet.rand.nextFloat() - 0.5f) * info.accuracy;
                    prm.rotPitch += (MCH_WeaponSet.rand.nextFloat() - 0.5f) * info.accuracy;
                }
                prm.rotYaw = MathHelper.wrapAngleTo180_float(prm.rotYaw);
                prm.rotPitch = MathHelper.wrapAngleTo180_float(prm.rotPitch);
                if (crtWpn.use(prm)) {
                    if (!crtWpn.worldObj.isRemote && prm.user instanceof EntityPlayer
                            && crtWpn instanceof MCH_WeaponEntitySeeker
                            && ((MCH_WeaponEntitySeeker)crtWpn).guidanceSystem != null) {
                        // A replayed packet must not reuse the same completed
                        // lock for another shot.  The next server tick starts
                        // a fresh lock with the normal lock time.
                        ((MCH_WeaponEntitySeeker)crtWpn).guidanceSystem.clearLock();
                    }
                    if (info.maxHeatCount > 0) {
                        this.cooldownSpeed = 1;
                        this.currentHeat += crtWpn.heatCount;
                        if (this.currentHeat >= info.maxHeatCount) {
                            this.currentHeat += 30;
                        }
                    }
                    if (info.soundDelay > 0 && this.soundWait == 0) {
                        this.soundWait = info.soundDelay;
                    }
                    this.lastUsedOptionParameter1 = crtWpn.optionParameter1;
                    this.lastUsedOptionParameter2 = crtWpn.optionParameter2;
                    this.lastUsedCount[this.currentWeaponIndex] = ((crtWpn.interval > 0) ? crtWpn.interval : (-crtWpn.interval));
                    if (!prm.isInfinity && crtWpn.isCooldownCountReloadTime() && crtWpn.getReloadCount() - 10 > this.lastUsedCount[this.currentWeaponIndex]) {
                        this.lastUsedCount[this.currentWeaponIndex] = crtWpn.getReloadCount() - 10;
                    }
                    this.currentWeaponIndex = (this.currentWeaponIndex + 1) % this.weapons.length;
                    this.countWait = ((prm.user instanceof EntityPlayer) ? crtWpn.interval : crtWpn.delayedInterval);
                    this.countReloadWait = 0;
                    if (!prm.isInfinity) {
                        if (this.getAmmoNum() > 0) {
                            this.setAmmoNum(this.getAmmoNum() - 1);
                        }
                        if (this.getAmmoNum() <= 0) {
                            this.reload();
                            prm.reload = true;
                            if (prm.user instanceof MCH_EntityGunner) {
                                this.countWait += ((this.countWait >= 0) ? 1 : -1) * crtWpn.getReloadCount();
                            }
                        }
                    }
                    prm.result = true;
                }
            }
        }
        return prm.result;
    }
    
    private static boolean isValidServerOptions(final MCH_WeaponParam prm, final MCH_WeaponBase weapon) {
        if (prm == null || prm.entity == null || prm.user == null || weapon == null
                || weapon.getInfo() == null || prm.entity.isDead || prm.user.isDead
                || prm.entity.worldObj != weapon.worldObj || prm.user.worldObj != weapon.worldObj) {
            return false;
        }
        final int fixedMode = weapon.getInfo().fixMode;
        final int maxMode = Math.max(Math.max(0, weapon.numMode - 1), fixedMode);
        if (prm.option2 < 0 || prm.option2 > maxMode) {
            return false;
        }
        if (!(weapon instanceof MCH_WeaponEntitySeeker)) {
            // These weapons consume option1 as their mode selector.  Do not
            // let a packet choose a mode which the client did not select.
            if (weapon instanceof MCH_WeaponMachineGun2 || weapon instanceof MCH_WeaponRocket
                    || weapon instanceof MCH_WeaponTvMissile || weapon instanceof MCH_WeaponMarkerRocket) {
                return prm.option1 == weapon.getCurrentMode();
            }
            return prm.option1 >= 0 && prm.option1 <= maxMode;
        }

        final Entity target = prm.user.worldObj.getEntityByID(prm.option1);
        if (target == null || target.isDead || target == prm.user || target == prm.entity) {
            return false;
        }
        if (!(prm.user instanceof EntityPlayer)) {
            // Only the server-controlled gunner AI may choose a seeker target
            // without a player lock.  Do not extend that exception to an
            // arbitrary non-player entity supplied by another caller.
            if (!(prm.user instanceof MCH_EntityGunner)) {
                return false;
            }
            // Gunner AI chooses its target on the server.  Its vertical range
            // can exceed the generic seeker lock range, so only validate the
            // server-selected entity here.
            return true;
        }
        final MCH_WeaponGuidanceSystem guidance = ((MCH_WeaponEntitySeeker)weapon).guidanceSystem;
        if (guidance == null || !guidance.isLockComplete() || !guidance.isLockOwnedBy(prm.user)
                || !guidance.canLockEntity(target)) {
            return false;
        }
        // A completed lock is bound to one entity.  In particular, a stale
        // lastLockEntity left by clearLock() is not sufficient.
        final Entity lockedTarget = guidance.getTargetEntity();
        if (lockedTarget == null || lockedTarget != guidance.lastLockEntity || lockedTarget != target) {
            return false;
        }
        if (weapon instanceof MCH_WeaponATMissile && prm.option2 != weapon.getCurrentMode()) {
            return false;
        }
        final Entity locker = guidance.getLockEntity(prm.user);
        if (locker == null || locker.isDead || locker == target) {
            return false;
        }
        // A lock belongs to the firing aircraft (or its physical pilot), not
        // to an unrelated aircraft remotely controlled by the same station.
        if (prm.entity instanceof MCH_EntityAircraft
                && locker != prm.entity && locker != prm.user) {
            return false;
        }
        final double range = guidance.getEffectiveLockRange(target);
        if (range <= 0.0 || Double.isNaN(range) || Double.isInfinite(range)
                || target.getDistanceSqToEntity(locker) > range * range) {
            return false;
        }
        if (!MCH_WeaponGuidanceSystem.inLockRange(locker, prm.user.rotationYaw,
                prm.user.rotationPitch, target, guidance.lockAngle)) {
            return false;
        }
        final Vec3 from = Vec3.createVectorHelper(locker.posX, locker.posY, locker.posZ);
        final Vec3 to = Vec3.createVectorHelper(target.posX, target.posY + target.height / 2.0, target.posZ);
        final MovingObjectPosition hit = W_WorldFunc.clip(prm.user.worldObj, from, to, false, true, false);
        return hit == null || hit.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK;
    }

    public void waitAndReloadByOther(final boolean reload) {
        final MCH_WeaponBase crtWpn = this.getCurrentWeapon();
        if (crtWpn != null && crtWpn.getInfo() != null) {
            this.countWait = crtWpn.interval;
            this.countReloadWait = 0;
            if (reload && this.getAmmoNumMax() > 0 && crtWpn.getReloadCount() > 0) {
                this.countReloadWait = crtWpn.getReloadCount();
                if (!crtWpn.worldObj.isRemote) {
                    this.countReloadWait -= 20;
                    if (this.countReloadWait <= 0) {
                        this.countReloadWait = 1;
                    }
                }
            }
        }
    }
    
    public int getLastUsedOptionParameter1() {
        return this.lastUsedOptionParameter1;
    }
    
    public int getLastUsedOptionParameter2() {
        return this.lastUsedOptionParameter2;
    }
    
    public MCH_WeaponBase getFirstWeapon() {
        return this.getWeapon(0);
    }
    
    public int getCurrentWeaponIndex() {
        return this.currentWeaponIndex;
    }
    
    public MCH_WeaponBase getCurrentWeapon() {
        return this.getWeapon(this.currentWeaponIndex);
    }
    
    public MCH_WeaponBase getWeapon(final int idx) {
        // idx < 0 was not checked: a negative index (for instance from a
        // weapon id that had not been set yet) threw AIOOBE instead of
        // returning null.
        if (this.weapons != null && this.weapons.length > 0 && idx >= 0 && idx < this.weapons.length) {
            return this.weapons[idx];
        }
        return null;
    }
    
    public int getWeaponNum() {
        return (this.weapons != null) ? this.weapons.length : 0;
    }
    
    public MCH_WeaponInfo getInfo() {
        final MCH_WeaponBase w = this.getFirstWeapon();
        return (w != null) ? w.getInfo() : null;
    }
    
    public double getLandInDistance(final MCH_WeaponParam prm) {
        final double ret = -1.0;
        final MCH_WeaponBase crtWpn = this.getCurrentWeapon();
        if (crtWpn != null && crtWpn.getInfo() != null) {
            final MCH_WeaponInfo info = crtWpn.getInfo();
            prm.rotYaw = ((prm.entity != null) ? prm.entity.rotationYaw : 0.0f);
            prm.rotPitch = ((prm.entity != null) ? prm.entity.rotationPitch : 0.0f);
            prm.rotYaw += this.rotationYaw + crtWpn.fixRotationYaw;
            prm.rotPitch += this.rotationPitch + crtWpn.fixRotationPitch;
            prm.rotYaw = MathHelper.wrapAngleTo180_float(prm.rotYaw);
            prm.rotPitch = MathHelper.wrapAngleTo180_float(prm.rotPitch);
            return crtWpn.getLandInDistance(prm);
        }
        return ret;
    }
    
    static {
        MCH_WeaponSet.rand = new Random();
    }
    
    public class Recoil
    {
        public int recoilBufCount;
        public final int recoilBufCountMax;
        public final int recoilBufCountSpeed;
        public float recoilBuf;
        public float prevRecoilBuf;
        
        public Recoil(final int max, final int spd) {
            this.recoilBufCountMax = max;
            this.recoilBufCountSpeed = spd;
        }
    }
}
