//Deobfuscated with https://github.com/SimplyProgrammer/Minecraft-Deobfuscator3000 using mappings "D:\mcp_stable-12-1.7.10"!

//Decompiled by Procyon!

package mcheli.uav;

import net.minecraft.entity.player.*;
import com.google.common.io.*;
import net.minecraft.entity.*;
import mcheli.aircraft.*;

public class MCH_UavPacketHandler
{
    public static void onPacketUavStatus(final EntityPlayer player, final ByteArrayDataInput data) {
        if (player == null || player.worldObj.isRemote
                || !(player.ridingEntity instanceof MCH_EntityUavStation)) {
            return;
        }
        final MCH_UavPacketStatus status = new MCH_UavPacketStatus();
        status.readData(data);
        if (!status.valid) {
            return;
        }
        final MCH_EntityUavStation station = (MCH_EntityUavStation)player.ridingEntity;
        if (station.isDead || station.riddenByEntity != player) {
            return;
        }
        // The GUI permits offsets in [-50, 50].  Enforce the same bounds on
        // the server instead of accepting arbitrary integer coordinates.
        final int x = clampOffset(status.posUavX);
        final int y = clampOffset(status.posUavY);
        final int z = clampOffset(status.posUavZ);
        station.setUavPosition(x, y, z);
        if (status.continueControl) {
            final MCH_EntityAircraft aircraft = station.getLastControlAircraft();
            if (aircraft != null && !aircraft.isDead && aircraft.isUAV()
                    && aircraft.checkTeam(player)
                    && aircraft.getRiddenByEntity() == null
                    && (aircraft.getUavStation() == null || aircraft.getUavStation() == station)) {
                station.controlLastAircraft((Entity)player);
            }
        }
    }

    private static int clampOffset(final int value) {
        return Math.max(-50, Math.min(50, value));
    }
}
