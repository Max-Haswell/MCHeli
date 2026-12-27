//Deobfuscated with https://github.com/SimplyProgrammer/Minecraft-Deobfuscator3000 using mappings "D:\mcp_stable-12-1.7.10"!

//Decompiled by Procyon!

package mcheli.block;

import net.minecraft.entity.player.*;
import com.google.common.io.*;
import mcheli.*;

public class MCH_DraftingTablePacketHandler
{
    public static void onPacketCreate(final EntityPlayer player, final ByteArrayDataInput data) {
        if (player == null || player.worldObj.isRemote) {
            return;
        }
        final MCH_DraftingTableCreatePacket packet = new MCH_DraftingTableCreatePacket();
        packet.readData(data);
        if (!packet.valid || !(player.openContainer instanceof MCH_DraftingTableGuiContainer)) {
            return;
        }
        final MCH_DraftingTableGuiContainer container = (MCH_DraftingTableGuiContainer)player.openContainer;
        MCH_Lib.DbgLog(false, "MCH_DraftingTablePacketHandler.onPacketCreate : true", new Object[0]);
        // A container belongs to one player and must still be next to its
        // drafting table when a create packet arrives.
        if (container.player == player && container.canInteractWith(player)) {
            container.createRecipeItem(packet.outputItem, packet.outputMetadata, packet.map);
        }
    }
}
