//Deobfuscated with https://github.com/SimplyProgrammer/Minecraft-Deobfuscator3000 using mappings "D:\mcp_stable-12-1.7.10"!

//Decompiled by Procyon!

package mcheli.block;

import net.minecraft.item.*;
import com.google.common.io.*;
import java.io.*;
import java.util.*;
import net.minecraft.item.crafting.*;
import mcheli.*;
import mcheli.wrapper.*;

public class MCH_DraftingTableCreatePacket extends MCH_Packet
{
    public Item outputItem;
    public int outputMetadata;
    public Map<String, Integer> map;
    public boolean valid;
    
    public MCH_DraftingTableCreatePacket() {
        this.valid = false;
        this.outputMetadata = 0;
        this.map = new HashMap<String, Integer>();
    }
    
    @Override
    public int getMessageID() {
        return 537395216;
    }
    
    @Override
    public void readData(final ByteArrayDataInput data) {
        this.valid = false;
        try {
            final ItemStack output = parseItemStackKey(readString(data));
            if (output == null) {
                throw new IOException("Unknown recipe output");
            }
            this.outputItem = output.getItem();
            this.outputMetadata = output.getMetadata();
            final int size = data.readUnsignedByte();
            if (size > 32) {
                throw new IOException("Too many recipe ingredients");
            }
            for (int i = 0; i < size; ++i) {
                final ItemStack ingredient = parseItemStackKey(readString(data));
                final int num = data.readUnsignedByte();
                if (ingredient == null || num == 0 || num > 127) {
                    throw new IOException("Invalid recipe ingredient");
                }
                final String key = MCH_Lib.getItemStackKey(ingredient);
                if (key.length() == 0 || this.map.containsKey(key)) {
                    throw new IOException("Unknown or duplicate recipe ingredient");
                }
                this.map.put(key, num);
            }
            this.valid = true;
        }
        catch (Exception ex) {
            // Do not leave a partial output/map that could be interpreted as a
            // valid recipe after a truncated or malformed packet.
            this.valid = false;
            this.outputItem = null;
            this.outputMetadata = 0;
            this.map.clear();
        }
    }

    private static String readString(final ByteArrayDataInput data) throws IOException {
        // ByteArrayDataInput has no available() method.  Reading the unsigned
        // length and then readFully is bounded by the cap below; truncated
        // input is rejected by the caller's exception handler.
        final int length = data.readUnsignedShort();
        if (length > 512) {
            throw new IOException("Invalid string length");
        }
        final byte[] encoded = new byte[length + 2];
        encoded[0] = (byte)(length >>> 8);
        encoded[1] = (byte)length;
        data.readFully(encoded, 2, length);
        return new DataInputStream(new ByteArrayInputStream(encoded)).readUTF();
    }
    
    private static ItemStack parseItemStackKey(final String value) throws IOException {
        if (value == null || value.length() == 0) {
            throw new IOException("Empty item key");
        }
        String itemName = value;
        int metadata = 0;
        final int separator = value.lastIndexOf('#');
        if (separator >= 0) {
            itemName = value.substring(0, separator);
            try {
                metadata = Integer.parseInt(value.substring(separator + 1));
            }
            catch (NumberFormatException ex) {
                throw new IOException("Invalid item metadata", ex);
            }
        }
        if (itemName.length() == 0 || metadata < 0 || metadata > Short.MAX_VALUE) {
            throw new IOException("Invalid item key");
        }
        final Item item = W_Item.getItemByName(itemName);
        if (item == null) {
            throw new IOException("Unknown item");
        }
        return new ItemStack(item, 1, metadata);
    }

    @Override
    public void writeData(final DataOutputStream dos) {
        try {
            if (this.outputItem == null || this.outputMetadata < 0 || this.outputMetadata > Short.MAX_VALUE) {
                throw new IOException("Invalid recipe output");
            }
            dos.writeUTF(MCH_Lib.getItemStackKey(new ItemStack(this.outputItem, 1, this.outputMetadata)));
            dos.writeByte(this.map.size());
            for (final String key : this.map.keySet()) {
                final Integer count = this.map.get(key);
                if (key == null || count == null || count.intValue() <= 0 || count.intValue() > 127) {
                    throw new IOException("Invalid recipe ingredient");
                }
                dos.writeUTF(key);
                dos.writeByte(count.byteValue());
            }
        }
        catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    public static void send(final IRecipe recipe) {
        if (recipe != null) {
            final MCH_DraftingTableCreatePacket s = new MCH_DraftingTableCreatePacket();
            s.outputItem = ((recipe.getRecipeOutput() != null) ? recipe.getRecipeOutput().getItem() : null);
            s.outputMetadata = ((recipe.getRecipeOutput() != null) ? recipe.getRecipeOutput().getMetadata() : 0);
            if (s.outputItem != null && s.outputMetadata >= 0 && s.outputMetadata <= Short.MAX_VALUE) {
                s.map = MCH_Lib.getRecipeMapFromRecipe(recipe);
                if (s.map.size() > 0 && s.map.size() <= 32) {
                    boolean countsValid = true;
                    for (final Integer count : s.map.values()) {
                        if (count == null || count.intValue() <= 0 || count.intValue() > 127) {
                            countsValid = false;
                            break;
                        }
                    }
                    if (countsValid) {
                        W_Network.sendToServer(s);
                    }
                }
            }
            MCH_Lib.DbgLog(true, "MCH_DraftingTableCreatePacket.send outputItem = " + s.outputItem, new Object[0]);
        }
    }
}
