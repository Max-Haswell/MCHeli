//Deobfuscated with https://github.com/SimplyProgrammer/Minecraft-Deobfuscator3000 using mappings "D:\mcp_stable-12-1.7.10"!

//Decompiled by Procyon!

package mcheli.aircraft;

import mcheli.*;
import com.google.common.io.*;
import java.io.*;
import net.minecraft.entity.player.*;
import mcheli.wrapper.*;
import net.minecraft.entity.*;

public class MCH_PacketStatusResponse extends MCH_Packet
{
    public int entityID_AC;
    public byte seatNum;
    public byte[] weaponIDs;
    public boolean valid;
    private static final int MAX_SEAT_COUNT = 32;
    
    public MCH_PacketStatusResponse() {
        this.valid = false;
        this.entityID_AC = -1;
        this.seatNum = -1;
        this.weaponIDs = new byte[] { -1 };
    }
    
    @Override
    public int getMessageID() {
        return 268439649;
    }
    
    @Override
    public void readData(final ByteArrayDataInput data) {
        this.valid = false;
        try {
            this.entityID_AC = data.readInt();
            final int count = data.readUnsignedByte();
            if (count == 255) {
                this.seatNum = -1;
                this.weaponIDs = new byte[0];
            }
            else {
                if (count > MAX_SEAT_COUNT) {
                    throw new IOException("Too many status entries");
                }
                this.seatNum = (byte)count;
                this.weaponIDs = new byte[count];
                for (int i = 0; i < count; ++i) {
                    this.weaponIDs[i] = data.readByte();
                }
            }
            this.valid = true;
        }
        catch (Exception e) {
            this.seatNum = -1;
            this.weaponIDs = new byte[0];
        }
    }
    
    @Override
    public void writeData(final DataOutputStream dos) {
        try {
            dos.writeInt(this.entityID_AC);
            if (this.seatNum > 0 && this.weaponIDs != null && this.weaponIDs.length == this.seatNum) {
                dos.writeByte(this.seatNum);
                for (int i = 0; i < this.seatNum; ++i) {
                    dos.writeByte(this.weaponIDs[i]);
                }
            }
            else {
                dos.writeByte(-1);
            }
        }
        catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    public static void sendStatus(final MCH_EntityAircraft ac, final EntityPlayer player) {
        final MCH_PacketStatusResponse s = new MCH_PacketStatusResponse();
        s.setParameter(ac);
        W_Network.sendToPlayer(s, player);
    }
    
    protected void setParameter(final MCH_EntityAircraft ac) {
        if (ac == null) {
            return;
        }
        this.entityID_AC = W_Entity.getEntityId((Entity)ac);
        this.seatNum = (byte)(ac.getSeatNum() + 1);
        if (this.seatNum > 0) {
            this.weaponIDs = new byte[this.seatNum];
            for (int i = 0; i < this.seatNum; ++i) {
                this.weaponIDs[i] = (byte)ac.getWeaponIDBySeatID(i);
            }
        }
        else {
            this.weaponIDs = new byte[] { -1 };
        }
    }
}
