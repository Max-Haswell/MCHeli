//Deobfuscated with https://github.com/SimplyProgrammer/Minecraft-Deobfuscator3000 using mappings "D:\mcp_stable-12-1.7.10"!

//Decompiled by Procyon!

package mcheli;

import com.google.common.io.*;
import java.io.*;
import mcheli.wrapper.*;

public class MCH_PacketEffectExplosion extends MCH_Packet
{
    ExplosionParam prm;
    public boolean valid;
    
    public MCH_PacketEffectExplosion() {
        this.valid = false;
        this.prm = new ExplosionParam();
    }
    
    public int getMessageID() {
        return 268437520;
    }
    
    public void readData(final ByteArrayDataInput data) {
        this.valid = false;
        try {
            this.prm.posX = data.readDouble();
            this.prm.posY = data.readDouble();
            this.prm.posZ = data.readDouble();
            this.prm.size = data.readFloat();
            this.prm.exploderID = data.readInt();
            this.prm.inWater = (data.readByte() != 0);
            if (Double.isNaN(this.prm.posX) || Double.isInfinite(this.prm.posX)
                    || Double.isNaN(this.prm.posY) || Double.isInfinite(this.prm.posY)
                    || Double.isNaN(this.prm.posZ) || Double.isInfinite(this.prm.posZ)
                    || Float.isNaN(this.prm.size) || Float.isInfinite(this.prm.size) || this.prm.size < 0.0f) {
                throw new IOException("Invalid explosion parameters");
            }
            this.valid = true;
        }
        catch (Exception e) {
            this.prm = new ExplosionParam();
        }
    }
    
    public void writeData(final DataOutputStream dos) {
        try {
            dos.writeDouble(this.prm.posX);
            dos.writeDouble(this.prm.posY);
            dos.writeDouble(this.prm.posZ);
            dos.writeFloat(this.prm.size);
            dos.writeInt(this.prm.exploderID);
            dos.writeByte(this.prm.inWater ? 1 : 0);
        }
        catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    public static ExplosionParam create() {
        return new MCH_PacketEffectExplosion().aaa();
    }
    
    private ExplosionParam aaa() {
        return new ExplosionParam();
    }
    
    public static void send(final ExplosionParam param) {
        if (param != null) {
            final MCH_PacketEffectExplosion s = new MCH_PacketEffectExplosion();
            s.prm = param;
            W_Network.sendToAllPlayers((W_PacketBase)s);
        }
    }
    
    public class ExplosionParam
    {
        public double posX;
        public double posY;
        public double posZ;
        public float size;
        public int exploderID;
        public boolean inWater;
    }
}
