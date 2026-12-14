package mcheli.wrapper;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Loader;
import mcheli.MCH_Lib;
import java.lang.reflect.Method;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

/**
 * Hides technical blocks from NotEnoughItems without depending on it at build
 * time.
 * <p>
 * The lit drafting table is the switched-on state of the drafting table (the
 * block is toggled in place by sneak-clicking it), so it has no recipe and must
 * not show up as a separate NEI entry. It has to stay registered with an
 * ItemBlock, though: dropping the ItemBlock would renumber the automatically
 * assigned item ids of everything registered after it and break existing
 * worlds. So the entry is hidden from the item panel instead.
 * <p>
 * NEI is not a dependency of this mod, so it cannot be referenced directly: the
 * call to {@code codechicken.nei.api.API.hideItem} goes through reflection and
 * only runs on a client where NEI is actually installed. Everywhere else this
 * is a no-op.
 */
public final class W_NeiIntegration {

    private static final String NEI_API_CLASS = "codechicken.nei.api.API";
    private static final String NEI_MOD_ID = "NotEnoughItems";

    private W_NeiIntegration() {
    }

    /**
     * Removes the given blocks from NEI's item panel. Blocks that have no
     * associated item are skipped, since NEI works with item stacks.
     */
    public static void hideBlocks(final String modId, final Block... blocks) {
        if (blocks == null || blocks.length == 0) {
            return;
        }
        if (FMLCommonHandler.instance().getSide().isServer() || !Loader.isModLoaded(NEI_MOD_ID)) {
            return;
        }
        Method hideItem;
        try {
            final Class<?> api = Class.forName(NEI_API_CLASS);
            try {
                hideItem = api.getMethod("hideItem", ItemStack.class);
            }
            catch (NoSuchMethodException older) {
                // Very old NEI builds took an Item instead of an ItemStack.
                hideItem = api.getMethod("hideItem", Item.class);
            }
        }
        catch (Throwable t) {
            MCH_Lib.Log("[mcheli] NEI is installed but its API is not reachable, "
                    + "technical blocks stay visible in the item list (" + t + ")");
            return;
        }
        for (int i = 0; i < blocks.length; ++i) {
            final Block block = blocks[i];
            if (block == null) {
                continue;
            }
            final Item item = Item.getItemFromBlock(block);
            if (item == null) {
                continue;
            }
            try {
                if (hideItem.getParameterTypes()[0] == Item.class) {
                    hideItem.invoke(null, item);
                }
                else {
                    // WILDCARD_VALUE: the lit table stores its rotation in the
                    // metadata, so every variant has to be hidden.
                    hideItem.invoke(null, new ItemStack(item, 1, OreDictionary.WILDCARD_VALUE));
                }
            }
            catch (Throwable t) {
                MCH_Lib.Log("[mcheli] Could not hide " + modId + ":" + block.getUnlocalizedName()
                        + " from the NEI item list (" + t + ")");
            }
        }
    }
}
