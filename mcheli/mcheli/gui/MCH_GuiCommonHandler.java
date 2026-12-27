//Deobfuscated with https://github.com/SimplyProgrammer/Minecraft-Deobfuscator3000 using mappings "D:\mcp_stable-12-1.7.10"!

//Decompiled by Procyon!

package mcheli.gui;

import cpw.mods.fml.common.network.*;
import net.minecraft.entity.player.*;
import net.minecraft.world.*;
import net.minecraft.server.*;
import mcheli.*;
import mcheli.uav.*;
import mcheli.aircraft.*;
import mcheli.block.*;
import mcheli.multiplay.*;

public class MCH_GuiCommonHandler implements IGuiHandler
{
    public static final int GUIID_UAV_STATION = 0;
    public static final int GUIID_AIRCRAFT = 1;
    public static final int GUIID_CONFG = 2;
    public static final int GUIID_INVENTORY = 3;
    public static final int GUIID_DRAFTING = 4;
    public static final int GUIID_MULTI_MNG = 5;
    
    public Object getServerGuiElement(final int id, final EntityPlayer player, final World world, final int x, final int y, final int z) {
        if (player == null || world == null) {
            return null;
        }
        MCH_Lib.DbgLog(world, "MCH_GuiCommonHandler.getServerGuiElement ID=%d (%d, %d, %d)", id, x, y, z);
        switch (id) {
            case 0: {
                if (player.ridingEntity instanceof MCH_EntityUavStation) {
                    final MCH_EntityUavStation station = (MCH_EntityUavStation)player.ridingEntity;
                    if (station.riddenByEntity == player) {
                        return new MCH_ContainerUavStation(player.inventory, station);
                    }
                }
                break;
            }
            case 1: {
                MCH_EntityAircraft ac = null;
                if (player.ridingEntity instanceof MCH_EntityAircraft) {
                    ac = (MCH_EntityAircraft)player.ridingEntity;
                }
                else if (player.ridingEntity instanceof MCH_EntityUavStation) {
                    ac = ((MCH_EntityUavStation)player.ridingEntity).getControlAircract();
                }
                if (ac != null && (ac.isPilot(player)
                        || MCH_AircraftPacketHandler.isUavOperator(player, ac))) {
                    return new MCH_AircraftGuiContainer(player, ac);
                }
                break;
            }
            case 2: {
                // This GUI is reached from MCH_AircraftGui, not from an
                // arbitrary client-supplied GUI id.
                if (player.openContainer instanceof MCH_AircraftGuiContainer) {
                    return new MCH_ConfigGuiContainer(player);
                }
                break;
            }
            case 4: {
                final MCH_DraftingTableGuiContainer container = new MCH_DraftingTableGuiContainer(player, x, y, z);
                // Do not create a server container for an arbitrary position.
                // The block and distance checks are also repeated by the
                // packet handler before any recipe is consumed.
                return container.canInteractWith(player) ? container : null;
            }
            case 5: {
                final MinecraftServer server = MinecraftServer.getServer();
                if (server == null) {
                    break;
                }
                if (server.isSinglePlayer()) {
                    final MCH_Config config = MCH_MOD.config;
                    if (!MCH_Config.DebugLog) {
                        break;
                    }
                }
                return new MCH_ContainerScoreboard(player);
            }
        }
        return null;
    }
    
    public Object getClientGuiElement(final int id, final EntityPlayer player, final World world, final int x, final int y, final int z) {
        MCH_Lib.DbgLog(world, "MCH_GuiCommonHandler.getClientGuiElement ID=%d (%d, %d, %d)", id, x, y, z);
        switch (id) {
            case 0: {
                if (player.ridingEntity instanceof MCH_EntityUavStation) {
                    return new MCH_GuiUavStation(player.inventory, (MCH_EntityUavStation)player.ridingEntity);
                }
                break;
            }
            case 1: {
                MCH_EntityAircraft ac = null;
                if (player.ridingEntity instanceof MCH_EntityAircraft) {
                    ac = (MCH_EntityAircraft)player.ridingEntity;
                }
                else if (player.ridingEntity instanceof MCH_EntityUavStation) {
                    ac = ((MCH_EntityUavStation)player.ridingEntity).getControlAircract();
                }
                if (ac != null) {
                    return new MCH_AircraftGui(player, ac);
                }
                break;
            }
            case 2: {
                return new MCH_ConfigGui(player);
            }
            case 4: {
                return new MCH_DraftingTableGui(player, x, y, z);
            }
            case 5: {
                return new MCH_GuiScoreboard(player);
            }
        }
        return null;
    }
}
