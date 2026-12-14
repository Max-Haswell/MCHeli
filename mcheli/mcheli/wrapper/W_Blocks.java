//Deobfuscated with https://github.com/SimpleProgrammer/Minecraft-Deobfuscator3000 using mappings "D:\mcp_stable-12-1.7.10"!

//Decompiled by Procyon!

package mcheli.wrapper;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;

/**
 * Convenience facade over {@link Blocks}. Blocks cannot be instantiated
 * directly (each Block registers itself with a numeric id), so this class only
 * re-exports the blocks the mod refers to.
 */
public class W_Blocks
{
    public static final Block air = Blocks.air;
    public static final Block cake = Blocks.cake;
    public static final Block cobblestone = Blocks.cobblestone;
    public static final Block fire = Blocks.fire;
    public static final Block obsidian = Blocks.obsidian;
    public static final Block snow_layer = Blocks.snow_layer;
    public static final Block stone = Blocks.stone;
    public static final Block water = Blocks.water;
    public static final Block waterlily = Blocks.waterlily;
}
