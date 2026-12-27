//Deobfuscated with https://github.com/SimplyProgrammer/Minecraft-Deobfuscator3000 using mappings "D:\mcp_stable-12-1.7.10"!

//Decompiled by Procyon!

package mcheli.plane;

import net.minecraft.entity.player.*;
import com.google.common.io.*;
import mcheli.uav.*;
import net.minecraft.entity.*;
import mcheli.weapon.*;
import mcheli.aircraft.*;

public class MCP_PlanePacketHandler
{
    public static void onPacket_PlayerControl(final EntityPlayer player, final ByteArrayDataInput data) {
        if (player == null || player.worldObj.isRemote) {
            return;
        }
        final MCP_PlanePacketPlayerControl pc = new MCP_PlanePacketPlayerControl();
        pc.readData(data);
        if (!pc.valid) {
            return;
        }
        MCP_EntityPlane plane = null;
        if (player.ridingEntity instanceof MCP_EntityPlane) {
            plane = (MCP_EntityPlane)player.ridingEntity;
        }
        else if (player.ridingEntity instanceof MCH_EntitySeat) {
            if (((MCH_EntitySeat)player.ridingEntity).getParent() instanceof MCP_EntityPlane) {
                plane = (MCP_EntityPlane)((MCH_EntitySeat)player.ridingEntity).getParent();
            }
        }
        else if (player.ridingEntity instanceof MCH_EntityUavStation) {
            final MCH_EntityUavStation uavStation = (MCH_EntityUavStation)player.ridingEntity;
            if (uavStation.getControlAircract() instanceof MCP_EntityPlane) {
                plane = (MCP_EntityPlane)uavStation.getControlAircract();
            }
        }
        if (plane == null) {
            return;
        }
        final MCH_EntityAircraft ac = (MCH_EntityAircraft)plane;
        final int seatId = ac.getSeatIdByEntity((Entity)player);
        final boolean isPilot = MCH_AircraftPacketHandler.canControlAircraft(player, ac);
        final boolean uavOperator = MCH_AircraftPacketHandler.isUavOperator(player, ac);
        if (!uavOperator && seatId < 0) {
            return;
        }
        final int controlSeatId = uavOperator ? 0 : seatId;
        if (pc.isUnmount == 1) {
            if (!isPilot) {
                return;
            }
            MCH_AircraftPacketHandler.unmountPilot(player, ac);
        }
        else if (pc.isUnmount == 2) {
            if (!isPilot) {
                return;
            }
            ac.unmountCrew();
        }
        else if (pc.ejectSeat) {
            if (!uavOperator && (seatId < 0 || !ac.canEjectSeat((Entity)player))) {
                return;
            }
            if (!uavOperator) {
                ac.ejectSeat((Entity)player);
            }
        }
        else {
            if (isPilot && pc.switchVtol == 0) {
                plane.swithVtolMode(false);
            }
            if (isPilot && pc.switchVtol == 1) {
                plane.swithVtolMode(true);
            }
            if (isPilot && pc.switchMode == 0) {
                ac.switchGunnerMode(false);
            }
            if (isPilot && pc.switchMode == 1) {
                ac.switchGunnerMode(true);
            }
            if (isPilot && pc.switchMode == 2) {
                ac.switchHoveringMode(false);
            }
            if (isPilot && pc.switchMode == 3) {
                ac.switchHoveringMode(true);
            }
            if (pc.switchSearchLight && controlSeatId >= 0 && controlSeatId <= 1 && ac.canSwitchSearchLight((Entity)player)) {
                ac.setSearchLight(!ac.isSearchLightON());
            }
            if (pc.switchCameraMode > 0 && controlSeatId >= 0 && ac.canSwitchCameraMode(controlSeatId)) {
                ac.switchCameraMode(player, pc.switchCameraMode - 1);
            }
            if (pc.switchWeapon >= 0 && pc.switchWeapon < ac.getWeaponNum() && ac.canUseWeapon((Entity)player, (int)pc.switchWeapon)) {
                ac.switchWeapon((Entity)player, (int)pc.switchWeapon);
            }
            if (pc.switchWeaponMode) {
                final int weaponId = ac.getCurrentWeaponID((Entity)player);
                if (weaponId >= 0 && ac.canUseWeapon((Entity)player, weaponId)) {
                    ac.switchCurrentWeaponMode((Entity)player);
                }
            }
            if (pc.useWeapon && (seatId >= 0 || uavOperator)) {
                final MCH_WeaponParam prm = new MCH_WeaponParam();
                prm.entity = (Entity)plane;
                prm.user = (Entity)player;
                prm.setPosAndRot(ac.posX, ac.posY, ac.posZ, player.rotationYaw, player.rotationPitch);
                prm.option1 = pc.useWeaponOption1;
                prm.option2 = pc.useWeaponOption2;
                ac.useCurrentWeapon(prm);
            }
            if (isPilot) {
                ac.throttleUp = pc.throttleUp;
                ac.throttleDown = pc.throttleDown;
                ac.moveLeft = pc.moveLeft;
                ac.moveRight = pc.moveRight;
            }
            if (pc.useFlareType > 0 && controlSeatId >= 0 && controlSeatId <= 1) {
                ac.useFlare((int)pc.useFlareType);
            }
            if (pc.openGui && isPilot) {
                ac.openGui(player);
            }
            if (pc.switchHatch > 0 && isPilot) {
                // getAcInfo() can be null for an entity whose type is not
                // loaded on this side; dereferencing it threw in the packet
                // handler.
                if (ac.getAcInfo() != null && ac.getAcInfo().haveHatch()) {
                    ac.foldHatch(pc.switchHatch == 2);
                }
                else {
                    plane.foldWing(pc.switchHatch == 2);
                }
            }
            if (pc.switchFreeLook > 0 && isPilot) {
                ac.switchFreeLookMode(pc.switchFreeLook == 1);
            }
            if (pc.switchGear == 1 && isPilot) {
                ac.foldLandingGear();
            }
            if (pc.switchGear == 2 && isPilot) {
                ac.unfoldLandingGear();
            }
            if (pc.putDownRack == 1 && isPilot) {
                ac.mountEntityToRack();
            }
            if (pc.putDownRack == 2 && isPilot) {
                ac.unmountEntityFromRack();
            }
            if (pc.putDownRack == 3 && isPilot) {
                ac.rideRack();
            }
            if (pc.isUnmount == 3 && isPilot) {
                ac.unmountAircraft();
            }
            if (pc.switchGunnerStatus && isPilot) {
                ac.setGunnerStatus(!ac.getGunnerStatus());
            }
        }
    }
}
