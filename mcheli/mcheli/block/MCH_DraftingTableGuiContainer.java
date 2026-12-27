//Deobfuscated with https://github.com/SimplyProgrammer/Minecraft-Deobfuscator3000 using mappings "D:\mcp_stable-12-1.7.10"!

//Decompiled by Procyon!

package mcheli.block;

import net.minecraft.entity.player.*;
import net.minecraft.inventory.*;
import net.minecraft.block.*;
import mcheli.wrapper.*;
import net.minecraft.item.*;
import mcheli.*;
import mcheli.helicopter.*;
import mcheli.plane.*;
import mcheli.vehicle.*;
import mcheli.tank.*;
import net.minecraft.item.crafting.*;
import java.util.*;

public class MCH_DraftingTableGuiContainer extends Container
{
    public final EntityPlayer player;
    public final int posX;
    public final int posY;
    public final int posZ;
    public final int outputSlotIndex;
    private IInventory outputSlot;
    
    public MCH_DraftingTableGuiContainer(final EntityPlayer player, final int posX, final int posY, final int posZ) {
        this.outputSlot = (IInventory)new InventoryCraftResult();
        this.player = player;
        this.posX = posX;
        this.posY = posY;
        this.posZ = posZ;
        for (int y = 0; y < 3; ++y) {
            for (int x = 0; x < 9; ++x) {
                this.addSlotToContainer(new Slot((IInventory)player.inventory, 9 + x + y * 9, 30 + x * 18, 140 + y * 18));
            }
        }
        for (int x2 = 0; x2 < 9; ++x2) {
            this.addSlotToContainer(new Slot((IInventory)player.inventory, x2, 30 + x2 * 18, 198));
        }
        // outputSlotIndex is the container slot used by the GUI and by
        // getSlot(...).  The inventory index passed to Slot is separate:
        // InventoryCraftResult contains exactly one slot (index 0).
        this.outputSlotIndex = this.inventorySlots.size();
        final Slot a = new Slot(this.outputSlot, 0, 178, 90) {
            public boolean isItemValid(final ItemStack par1ItemStack) {
                return false;
            }
        };
        this.addSlotToContainer(a);
        MCH_Lib.DbgLog(player.worldObj, "MCH_DraftingTableGuiContainer.MCH_DraftingTableGuiContainer", new Object[0]);
    }
    
    public void detectAndSendChanges() {
        super.detectAndSendChanges();
    }
    
    public boolean canInteractWith(final EntityPlayer player) {
        if (player == null || player != this.player) {
            return false;
        }
        final Block block = W_WorldFunc.getBlock(player.worldObj, this.posX, this.posY, this.posZ);
        return (W_Block.isEqual(block, (Block)MCH_MOD.blockDraftingTable) || W_Block.isEqual(block, (Block)MCH_MOD.blockDraftingTableLit)) && player.getDistanceSq((double)this.posX, (double)this.posY, (double)this.posZ) <= 144.0;
    }
    
    public ItemStack transferStackInSlot(final EntityPlayer player, final int slotIndex) {
        if (player == null || player != this.player || slotIndex < 0 || slotIndex >= this.inventorySlots.size()) {
            return null;
        }
        ItemStack itemstack = null;
        final Slot slot = (Slot)this.inventorySlots.get(slotIndex);
        if (slot != null && slot.getHasStack()) {
            final ItemStack itemstack2 = slot.getStack();
            itemstack = itemstack2.copy();
            if (slotIndex != this.outputSlotIndex) {
                return null;
            }
            if (!this.mergeItemStack(itemstack2, 0, 36, true)) {
                return null;
            }
            slot.onSlotChange(itemstack2, itemstack);
            if (itemstack2.stackSize == 0) {
                slot.putStack((ItemStack)null);
            }
            else {
                slot.onSlotChanged();
            }
            if (itemstack2.stackSize == itemstack.stackSize) {
                return null;
            }
            slot.onPickupFromSlot(player, itemstack2);
        }
        return itemstack;
    }
    
    public void onContainerClosed(final EntityPlayer player) {
        super.onContainerClosed(player);
        if (!player.worldObj.isRemote) {
            final ItemStack itemstack = this.getSlot(this.outputSlotIndex).getStack();
            if (itemstack != null) {
                // Clear before dropping so a repeated close notification cannot
                // duplicate the result.
                this.getSlot(this.outputSlotIndex).putStack((ItemStack)null);
                W_EntityPlayer.dropPlayerItemWithRandomChoice(player, itemstack, false, false);
            }
        }
        MCH_Lib.DbgLog(player.worldObj, "MCH_DraftingTableGuiContainer.onContainerClosed", new Object[0]);
    }
    
    public void createRecipeItem(final Item outputItem, final int outputMetadata, final Map<String, Integer> map) {
        final boolean isCreativeMode = this.player.capabilities.isCreativeMode;
        if (this.getSlot(this.outputSlotIndex).getHasStack()) {
            MCH_Lib.DbgLog(this.player.worldObj, "MCH_DraftingTableGuiContainer.createRecipeItem:OutputSlot is not empty", new Object[0]);
            return;
        }
        if (outputItem == null || outputMetadata < 0 || outputMetadata > Short.MAX_VALUE) {
            MCH_Lib.DbgLog(this.player.worldObj, "Error:MCH_DraftingTableGuiContainer.createRecipeItem:invalid output", new Object[0]);
            return;
        }
        if (map == null || map.size() <= 0) {
            MCH_Lib.DbgLog(this.player.worldObj, "Error:MCH_DraftingTableGuiContainer.createRecipeItem:map is null : " + map, new Object[0]);
            return;
        }
        final ItemStack itemStack = new ItemStack(outputItem, 1, outputMetadata);
        boolean result = false;
        IRecipe recipe = null;
        final MCH_IRecipeList[] arr$;
        final MCH_IRecipeList[] recipeLists = arr$ = new MCH_IRecipeList[] { MCH_ItemRecipe.getInstance(), (MCH_IRecipeList)MCH_HeliInfoManager.getInstance(), (MCH_IRecipeList)MCP_PlaneInfoManager.getInstance(), (MCH_IRecipeList)MCH_VehicleInfoManager.getInstance(), (MCH_IRecipeList)MCH_TankInfoManager.getInstance() };
        for (final MCH_IRecipeList rl : arr$) {
            final int index = this.searchRecipeFromList(rl, itemStack);
            if (index >= 0) {
                recipe = this.isValidRecipe(rl, itemStack, index, map);
                if (recipe != null) {
                    break;
                }
            }
        }
        if (recipe != null && (isCreativeMode || MCH_Lib.canPlayerCreateItem(recipe, this.player.inventory))) {
            // The packet map selects a recipe, but it is never an authority for
            // inventory consumption.  Consume the server-side recipe exactly.
            final List<ItemStack> ingredients = MCH_Lib.getRecipeIngredients(recipe);
            final boolean consumed = isCreativeMode || (ingredients != null && consumeIngredients(ingredients));
            if (consumed) {
                this.getSlot(this.outputSlotIndex).putStack(recipe.getRecipeOutput().copy());
                result = true;
            }
        }
        MCH_Lib.DbgLog(this.player.worldObj, "MCH_DraftingTableGuiContainer:Result=" + result + ":Recipe=" + recipe + " :" + outputItem.getUnlocalizedName() + ": map=" + map, new Object[0]);
    }
    
    private boolean consumeIngredients(final List<ItemStack> ingredients) {
        final InventoryPlayer inventory = this.player.inventory;
        final int size = inventory.getSizeInventory();
        final ItemStack[] backup = new ItemStack[size];
        for (int i = 0; i < size; ++i) {
            final ItemStack stack = inventory.getStackInSlot(i);
            backup[i] = stack == null ? null : stack.copy();
        }
        for (final ItemStack required : ingredients) {
            if (!MCH_Lib.consumeIngredient(inventory, required)) {
                for (int slot = 0; slot < size; ++slot) {
                    inventory.setInventorySlotContents(slot, backup[slot]);
                }
                return false;
            }
        }
        return true;
    }

    public IRecipe isValidRecipe(final MCH_IRecipeList list, final ItemStack itemStack, final int startIndex, final Map<String, Integer> map) {
        for (int index = startIndex; index >= 0 && index < list.getRecipeListSize(); ++index) {
            final IRecipe recipe = list.getRecipe(index);
            if (recipe == null) {
                continue;
            }
            final ItemStack output = recipe.getRecipeOutput();
            if (output == null || output.getItem() == null || !itemStack.isItemEqual(output)) {
                continue;
            }
            final Map<String, Integer> mapRecipe = MCH_Lib.getRecipeMapFromRecipe(recipe);
            // The client may choose between recipes with the same output, but
            // it cannot omit ingredients or inflate/deflate their counts.
            if (mapRecipe.equals(map)
                    && (this.player.capabilities.isCreativeMode || MCH_Lib.canPlayerCreateItem(recipe, this.player.inventory))) {
                return recipe;
            }
        }
        return null;
    }
    
    public int searchRecipeFromList(final MCH_IRecipeList list, final ItemStack item) {
        for (int i = 0; i < list.getRecipeListSize(); ++i) {
            final IRecipe recipe = list.getRecipe(i);
            if (recipe != null && recipe.getRecipeOutput() != null && recipe.getRecipeOutput().getItem() != null && recipe.getRecipeOutput().isItemEqual(item)) {
                return i;
            }
        }
        return -1;
    }
}
