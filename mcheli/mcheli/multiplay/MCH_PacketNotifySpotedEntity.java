//Deobfuscated with https://github.com/SimplyProgrammer/Minecraft-Deobfuscator3000 using mappings "D:\mcp_stable-12-1.7.10"!

//Decompiled by Procyon!

package mcheli.multiplay;

import mcheli.*;
import com.google.common.io.*;
import java.io.*;
import net.minecraft.entity.player.*;
import mcheli.wrapper.*;

public class MCH_PacketNotifySpotedEntity extends MCH_Packet
{
    public int count;
    public int num;
    public int[] entityId;
    public boolean valid;
    private static final int MAX_ENTITY_COUNT = 300;
    
    public MCH_PacketNotifySpotedEntity() {
        this.valid = false;
        this.count = 0;
        this.num = 0;
        this.entityId = null;
    }
    
    public int getMessageID() {
        return 268437761;
    }
    
    public void readData(final ByteArrayDataInput data) {
        this.valid = false;
        try {
            this.count = data.readUnsignedShort();
            this.num = data.readUnsignedShort();
            if (this.num > MAX_ENTITY_COUNT || this.count > 30000) {
                throw new IOException("Invalid spotted entity counts");
            }
            this.entityId = new int[this.num];
            for (int i = 0; i < this.num; ++i) {
                this.entityId[i] = data.readInt();
            }
            this.valid = true;
        }
        catch (Exception e) {
            this.count = 0;
            this.num = 0;
            this.entityId = new int[0];
        }
    }
    
    public void writeData(final DataOutputStream dos) {
        try {
            final int count = this.entityId == null ? 0 : Math.max(0, Math.min(this.num, this.entityId.length));
            dos.writeShort(this.count);
            dos.writeShort(count);
            for (int i = 0; i < count; ++i) {
                dos.writeInt(this.entityId[i]);
            }
        }
        catch (Exception e2) {
            e2.printStackTrace();
        }
    }
    
    public static void send(final EntityPlayer player, int count, final int[] entityId) {
        if (player == null || entityId == null || entityId.length <= 0 || count <= 0) {
            return;
        }
        if (count > 30000) {
            count = 30000;
        }
        final MCH_PacketNotifySpotedEntity pkt = new MCH_PacketNotifySpotedEntity();
        pkt.count = count;
        pkt.num = entityId.length;
        if (pkt.num > 300) {
            pkt.num = 300;
        }
        if (pkt.num > entityId.length) {
            pkt.num = entityId.length;
        }
        pkt.entityId = entityId;
        W_Network.sendToPlayer((W_PacketBase)pkt, player);
    }
}
