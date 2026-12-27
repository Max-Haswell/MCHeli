//Deobfuscated with https://github.com/SimplyProgrammer/Minecraft-Deobfuscator3000 using mappings "D:\mcp_stable-12-1.7.10"!

//Decompiled by Procyon!

package mcheli.command;

import mcheli.*;
import com.google.common.io.*;
import java.io.*;
import mcheli.wrapper.*;

public class MCH_PacketCommandSave extends MCH_Packet
{
    public String str;
    public boolean valid;
    
    public MCH_PacketCommandSave() {
        this.str = "";
        this.valid = false;
    }
    
    @Override
    public int getMessageID() {
        return 536873729;
    }
    
    @Override
    public void readData(final ByteArrayDataInput data) {
        this.valid = false;
        try {
            this.str = readString(data, 512);
            this.valid = true;
        }
        catch (Exception e) {
            this.str = "";
        }
    }
    
    @Override
    public void writeData(final DataOutputStream dos) {
        try {
            dos.writeUTF(this.str);
        }
        catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    public static void send(final String cmd) {
        final MCH_PacketCommandSave s = new MCH_PacketCommandSave();
        s.str = cmd;
        W_Network.sendToServer(s);
    }
}
