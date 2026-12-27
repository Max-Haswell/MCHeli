//Deobfuscated with https://github.com/SimplyProgrammer/Minecraft-Deobfuscator3000 using mappings "D:\mcp_stable-12-1.7.10"!

//Decompiled by Procyon!

package mcheli;

import mcheli.wrapper.*;
import com.google.common.io.*;
import net.minecraft.entity.player.*;
import mcheli.multiplay.*;
import mcheli.command.*;
import mcheli.tool.*;
import mcheli.helicopter.*;
import mcheli.aircraft.*;
import mcheli.gltd.*;
import mcheli.plane.*;
import mcheli.tank.*;
import mcheli.lweapon.*;
import mcheli.vehicle.*;
import mcheli.uav.*;
import mcheli.block.*;

public class MCH_PacketHandler extends W_PacketHandler
{
    @Override
    public void onPacket(final ByteArrayDataInput data, final EntityPlayer entityPlayer) {
        if (entityPlayer == null || entityPlayer.worldObj == null || data == null) {
            return;
        }
        final int msgid = this.getMessageId(data);
        // Message IDs use MSGID_SERVER for server-originated notifications and
        // MSGID_CLIENT for client requests.  The SimpleNetworkWrapper channel
        // itself is registered in both directions, so dispatch must enforce the
        // direction as well; otherwise a client can invoke a server-only handler
        // (and vice versa) by replaying a captured packet.
        if (!isValidPacketDirection(msgid, entityPlayer.worldObj.isRemote)) {
            return;
        }
        switch (msgid) {
            default: {
                MCH_Lib.DbgLog(entityPlayer.worldObj, "MCH_PacketHandler.onPacket invalid MSGID=0x%X(%d)", new Object[] { msgid, msgid });
                break;
            }
            case 268437520: {
                MCH_CommonPacketHandler.onPacketEffectExplosion(entityPlayer, data);
                break;
            }
            case 536872992: {
                MCH_CommonPacketHandler.onPacketIndOpenScreen(entityPlayer, data);
                break;
            }
            case 268437568: {
                MCH_CommonPacketHandler.onPacketNotifyServerSettings(entityPlayer, data);
                break;
            }
            case 536873984: {
                MCH_CommonPacketHandler.onPacketNotifyLock(entityPlayer, data);
                break;
            }
            case 536873088: {
                MCH_MultiplayPacketHandler.onPacket_Command(entityPlayer, data);
                break;
            }
            case 268437761: {
                MCH_MultiplayPacketHandler.onPacket_NotifySpotedEntity(entityPlayer, data);
                break;
            }
            case 268437762: {
                MCH_MultiplayPacketHandler.onPacket_NotifyMarkPoint(entityPlayer, data);
                break;
            }
            case 536873472: {
                MCH_MultiplayPacketHandler.onPacket_LargeData(entityPlayer, data);
                break;
            }
            case 536873473: {
                MCH_MultiplayPacketHandler.onPacket_ModList(entityPlayer, data);
                break;
            }
            case 268438032: {
                MCH_MultiplayPacketHandler.onPacket_IndClient(entityPlayer, data);
                break;
            }
            case 268438272: {
                MCH_CommandPacketHandler.onPacketTitle(entityPlayer, data);
                break;
            }
            case 536873729: {
                MCH_CommandPacketHandler.onPacketSave(entityPlayer, data);
                break;
            }
            case 536873216: {
                MCH_ToolPacketHandler.onPacket_IndSpotEntity(entityPlayer, data);
                break;
            }
            case 536879120: {
                MCH_HeliPacketHandler.onPacket_PlayerControl(entityPlayer, data);
                break;
            }
            case 536875104: {
                MCH_AircraftPacketHandler.onPacketStatusRequest(entityPlayer, data);
                break;
            }
            case 268439649: {
                MCH_AircraftPacketHandler.onPacketStatusResponse(entityPlayer, data);
                break;
            }
            case 536875024: {
                MCH_AircraftPacketHandler.onPacketSeatListRequest(entityPlayer, data);
                break;
            }
            case 268439569: {
                MCH_AircraftPacketHandler.onPacketSeatListResponse(entityPlayer, data);
                break;
            }
            case 536875040: {
                MCH_AircraftPacketHandler.onPacket_PlayerControl(entityPlayer, data);
                break;
            }
            case 268439600: {
                MCH_AircraftPacketHandler.onPacketNotifyTVMissileEntity(entityPlayer, data);
                break;
            }
            case 536875072: {
                MCH_AircraftPacketHandler.onPacket_ClientSetting(entityPlayer, data);
                break;
            }
            case 268439632: {
                MCH_AircraftPacketHandler.onPacketOnMountEntity(entityPlayer, data);
                break;
            }
            case 268439601: {
                MCH_AircraftPacketHandler.onPacketNotifyWeaponID(entityPlayer, data);
                break;
            }
            case 268439602: {
                MCH_AircraftPacketHandler.onPacketNotifyHitBullet(entityPlayer, data);
                break;
            }
            case 536875059: {
                MCH_AircraftPacketHandler.onPacketIndReload(entityPlayer, data);
                break;
            }
            case 536875062: {
                MCH_AircraftPacketHandler.onPacketIndRotation(entityPlayer, data);
                break;
            }
            case 536875063: {
                MCH_AircraftPacketHandler.onPacketNotifyInfoReloaded(entityPlayer, data);
                break;
            }
            case 268439604: {
                MCH_AircraftPacketHandler.onPacketNotifyAmmoNum(entityPlayer, data);
                break;
            }
            case 536875061: {
                MCH_AircraftPacketHandler.onPacketIndNotifyAmmoNum(entityPlayer, data);
                break;
            }
            case 536887312: {
                MCH_GLTDPacketHandler.onPacket_GLTDPlayerControl(entityPlayer, data);
                break;
            }
            case 536903696: {
                MCP_PlanePacketHandler.onPacket_PlayerControl(entityPlayer, data);
                break;
            }
            case 537919504: {
                MCH_TankPacketHandler.onPacket_PlayerControl(entityPlayer, data);
                break;
            }
            case 536936464: {
                MCH_LightWeaponPacketHandler.onPacket_PlayerControl(entityPlayer, data);
                break;
            }
            case 537002000: {
                MCH_VehiclePacketHandler.onPacket_PlayerControl(entityPlayer, data);
                break;
            }
            case 537133072: {
                MCH_UavPacketHandler.onPacketUavStatus(entityPlayer, data);
                break;
            }
            case 537395216: {
                MCH_DraftingTablePacketHandler.onPacketCreate(entityPlayer, data);
                break;
            }
        }
    }
    
    private static boolean isValidPacketDirection(final int msgid, final boolean clientSide) {
        /*
         * The original protocol uses the two high bits as message categories,
         * not as a reliable transport direction.  In particular, IndClient,
         * IndNotifyAmmoNum and NotifyClientSetting are sent to the server but
         * carry the notification bit, while IndClient itself is sent to the
         * client.  Use the actual send/receive contracts instead of guessing
         * from the numeric ID.  clientSide is the side receiving the packet.
         */
        switch (msgid) {
            case MCH_Packet.MSGID_EFFECT_EXPLOSION:
            case MCH_Packet.MSGID_NOTIFY_SERVER_SETTINGS:
            case MCH_Packet.MSGID_NOTIFY_SPOTED_ENTITY:
            case MCH_Packet.MSGID_NOTIFY_MARK_POINT:
            case MCH_Packet.MSGID_IND_CLIENT:
            case MCH_Packet.MSGID_COMMAND_TITLE:
            case MCH_Packet.MSGID_SEAT_LIST_RESPONSE:
            case MCH_Packet.MSGID_NOTIFY_TVMISSILE:
            case MCH_Packet.MSGID_NOTIFY_WEAPON_ID:
            case MCH_Packet.MSGID_NOTIFY_HIT_BULLET:
            case MCH_Packet.MSGID_NOTIFY_AMMO_NUM:
            case MCH_Packet.MSGID_NOTIFY_MOUNT:
            case MCH_Packet.MSGID_STATUS_RESPONSE:
                return clientSide;

            case MCH_Packet.MSGID_IND_OPEN_SCREEN:
            case MCH_Packet.MSGID_IND_MULTIPLAY_COMMAND:
            case MCH_Packet.MSGID_IND_SPOT_ENTITY:
            case MCH_Packet.MSGID_LARGE_DATA:
            case MCH_Packet.MSGID_COMMAND_SAVE:
            case MCH_Packet.MSGID_SEAT_LIST_REQUEST:
            case MCH_Packet.MSGID_SEAT_PLAYER_CONTROL:
            case MCH_Packet.MSGID_IND_RELOAD:
            case MCH_Packet.MSGID_IND_NOTIFY_AMMO_NUM:
            case MCH_Packet.MSGID_IND_ROTATION:
            case MCH_Packet.MSGID_NOTIFY_INFO_RELOADED:
            case MCH_Packet.MSGID_NOTIFY_CLIENT_SETTING:
            case MCH_Packet.MSGID_STATUS_REQUEST:
            case MCH_Packet.MSGID_HELI_PLAYER_CONTROL:
            case MCH_Packet.MSGID_GLTD_PLAYER_CONTROL:
            case MCH_Packet.MSGID_PLANE_PLAYER_CONTROL:
            case MCH_Packet.MSGID_LW_PLAYER_CONTROL:
            case MCH_Packet.MSGID_VEHICLE_PLAYER_CONTROL:
            case MCH_Packet.MSGID_UAV_STATUS:
            case MCH_Packet.MSGID_DTABLE_CREATE:
            case MCH_Packet.MSGID_TANK_PLAYER_CONTROL:
                return !clientSide;

            case MCH_Packet.MSGID_NOTIFY_LOCK:
            case MCH_Packet.MSGID_MOD_LIST:
                // Both directions exist: lock alerts are requests and alerts,
                // and mod-list packets contain request chunks and responses.
                // Each receiving handler performs its own authorization.
                return true;
            default:
                return false;
        }
    }

    protected int getMessageId(final ByteArrayDataInput data) {
        try {
            return data.readInt();
        }
        catch (Exception e) {
            return 0;
        }
    }
}
