//Deobfuscated with https://github.com/SimplyProgrammer/Minecraft-Deobfuscator3000 using mappings "D:\mcp_stable-12-1.7.10"!

//Decompiled by Procyon!

package mcheli.gltd;

import net.minecraft.entity.player.*;
import com.google.common.io.*;
import net.minecraft.entity.*;

public class MCH_GLTDPacketHandler
{
    public static void onPacket_GLTDPlayerControl(final EntityPlayer player, final ByteArrayDataInput data) {
        if (player == null || player.worldObj.isRemote
                || !(player.ridingEntity instanceof MCH_EntityGLTD)) {
            return;
        }
        final MCH_PacketGLTDPlayerControl pc = new MCH_PacketGLTDPlayerControl();
        pc.readData(data);
        if (!pc.valid) {
            return;
        }
        final MCH_EntityGLTD gltd = (MCH_EntityGLTD)player.ridingEntity;
        // ridingEntity is server state, but also verify the actual rider so a
        // stale mount cannot operate or unmount somebody else's GLTD.
        if (gltd.isDead || gltd.riddenByEntity != player) {
            return;
        }
        if (pc.unmount) {
            player.mountEntity((Entity)null);
        }
        else {
            if (pc.switchCameraMode >= 0) {
                gltd.camera.setMode(0, pc.switchCameraMode);
            }
            if (pc.switchWeapon >= 0) {
                gltd.switchWeapon((int)pc.switchWeapon);
            }
            if (pc.useWeapon) {
                // GLTD currently has one fixed CAS mode.  MCH_WeaponCAS.shot
                // does not consume option1/option2, so never forward values
                // from the client as though they were validated weapon modes.
                gltd.useCurrentWeapon(0, 0);
            }
        }
    }
}
