//Deobfuscated with https://github.com/SimplyProgrammer/Minecraft-Deobfuscator3000 using mappings "D:\mcp_stable-12-1.7.10"!

//Decompiled by Procyon!

package mcheli.wrapper;

import net.minecraft.item.*;
import net.minecraft.block.*;

public class W_Item extends Item
{
    public W_Item(final int par1) {
    }
    
    public W_Item() {
    }
    
    public static int getIdFromItem(final Item i) {
        return (i == null) ? 0 : W_Item.itemRegistry.getIDForObject((Object)i);
    }
    
    /**
     * 1.7.10 declares Item#setTextureName(String) as protected, so every
     * call made through an Item-typed reference (e.g. from MCH_MOD) has to go
     * through one of the public helpers below.
     */
    public static Item setTextureName(final Item item, final String name) {
        return item.setTextureName(name);
    }

    /**
     * Item#setMaxDamage(int) and Item#getMaxDamage() are protected in 1.7.10.
     * These helpers are only a convenience for the mod's own item classes,
     * which already inherit the protected setter - external callers use the
     * (public) getter through {@link #getMaxDamageOf(Item)}.
     */
    public static Item setMaxDamageOf(final W_Item item, final int damage) {
        return item.setMaxDamage(damage);
    }

    public static int getMaxDamageOf(final Item item) {
        return item.getMaxDamage();
    }

    public static Item setMaxStackSizeOf(final Item item, final int size) {
        return item.setMaxStackSize(size);
    }

    public static Item setFull3DOf(final Item item) {
        return item.setFull3D();
    }

    public Item setTexture(final String par1Str) {
        this.setTextureName(W_MOD.DOMAIN + ":" + par1Str);
        return this;
    }
    
    public static Item getItemById(final int i) {
        return Item.getItemById(i);
    }
    
    public static Item getItemByName(String nm) {
        if (nm.indexOf(58) < 0) {
            nm = "minecraft:" + nm;
        }
        return (Item)Item.itemRegistry.getObject(nm);
    }
    
    public static String getNameForItem(final Item item) {
        return Item.itemRegistry.getNameForObject((Object)item);
    }
    
    public static Item getItemFromBlock(final Block block) {
        return Item.getItemFromBlock(block);
    }
}
