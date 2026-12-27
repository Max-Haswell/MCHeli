//Deobfuscated with https://github.com/SimplyProgrammer/Minecraft-Deobfuscator3000 using mappings "D:\mcp_stable-12-1.7.10"!

//Decompiled by Procyon!

package mcheli.aircraft;

import mcheli.*;
import com.google.common.io.*;
import java.io.*;

public class MCH_PacketSeatPlayerControl extends MCH_Packet
{
    public boolean isUnmount;
    public byte switchSeat;
    public boolean parachuting;
    public boolean valid;
    
    public MCH_PacketSeatPlayerControl() {
        this.isUnmount = false;
        this.switchSeat = 0;
        this.valid = false;
    }
    
    @Override
    public int getMessageID() {
        return 536875040;
    }
    
    @Override
    public void readData(final ByteArrayDataInput data) {
        this.valid = false;
        try {
            final byte bf = data.readByte();
            this.isUnmount = ((bf >> 3 & 0x1) != 0x0);
            this.switchSeat = (byte)(bf >> 1 & 0x3);
            this.parachuting = ((bf >> 0 & 0x1) != 0x0);
            this.valid = true;
        }
        catch (Exception e) {
            this.isUnmount = false;
            this.switchSeat = 0;
            this.parachuting = false;
        }
    }
    
    @Override
    public void writeData(final DataOutputStream dos) {
        try {
            final byte bf = (byte)((this.isUnmount ? 8 : 0) | this.switchSeat << 1 | (this.parachuting ? 1 : 0));
            dos.writeByte(bf);
        }
        catch (IOException e) {
            e.printStackTrace();
        }
    }
}
