//Deobfuscated with https://github.com/SimplyProgrammer/Minecraft-Deobfuscator3000 using mappings "D:\mcp_stable-12-1.7.10"!

//Decompiled by Procyon!

package mcheli.multiplay;

import mcheli.*;
import com.google.common.io.*;
import java.io.*;
import mcheli.wrapper.*;

public class MCH_PacketIndMultiplayCommand extends MCH_Packet
{
    public int CmdID;
    public String CmdStr;
    public boolean valid;
    
    public MCH_PacketIndMultiplayCommand() {
        this.CmdID = -1;
        this.valid = false;
    }
    
    public int getMessageID() {
        return 536873088;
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
    
    public static void send(final int cmd_id, final String str) {
        if (cmd_id <= 0) {
            return;
        }
        final MCH_PacketIndMultiplayCommand s = new MCH_PacketIndMultiplayCommand();
        s.CmdID = cmd_id;
        s.CmdStr = str;
        W_Network.sendToServer((W_PacketBase)s);
    }
}
