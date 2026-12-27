//Deobfuscated with https://github.com/SimplyProgrammer/Minecraft-Deobfuscator3000 using mappings "D:\mcp_stable-12-1.7.10"!

//Decompiled by Procyon!

package mcheli.aircraft;

import mcheli.*;
import com.google.common.io.*;
import java.io.*;
import mcheli.wrapper.*;

public class MCH_PacketNotifyInfoReloaded extends MCH_Packet
{
    public int type;
    public boolean valid;
    
    public MCH_PacketNotifyInfoReloaded() {
        this.type = -1;
        this.valid = false;
    }
    
    @Override
    public int getMessageID() {
        return 536875063;
    }
    
    @Override
    public void readData(final ByteArrayDataInput data) {
        this.valid = false;
        try {
            this.type = data.readInt();
            this.valid = true;
        }
        catch (Exception e) {
            this.type = -1;
        }
    }
    
    @Override
    public void writeData(final DataOutputStream dos) {
        try {
            dos.writeInt(this.type);
        }
        catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    public static void sendRealodAc() {
        final MCH_PacketNotifyInfoReloaded s = new MCH_PacketNotifyInfoReloaded();
        s.type = 0;
        W_Network.sendToServer(s);
    }
    
    public static void sendRealodAllWeapon() {
        final MCH_PacketNotifyInfoReloaded s = new MCH_PacketNotifyInfoReloaded();
        s.type = 1;
        W_Network.sendToServer(s);
    }
}
