//Deobfuscated with https://github.com/SimplyProgrammer/Minecraft-Deobfuscator3000 using mappings "D:\mcp_stable-12-1.7.10"!

//Decompiled by Procyon!

package mcheli.multiplay;

import mcheli.*;
import com.google.common.io.*;
import java.io.*;
import net.minecraft.entity.player.*;
import mcheli.wrapper.*;

public class MCH_PacketIndClient extends MCH_Packet
{
    public int CmdID;
    public String CmdStr;
    public boolean valid;
    
    public MCH_PacketIndClient() {
        this.CmdID = -1;
        this.valid = false;
    }
    
    public int getMessageID() {
        return 268438032;
    }
    
    public void readData(final ByteArrayDataInput data) {
        this.valid = false;
        try {
            this.CmdID = data.readInt();
            this.CmdStr = readString(data, 4096);
            this.valid = true;
        }
        catch (Exception e) {
            this.CmdID = -1;
            this.CmdStr = null;
        }
    }
    
    public void writeData(final DataOutputStream dos) {
        try {
            dos.writeInt(this.CmdID);
            dos.writeUTF(this.CmdStr);
        }
        catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    public static void send(final EntityPlayer player, final int cmd_id, final String str) {
        if (cmd_id <= 0) {
            return;
        }
        final MCH_PacketIndClient s = new MCH_PacketIndClient();
        s.CmdID = cmd_id;
        s.CmdStr = str;
        W_Network.sendToPlayer((W_PacketBase)s, player);
    }
}
