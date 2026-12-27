//Deobfuscated with https://github.com/SimplyProgrammer/Minecraft-Deobfuscator3000 using mappings "D:\mcp_stable-12-1.7.10"!

//Decompiled by Procyon!

package mcheli.uav;

import mcheli.*;
import com.google.common.io.*;
import java.io.*;

public class MCH_UavPacketStatus extends MCH_Packet
{
    public byte posUavX;
    public byte posUavY;
    public byte posUavZ;
    public boolean continueControl;
    public boolean valid;
    
    public MCH_UavPacketStatus() {
        this.valid = false;
        this.posUavX = 0;
        this.posUavY = 0;
        this.posUavZ = 0;
        this.continueControl = false;
    }
    
    public int getMessageID() {
        return 537133072;
    }
    
    public void readData(final ByteArrayDataInput data) {
        this.valid = false;
        try {
            this.posUavX = data.readByte();
            this.posUavY = data.readByte();
            this.posUavZ = data.readByte();
            this.continueControl = (data.readByte() != 0);
            this.valid = true;
        }
        catch (Exception e) {
            this.continueControl = false;
        }
    }
    
    public void writeData(final DataOutputStream dos) {
        try {
            dos.writeByte(this.posUavX);
            dos.writeByte(this.posUavY);
            dos.writeByte(this.posUavZ);
            dos.writeByte(this.continueControl ? 1 : 0);
        }
        catch (IOException e) {
            e.printStackTrace();
        }
    }
}
