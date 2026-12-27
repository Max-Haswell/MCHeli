//Deobfuscated with https://github.com/SimplyProgrammer/Minecraft-Deobfuscator3000 using mappings "D:\mcp_stable-12-1.7.10"!

//Decompiled by Procyon!

package mcheli.tank;

import mcheli.aircraft.*;
import com.google.common.io.*;
import java.io.*;

public class MCH_TankPacketPlayerControl extends MCH_PacketPlayerControlBase
{
    public byte switchVtol;
    
    public MCH_TankPacketPlayerControl() {
        this.switchVtol = -1;
    }
    
    public int getMessageID() {
        return 537919504;
    }
    
    public void readData(final ByteArrayDataInput data) {
        super.readData(data);
        if (!this.valid) {
            return;
        }
        try {
            this.switchVtol = data.readByte();
        }
        catch (Exception e) {
            this.valid = false;
            this.useWeapon = false;
        }
    }
    
    public void writeData(final DataOutputStream dos) {
        super.writeData(dos);
        try {
            dos.writeByte(this.switchVtol);
        }
        catch (IOException e) {
            e.printStackTrace();
        }
    }
}
