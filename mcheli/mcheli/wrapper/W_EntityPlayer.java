//Deobfuscated with https://github.com/SimplyProgrammer/Minecraft-Deobfuscator3000 using mappings "D:\mcp_stable-12-1.7.10"!

//Decompiled by Procyon!

package mcheli.wrapper;

import net.minecraft.world.*;
import net.minecraft.entity.*;
import net.minecraft.entity.player.*;
import net.minecraft.util.*;
import net.minecraft.item.*;
import net.minecraft.entity.item.*;
import cpw.mods.fml.common.*;

public abstract class W_EntityPlayer extends EntityPlayer
{
    public W_EntityPlayer(final World par1World, final EntityPlayer player) {
        super(par1World, player.getGameProfile());
    }
    
    public static void closeScreen(final Entity p) {
        if (p != null) {
            if (p.worldObj.isRemote) {
                W_EntityPlayerSP.closeScreen(p);
            }
            else if (p instanceof EntityPlayerMP) {
                ((EntityPlayerMP)p).closeScreen();
            }
        }
    }
    
    public static boolean hasItem(final EntityPlayer player, final Item item) {
        return item != null && player.inventory.hasItem(item);
    }
    
    public static boolean consumeInventoryItem(final EntityPlayer player, final Item item) {
        return item != null && player.inventory.consumeInventoryItem(item);
    }
    
    public static void addChatMessage(final EntityPlayer player, final String s) {
        player.addChatMessage((IChatComponent)new ChatComponentText(s));
    }
    
    public static EntityItem dropPlayerItemWithRandomChoice(final EntityPlayer player, final ItemStack item, final boolean b1, final boolean b2) {
        return player.func_146097_a(item, b1, b2);
    }
    
    public static boolean isPlayer(final Entity entity) {
        return entity instanceof EntityPlayer;
    }

    private static final String[] ITEM_IN_USE_FIELDS = { "itemInUse", "field_71074_e" };
    private static final String[] ITEM_IN_USE_COUNT_FIELDS = { "itemInUseCount", "field_71072_f" };

    /**
     * Returns the elapsed item-use time on either physical side.
     *
     * EntityPlayer's item-use accessors are client-only in 1.7.10, while its
     * backing fields are private.  Reading those fields through FML's
     * reflection helper keeps this method usable by dedicated-server packet
     * handlers without calling a stripped client method.  Both the MCP and
     * SRG names are supplied because development and production use different
     * names.  Any lookup or type failure fails closed to zero.
     */
    public static int getItemUseDuration(final EntityPlayer player, final ItemStack stack) {
        if (player == null || stack == null || player.worldObj == null) {
            return 0;
        }
        try {
            final ItemStack inUse = (ItemStack)ObfuscationReflectionHelper.getPrivateValue(
                    (Class)EntityPlayer.class, (Object)player, ITEM_IN_USE_FIELDS);
            final Integer count = (Integer)ObfuscationReflectionHelper.getPrivateValue(
                    (Class)EntityPlayer.class, (Object)player, ITEM_IN_USE_COUNT_FIELDS);
            if (inUse != stack || count == null || count.intValue() <= 0) {
                return 0;
            }
            return Math.max(0, stack.getMaxItemUseDuration() - count.intValue());
        }
        catch (Exception ex) {
            return 0;
        }
    }
}
