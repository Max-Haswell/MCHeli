//Deobfuscated with https://github.com/SimplyProgrammer/Minecraft-Deobfuscator3000 using mappings "D:\mcp_stable-12-1.7.10"!

//Decompiled by Procyon!

package mcheli.vehicle;

import net.minecraft.entity.player.*;
import com.google.common.io.*;
import net.minecraft.entity.*;
import mcheli.weapon.*;
import mcheli.chain.*;
import mcheli.wrapper.*;
import mcheli.aircraft.*;

public class MCH_VehiclePacketHandler
{
    public static void onPacket_PlayerControl(final EntityPlayer player, final ByteArrayDataInput data) {
        if (player == null || player.worldObj.isRemote) {
            return;
        }
        MCH_EntityVehicle vehicle = null;
        if (player.ridingEntity instanceof MCH_EntityVehicle) {
            vehicle = (MCH_EntityVehicle)player.ridingEntity;
        }
        else if (player.ridingEntity instanceof MCH_EntitySeat
                && ((MCH_EntitySeat)player.ridingEntity).getParent() instanceof MCH_EntityVehicle) {
            vehicle = (MCH_EntityVehicle)((MCH_EntitySeat)player.ridingEntity).getParent();
        }
        if (vehicle == null || vehicle.isDead) {
            return;
        }
        final MCH_PacketVehiclePlayerControl pc = new MCH_PacketVehiclePlayerControl();
        pc.readData(data);
        if (!pc.valid) {
            return;
        }
        final int seatId = vehicle.getSeatIdByEntity((Entity)player);
        final boolean isPilot = vehicle.isPilot((Entity)player);
        // Crew members use this packet for their own weapons.  Only the pilot
        // may perform pilot-only vehicle operations.
        if (seatId < 0) {
            return;
        }
        if (pc.isUnmount == 1) {
            if (!isPilot) {
                return;
            }
            vehicle.unmountEntity();
        }
        else if (pc.isUnmount == 2) {
            if (!isPilot) {
                return;
            }
            vehicle.unmountCrew();
        }
        else {
            if (pc.switchSearchLight && seatId <= 1 && vehicle.canSwitchSearchLight((Entity)player)) {
                vehicle.setSearchLight(!vehicle.isSearchLightON());
            }
            if (pc.switchCameraMode > 0 && vehicle.canSwitchCameraMode(seatId)) {
                vehicle.switchCameraMode(player, pc.switchCameraMode - 1);
            }
            if (pc.switchWeapon >= 0 && vehicle.canUseWeapon((Entity)player, (int)pc.switchWeapon)) {
                vehicle.switchWeapon((Entity)player, (int)pc.switchWeapon);
            }
            if (pc.switchWeaponMode) {
                final int weaponId = vehicle.getCurrentWeaponID((Entity)player);
                if (weaponId >= 0 && vehicle.canUseWeapon((Entity)player, weaponId)) {
                    vehicle.switchCurrentWeaponMode((Entity)player);
                }
            }
            if (pc.useWeapon) {
                final MCH_WeaponParam prm = new MCH_WeaponParam();
                prm.entity = (Entity)vehicle;
                prm.user = (Entity)player;
                // XYZ from the packet is not an authoritative projectile origin.
                prm.setPosAndRot(vehicle.posX, vehicle.posY, vehicle.posZ, player.rotationYaw, player.rotationPitch);
                prm.option1 = pc.useWeaponOption1;
                prm.option2 = pc.useWeaponOption2;
                vehicle.useCurrentWeapon(prm);
            }
            if (isPilot) {
                vehicle.throttleUp = pc.throttleUp;
                vehicle.throttleDown = pc.throttleDown;
                vehicle.moveLeft = pc.moveLeft;
                vehicle.moveRight = pc.moveRight;
            }
            if (pc.useFlareType > 0 && seatId <= 1) {
                vehicle.useFlare((int)pc.useFlareType);
            }
            if (pc.unhitchChainId >= 0 && isPilot) {
                final Entity e = player.worldObj.getEntityByID(pc.unhitchChainId);
                if (e instanceof MCH_EntityChain) {
                    final MCH_EntityChain chain = (MCH_EntityChain)e;
                    if (chain.isTowingEntity() && (chain.towEntity == vehicle || W_Entity.isEqual(chain.towEntity, (Entity)vehicle))) {
                        e.setDead();
                    }
                }
            }
            if (pc.openGui && isPilot) {
                vehicle.openGui(player);
            }
            if (pc.switchHatch > 0 && isPilot) {
                vehicle.foldHatch(pc.switchHatch == 2);
            }
            if (pc.isUnmount == 3 && isPilot) {
                vehicle.unmountAircraft();
            }
            if (pc.switchGunnerStatus && isPilot) {
                vehicle.setGunnerStatus(!vehicle.getGunnerStatus());
            }
        }
    }
}
