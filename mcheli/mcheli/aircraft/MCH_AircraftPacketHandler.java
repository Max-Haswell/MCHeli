//Deobfuscated with https://github.com/SimplyProgrammer/Minecraft-Deobfuscator3000 using mappings "D:\mcp_stable-12-1.7.10"!

//Decompiled by Procyon!

package mcheli.aircraft;

import net.minecraft.entity.player.*;
import com.google.common.io.*;
import net.minecraft.entity.*;
import mcheli.wrapper.*;
import mcheli.*;
import net.minecraft.server.*;
import mcheli.weapon.*;
import mcheli.uav.*;
import mcheli.command.*;
import net.minecraft.world.*;
import net.minecraft.util.*;
import java.util.*;

public class MCH_AircraftPacketHandler
{
    private static boolean isSameEntity(final Entity first, final Entity second) {
        // W_Entity.isEqual(null, null) is true (-1 == -1); authorization must
        // never turn two missing entities into a successful match.
        return first != null && second != null && (first == second || W_Entity.isEqual(first, second));
    }

    /** Returns true only for the player currently riding the controlling UAV station. */
    public static boolean isUavOperator(final EntityPlayer player, final MCH_EntityAircraft ac) {
        if (player == null || ac == null || ac.isDead
                || !(player.ridingEntity instanceof MCH_EntityUavStation)) {
            return false;
        }
        final MCH_EntityUavStation station = (MCH_EntityUavStation)player.ridingEntity;
        return !station.isDead && station.riddenByEntity == player
                && isSameEntity(station.getControlAircract(), ac)
                && ac.checkTeam(player);
    }

    /** Pilot or the operator of this aircraft's UAV station, not an arbitrary crew member. */
    public static boolean canControlAircraft(final EntityPlayer player, final MCH_EntityAircraft ac) {
        if (player == null || ac == null || ac.isDead) {
            return false;
        }
        if (isUavOperator(player, ac)) {
            return true;
        }
        // The pilot seat is the aircraft entity itself.  A player riding an
        // MCH_EntitySeat is a crew member and must not inherit pilot-only
        // controls (throttle, unmount, GUI and administrative actions).
        return isSameEntity(ac.getRiddenByEntity(), player)
                && isSameEntity(player.ridingEntity, ac);
    }

    /** Unmounts the authenticated pilot, including a remote UAV operator. */
    public static void unmountPilot(final EntityPlayer player, final MCH_EntityAircraft ac) {
        if (!canControlAircraft(player, ac)) {
            return;
        }
        if (isUavOperator(player, ac) && player.ridingEntity instanceof MCH_EntityUavStation) {
            // The operator rides the station, not the aircraft.  Dismounting
            // the aircraft would leave the station operator in control (and
            // could disturb a different physical pilot).
            ((MCH_EntityUavStation)player.ridingEntity).unmountEntity(true);
        }
        else {
            ac.unmountEntity();
        }
    }

    public static void onPacketIndRotation(final EntityPlayer player, final ByteArrayDataInput data) {
        if (player == null || player.worldObj.isRemote) {
            return;
        }
        final MCH_PacketIndRotation req = new MCH_PacketIndRotation();
        req.readData(data);
        if (!req.valid || req.entityID_Ac <= 0) {
            return;
        }
        final Entity e = player.worldObj.getEntityByID(req.entityID_Ac);
        if (e instanceof MCH_EntityAircraft) {
            final MCH_EntityAircraft ac = (MCH_EntityAircraft)e;
            if (!canControlAircraft(player, ac)
                    || Float.isNaN(req.yaw) || Float.isInfinite(req.yaw)
                    || Float.isNaN(req.pitch) || Float.isInfinite(req.pitch)
                    || Float.isNaN(req.roll) || Float.isInfinite(req.roll)
                    || Math.abs(req.yaw) > 360.0f || Math.abs(req.pitch) > 180.0f
                    || Math.abs(req.roll) > 360.0f) {
                return;
            }
            final float yaw = MathHelper.wrapAngleTo180_float(req.yaw);
            float pitch = req.pitch;
            float roll = MathHelper.wrapAngleTo180_float(req.roll);
            if (ac.getAcInfo() != null && ac.getAcInfo().limitRotation) {
                // Apply the same server-side aircraft limits as setAngles();
                // the packet must not bypass them by supplying absolute angles.
                pitch = MCH_Lib.RNG(pitch, ac.getAcInfo().minRotationPitch, ac.getAcInfo().maxRotationPitch);
                roll = MCH_Lib.RNG(roll, ac.getAcInfo().minRotationRoll, ac.getAcInfo().maxRotationRoll);
            }
            if (MCH_Config.EnableRotationLimit.prmBool) {
                // MCH_ServerSettings is synchronized to the client.  The
                // dedicated server must enforce the global limits from its own
                // configuration instead of relying on that client-side state.
                pitch = MCH_Lib.RNG(pitch, MCH_Config.PitchLimitMin.prmInt, MCH_Config.PitchLimitMax.prmInt);
                roll = MCH_Lib.RNG(roll, -MCH_Config.RollLimit.prmInt, MCH_Config.RollLimit.prmInt);
            }
            ac.setRotRoll(roll);
            if (req.rollRev && ac.aircraftRollRev) {
                // rollRev is a client notification flag, not an authority to
                // rotate other players.  Only a server-set roll reversal may
                // perform that crew-wide adjustment.
                MCH_Lib.DbgLog(ac.worldObj, "onPacketIndRotation rollRev y=%.2f, p=%.2f, r=%.2f", yaw, pitch, roll);
                if (ac.getRiddenByEntity() != null) {
                    ac.getRiddenByEntity().rotationYaw = yaw;
                    ac.getRiddenByEntity().prevRotationYaw = yaw;
                }
                for (int sid = 0; sid < ac.getSeatNum(); ++sid) {
                    final Entity entity = ac.getEntityBySeatId(1 + sid);
                    if (entity != null) {
                        final Entity entity2 = entity;
                        entity2.rotationYaw += ((entity.rotationYaw <= 0.0f) ? 180.0f : -180.0f);
                    }
                }
            }
            ac.setRotYaw(yaw);
            ac.setRotPitch(pitch);
        }
    }
    
    public static void onPacketOnMountEntity(final EntityPlayer player, final ByteArrayDataInput data) {
        if (player == null || !player.worldObj.isRemote) {
            return;
        }
        final MCH_PacketNotifyOnMountEntity req = new MCH_PacketNotifyOnMountEntity();
        req.readData(data);
        if (!req.valid) {
            return;
        }
        MCH_Lib.DbgLog(player.worldObj, "onPacketOnMountEntity.rcv:%d, %d, %d, %d", W_Entity.getEntityId((Entity)player), req.entityID_Ac, req.entityID_rider, req.seatID);
        if (req.entityID_Ac <= 0) {
            return;
        }
        if (req.entityID_rider <= 0) {
            return;
        }
        if (req.seatID < 0) {
            return;
        }
        final Entity e = player.worldObj.getEntityByID(req.entityID_Ac);
        if (e instanceof MCH_EntityAircraft) {
            MCH_Lib.DbgLog(player.worldObj, "onPacketOnMountEntity:" + W_Entity.getEntityId((Entity)player), new Object[0]);
            final Entity rider = player.worldObj.getEntityByID(req.entityID_rider);
            final MCH_EntityAircraft ac = (MCH_EntityAircraft)e;
        }
    }
    
    public static void onPacketNotifyAmmoNum(final EntityPlayer player, final ByteArrayDataInput data) {
        if (player == null || !player.worldObj.isRemote) {
            return;
        }
        final MCH_PacketNotifyAmmoNum status = new MCH_PacketNotifyAmmoNum();
        status.readData(data);
        if (!status.valid || status.entityID_Ac <= 0) {
            return;
        }
        final Entity e = player.worldObj.getEntityByID(status.entityID_Ac);
        if (e instanceof MCH_EntityAircraft) {
            final MCH_EntityAircraft ac = (MCH_EntityAircraft)e;
            String msg = "onPacketNotifyAmmoNum:";
            msg = msg + ((ac.getAcInfo() != null) ? ac.getAcInfo().displayName : "null") + ":";
            if (status.all) {
                msg = msg + "All=true, Num=" + status.num;
                // status.num comes from the packet and can be larger than the
                // arrays actually received (a short/truncated packet leaves
                // ammo[] empty), so the indices are clamped to both lengths.
                final int n = Math.min(Math.min(ac.getWeaponNum(), status.num), Math.min(status.ammo.length, status.restAmmo.length));
                for (int i = 0; i < n; ++i) {
                    ac.getWeapon(i).setAmmoNum(status.ammo[i]);
                    ac.getWeapon(i).setRestAllAmmoNum(status.restAmmo[i]);
                    msg = msg + ", [" + status.ammo[i] + "/" + status.restAmmo[i] + "]";
                }
                MCH_Lib.DbgLog(e.worldObj, msg, new Object[0]);
            }
            else if (status.weaponID >= 0 && status.weaponID < ac.getWeaponNum() && status.ammo.length > 0 && status.restAmmo.length > 0) {
                msg = msg + "All=false, WeaponID=" + status.weaponID + ", " + status.ammo[0] + ", " + status.restAmmo[0];
                ac.getWeapon(status.weaponID).setAmmoNum(status.ammo[0]);
                ac.getWeapon(status.weaponID).setRestAllAmmoNum(status.restAmmo[0]);
                MCH_Lib.DbgLog(e.worldObj, msg, new Object[0]);
            }
            else {
                MCH_Lib.DbgLog(e.worldObj, "Error:" + status.weaponID, new Object[0]);
            }
        }
    }
    
    public static void onPacketStatusRequest(final EntityPlayer player, final ByteArrayDataInput data) {
        if (player == null || player.worldObj.isRemote) {
            return;
        }
        final MCH_PacketStatusRequest req = new MCH_PacketStatusRequest();
        req.readData(data);
        if (!req.valid || req.entityID_AC <= 0) {
            return;
        }
        final Entity e = player.worldObj.getEntityByID(req.entityID_AC);
        if (e instanceof MCH_EntityAircraft) {
            MCH_PacketStatusResponse.sendStatus((MCH_EntityAircraft)e, player);
        }
    }
    
    public static void onPacketIndNotifyAmmoNum(final EntityPlayer player, final ByteArrayDataInput data) {
        if (player == null || player.worldObj.isRemote) {
            return;
        }
        final MCH_PacketIndNotifyAmmoNum req = new MCH_PacketIndNotifyAmmoNum();
        req.readData(data);
        if (!req.valid || req.entityID_Ac <= 0) {
            return;
        }
        final Entity e = player.worldObj.getEntityByID(req.entityID_Ac);
        if (e instanceof MCH_EntityAircraft) {
            final MCH_EntityAircraft ac = (MCH_EntityAircraft)e;
            if (req.weaponID >= 0) {
                if (req.weaponID < ac.getWeaponNum()) {
                    MCH_PacketNotifyAmmoNum.sendAmmoNum(ac, player, req.weaponID);
                }
            }
            else if (req.weaponID == -1) {
                MCH_PacketNotifyAmmoNum.sendAllAmmoNum(ac, player);
            }
        }
    }
    
    public static void onPacketIndReload(final EntityPlayer player, final ByteArrayDataInput data) {
        if (player == null || player.worldObj.isRemote) {
            return;
        }
        final MCH_PacketIndReload ind = new MCH_PacketIndReload();
        ind.readData(data);
        if (!ind.valid || ind.entityID_Ac <= 0) {
            return;
        }
        final Entity e = player.worldObj.getEntityByID(ind.entityID_Ac);
        if (e instanceof MCH_EntityAircraft) {
            final MCH_EntityAircraft ac = (MCH_EntityAircraft)e;
            // Reloading is a GUI action and consumes the requesting player's
            // inventory, not the physical pilot's inventory (which may be a
            // different player for a UAV).
            if (!canControlAircraft(player, ac)
                    || !(player.openContainer instanceof MCH_AircraftGuiContainer)) {
                return;
            }
            final MCH_AircraftGuiContainer container = (MCH_AircraftGuiContainer)player.openContainer;
            if (container.player != player || container.aircraft != ac || !container.canInteractWith(player)) {
                return;
            }
            MCH_Lib.DbgLog(e.worldObj, "onPacketIndReload :%s", (ac.getAcInfo() != null) ? ac.getAcInfo().displayName : "null");
            if (ind.weaponID >= 0 && ind.weaponID < ac.getWeaponNum()) {
                ac.supplyAmmo(ind.weaponID, player);
            }
        }
    }
    
    public static void onPacketStatusResponse(final EntityPlayer player, final ByteArrayDataInput data) {
        if (player == null || !player.worldObj.isRemote) {
            return;
        }
        final MCH_PacketStatusResponse status = new MCH_PacketStatusResponse();
        status.readData(data);
        String msg = "onPacketStatusResponse:";
        if (!status.valid || status.entityID_AC <= 0) {
            return;
        }
        msg = msg + "EID=" + status.entityID_AC + ":";
        final Entity e = player.worldObj.getEntityByID(status.entityID_AC);
        if (e instanceof MCH_EntityAircraft) {
            final MCH_EntityAircraft ac = (MCH_EntityAircraft)e;
            if (status.seatNum > 0 && status.weaponIDs != null && status.weaponIDs.length == status.seatNum) {
                msg = msg + "seatNum=" + status.seatNum + ":";
                for (int i = 0; i < status.seatNum; ++i) {
                    ac.updateWeaponID(i, status.weaponIDs[i]);
                    msg = msg + "[" + i + "," + status.weaponIDs[i] + "]";
                }
            }
            else {
                msg = msg + "Error seatNum=" + status.seatNum;
            }
        }
        MCH_Lib.DbgLog(true, msg, new Object[0]);
    }
    
    public static void onPacketNotifyWeaponID(final EntityPlayer player, final ByteArrayDataInput data) {
        if (player == null || !player.worldObj.isRemote) {
            return;
        }
        final MCH_PacketNotifyWeaponID status = new MCH_PacketNotifyWeaponID();
        status.readData(data);
        if (!status.valid || status.entityID_Ac <= 0) {
            return;
        }
        final Entity e = player.worldObj.getEntityByID(status.entityID_Ac);
        if (e instanceof MCH_EntityAircraft) {
            final MCH_EntityAircraft ac = (MCH_EntityAircraft)e;
            if (ac.isValidSeatID(status.seatID) && status.weaponID >= 0 && status.weaponID < ac.getWeaponNum()) {
                ac.getWeapon(status.weaponID).setAmmoNum(status.ammo);
                ac.getWeapon(status.weaponID).setRestAllAmmoNum(status.restAmmo);
                MCH_Lib.DbgLog(true, "onPacketNotifyWeaponID:WeaponID=%d (%d / %d)", status.weaponID, status.ammo, status.restAmmo);
                if (W_Lib.isClientPlayer(ac.getEntityBySeatId(status.seatID))) {
                    MCH_Lib.DbgLog(true, "onPacketNotifyWeaponID:#discard:SeatID=%d, WeaponID=%d", status.seatID, status.weaponID);
                }
                else {
                    MCH_Lib.DbgLog(true, "onPacketNotifyWeaponID:SeatID=%d, WeaponID=%d", status.seatID, status.weaponID);
                    ac.updateWeaponID(status.seatID, status.weaponID);
                }
            }
        }
    }
    
    public static void onPacketNotifyHitBullet(final EntityPlayer player, final ByteArrayDataInput data) {
        if (player == null || !player.worldObj.isRemote) {
            return;
        }
        final MCH_PacketNotifyHitBullet status = new MCH_PacketNotifyHitBullet();
        status.readData(data);
        if (!status.valid) {
            return;
        }
        if (status.entityID_Ac <= 0) {
            MCH_MOD.proxy.hitBullet();
        }
        else {
            final Entity e = player.worldObj.getEntityByID(status.entityID_Ac);
            if (e instanceof MCH_EntityAircraft) {
                ((MCH_EntityAircraft)e).hitBullet();
            }
        }
    }
    
    public static void onPacketSeatListRequest(final EntityPlayer player, final ByteArrayDataInput data) {
        if (player == null || player.worldObj.isRemote) {
            return;
        }
        final MCH_PacketSeatListRequest req = new MCH_PacketSeatListRequest();
        req.readData(data);
        if (!req.valid || req.entityID_AC <= 0) {
            return;
        }
        final Entity e = player.worldObj.getEntityByID(req.entityID_AC);
        if (e instanceof MCH_EntityAircraft) {
            MCH_PacketSeatListResponse.sendSeatList((MCH_EntityAircraft)e, player);
        }
    }
    
    public static void onPacketNotifyTVMissileEntity(final EntityPlayer player, final ByteArrayDataInput data) {
        if (player == null || !player.worldObj.isRemote) {
            return;
        }
        final MCH_PacketNotifyTVMissileEntity packet = new MCH_PacketNotifyTVMissileEntity();
        packet.readData(data);
        if (!packet.valid || packet.entityID_Ac <= 0 || packet.entityID_TVMissile <= 0) {
            return;
        }
        Entity e = player.worldObj.getEntityByID(packet.entityID_Ac);
        if (!(e instanceof MCH_EntityAircraft)) {
            return;
        }
        final MCH_EntityAircraft ac = (MCH_EntityAircraft)e;
        e = player.worldObj.getEntityByID(packet.entityID_TVMissile);
        if (!(e instanceof MCH_EntityTvMissile)) {
            return;
        }
        ((MCH_EntityTvMissile)e).shootingEntity = (Entity)player;
        ac.setTVMissile((MCH_EntityTvMissile)e);
    }
    
    public static void onPacketSeatListResponse(final EntityPlayer player, final ByteArrayDataInput data) {
        if (player == null || !player.worldObj.isRemote) {
            return;
        }
        final MCH_PacketSeatListResponse seatList = new MCH_PacketSeatListResponse();
        seatList.readData(data);
        if (!seatList.valid || seatList.entityID_AC <= 0) {
            return;
        }
        final Entity e = player.worldObj.getEntityByID(seatList.entityID_AC);
        if (e instanceof MCH_EntityAircraft) {
            final MCH_EntityAircraft ac = (MCH_EntityAircraft)e;
            if (seatList.seatNum > 0 && seatList.seatNum == ac.getSeats().length && seatList.seatEntityID != null && seatList.seatEntityID.length == seatList.seatNum) {
                for (int i = 0; i < seatList.seatNum; ++i) {
                    final Entity entity = player.worldObj.getEntityByID(seatList.seatEntityID[i]);
                    if (entity instanceof MCH_EntitySeat) {
                        final MCH_EntitySeat seat = (MCH_EntitySeat)entity;
                        seat.seatID = i;
                        seat.parentUniqueID = ac.getCommonUniqueId();
                        ac.setSeat(i, seat);
                        seat.setParent(ac);
                    }
                }
            }
        }
    }
    
    public static void onPacket_PlayerControl(final EntityPlayer player, final ByteArrayDataInput data) {
        if (player == null || player.worldObj.isRemote) {
            return;
        }
        MCH_EntityAircraft ac = null;
        if (player.ridingEntity instanceof MCH_EntitySeat) {
            final MCH_EntitySeat seat = (MCH_EntitySeat)player.ridingEntity;
            ac = seat.getParent();
        }
        else {
            ac = MCH_EntityAircraft.getAircraft_RiddenOrControl((Entity)player);
        }
        if (ac == null) {
            return;
        }
        final boolean uavOperator = isUavOperator(player, ac);
        // A remote UAV operator is not physically mounted in a seat.  Allow
        // that flow explicitly, but do not let it perform physical seat
        // switching or parachuting operations.
        if (!ac.isMountedEntity((Entity)player) && !uavOperator) {
            return;
        }
        final MCH_PacketSeatPlayerControl pc = new MCH_PacketSeatPlayerControl();
        pc.readData(data);
        if (!pc.valid) {
            return;
        }
        if (pc.isUnmount) {
            if (uavOperator) {
                unmountPilot(player, ac);
            }
            else {
                ac.unmountEntityFromSeat((Entity)player);
            }
        }
        else if (pc.switchSeat > 0) {
            if (uavOperator) {
                return;
            }
            if (pc.switchSeat == 3) {
                player.mountEntity((Entity)null);
                ac.interactFirst(player, ac.keepOnRideRotation = true);
            }
            if (pc.switchSeat == 1) {
                ac.switchNextSeat((Entity)player);
            }
            if (pc.switchSeat == 2) {
                ac.switchPrevSeat((Entity)player);
            }
        }
        else if (pc.parachuting) {
            if (uavOperator || (!ac.canParachuting((Entity)player) && !ac.canRepelling((Entity)player))) {
                return;
            }
            ac.unmount((Entity)player);
        }
    }
    
    public static void onPacket_ClientSetting(final EntityPlayer player, final ByteArrayDataInput data) {
        if (player == null || player.worldObj.isRemote) {
            return;
        }
        final MCH_PacketNotifyClientSetting pc = new MCH_PacketNotifyClientSetting();
        pc.readData(data);
        if (!pc.valid) {
            return;
        }
        final MCH_EntityAircraft ac = MCH_EntityAircraft.getAircraft_RiddenOrControl((Entity)player);
        if (ac != null && (ac.isMountedEntity((Entity)player)
                || isUavOperator(player, ac))) {
            final int sid = ac.getSeatIdByEntity((Entity)player);
            if (sid == 0) {
                ac.cs_dismountAll = pc.dismountAll;
                ac.cs_heliAutoThrottleDown = pc.heliAutoThrottleDown;
                ac.cs_planeAutoThrottleDown = pc.planeAutoThrottleDown;
                ac.cs_tankAutoThrottleDown = pc.tankAutoThrottleDown;
            }
            ac.camera.setShaderSupport(sid, pc.shaderSupport);
        }
    }
    
    public static void onPacketNotifyInfoReloaded(final EntityPlayer player, final ByteArrayDataInput data) {
        if (player == null || player.worldObj.isRemote) {
            return;
        }
        // Reloading definitions changes aircraft and weapons in every loaded
        // world.  It is an administrative operation, not a client notification.
        if (!MCH_Config.EnableCommand.prmBool
                || !MCH_Command.checkCommandPermission(player, MCH_Command.CMD_RECONFIG)
                || MinecraftServer.getServer() == null) {
            return;
        }
        final MCH_PacketNotifyInfoReloaded pc = new MCH_PacketNotifyInfoReloaded();
        pc.readData(data);
        if (!pc.valid) {
            return;
        }
        switch (pc.type) {
            case 0: {
                MCH_EntityAircraft ac = MCH_EntityAircraft.getAircraft_RiddenOrControl((Entity)player);
                if (ac != null && ac.getAcInfo() != null) {
                    final String name = ac.getAcInfo().name;
                    for (final WorldServer world : MinecraftServer.getServer().worldServers) {
                        final List list = world.loadedEntityList;
                        for (int i = 0; i < list.size(); ++i) {
                            if (list.get(i) instanceof MCH_EntityAircraft) {
                                ac = (mcheli.aircraft.MCH_EntityAircraft)list.get(i);
                                if (ac.getAcInfo() != null && ac.getAcInfo().name.equals(name)) {
                                    ac.changeType(name);
                                    ac.createSeats(UUID.randomUUID().toString());
                                    ac.onAcInfoReloaded();
                                }
                            }
                        }
                    }
                    break;
                }
                break;
            }
            case 1: {
                MCH_WeaponInfoManager.reload();
                for (final WorldServer world2 : MinecraftServer.getServer().worldServers) {
                    final List list2 = world2.loadedEntityList;
                    for (int j = 0; j < list2.size(); ++j) {
                        if (list2.get(j) instanceof MCH_EntityAircraft) {
                            final MCH_EntityAircraft ac = (mcheli.aircraft.MCH_EntityAircraft)list2.get(j);
                            if (ac.getAcInfo() != null) {
                                ac.changeType(ac.getAcInfo().name);
                                ac.createSeats(UUID.randomUUID().toString());
                            }
                        }
                    }
                }
                break;
            }
        }
    }
}
