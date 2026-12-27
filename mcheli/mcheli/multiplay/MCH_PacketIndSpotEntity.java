//Deobfuscated with https://github.com/SimplyProgrammer/Minecraft-Deobfuscator3000 using mappings "D:\mcp_stable-12-1.7.10"!

//Decompiled by Procyon!

package mcheli.multiplay;

import mcheli.*;
import com.google.common.io.*;
import java.io.*;
import net.minecraft.entity.*;
import mcheli.wrapper.*;

public class MCH_PacketIndSpotEntity extends MCH_Packet
{
    public int targetFilter;
    public boolean valid;
    
    public MCH_PacketIndSpotEntity() {
        this.targetFilter = -1;
        this.valid = false;
    }
    
    public int getMessageID() {
        return 536873216;
    }
    
    public void readData(final ByteArrayDataInput data) {
        this.valid = false;
        try {
            this.targetFilter = data.readInt();
            this.valid = true;
        }
        catch (Exception e) {
            this.targetFilter = -1;
        }
    }
    
    public void writeData(final DataOutputStream dos) {
        try {
            dos.writeInt(this.targetFilter);
        }
        catch (Exception e2) {
            e2.printStackTrace();
        }
    }
    
    public static void send(final EntityLivingBase spoter, final int targetFilter) {
        final MCH_PacketIndSpotEntity s = new MCH_PacketIndSpotEntity();
        s.targetFilter = targetFilter;
        W_Network.sendToServer((W_PacketBase)s);
    }
}
