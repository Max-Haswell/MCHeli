//Deobfuscated with https://github.com/SimplyProgrammer/Minecraft-Deobfuscator3000 using mappings "D:\mcp_stable-12-1.7.10"!

//Decompiled by Procyon!

package mcheli.uav;

import net.minecraft.inventory.*;
import net.minecraft.entity.player.*;
import net.minecraft.item.*;

public class MCH_ContainerUavStation extends Container
{
    protected MCH_EntityUavStation uavStation;
    
    public MCH_ContainerUavStation(final InventoryPlayer inventoryPlayer, final MCH_EntityUavStation te) {
        this.uavStation = te;
        this.addSlotToContainer(new Slot((IInventory)this.uavStation, 0, 20, 20));
        this.bindPlayerInventory(inventoryPlayer);
    }
    
    public boolean canInteractWith(final EntityPlayer player) {
        return player != null && this.uavStation.riddenByEntity == player
                && player.getDistanceSqToEntity(this.uavStation) <= 64.0
                && this.uavStation.isUseableByPlayer(player);
    }

    public ItemStack transferStackInSlot(final EntityPlayer player, final int slot) {
        // Shift-click support was not implemented by the original container.
        // Keep that behavior while rejecting malformed slot requests.
        return null;
    }
    
    public void onCraftMatrixChanged(final IInventory par1IInventory) {
        super.onCraftMatrixChanged(par1IInventory);
    }
    
    protected void bindPlayerInventory(final InventoryPlayer inventoryPlayer) {
        for (int i = 0; i < 3; ++i) {
            for (int j = 0; j < 9; ++j) {
                this.addSlotToContainer(new Slot((IInventory)inventoryPlayer, 9 + (j + i * 9), 8 + j * 18, 84 + i * 18));
            }
        }
        for (int i = 0; i < 9; ++i) {
            this.addSlotToContainer(new Slot((IInventory)inventoryPlayer, i, 8 + i * 18, 142));
        }
    }
    
}
