//Deobfuscated with https://github.com/SimplyProgrammer/Minecraft-Deobfuscator3000 using mappings "D:\mcp_stable-12-1.7.10"!

//Decompiled by Procyon!

package mcheli.aircraft;

import mcheli.*;
import com.google.common.io.*;
import java.io.*;
import net.minecraft.entity.player.*;
import net.minecraft.entity.*;
import mcheli.wrapper.*;

public class MCH_PacketNotifyAmmoNum extends MCH_Packet
{
    public int entityID_Ac;
    public boolean all;
    public byte weaponID;
    public byte num;
    public short[] ammo;
    public short[] restAmmo;
    public boolean valid;
    private static final int MAX_WEAPON_COUNT = 64;
    
    public MCH_PacketNotifyAmmoNum() {
        this.valid = false;
        this.entityID_Ac = -1;
        this.all = false;
        this.weaponID = -1;
        this.num = 0;
        this.ammo = new short[0];
        this.restAmmo = new short[0];
    }
    
    @Override
    public int getMessageID() {
        return 268439604;
    }
    
    @Override
    public void readData(final ByteArrayDataInput data) {
        this.valid = false;
        try {
            this.entityID_Ac = data.readInt();
            this.all = (data.readByte() != 0);
            if (this.all) {
                final int count = data.readUnsignedByte();
                if (count > MAX_WEAPON_COUNT) {
                    throw new IOException("Too many weapon ammo entries");
                }
                this.num = (byte)count;
                this.ammo = new short[count];
                this.restAmmo = new short[count];
                for (int i = 0; i < count; ++i) {
                    this.ammo[i] = data.readShort();
                    this.restAmmo[i] = data.readShort();
                }
            }
            else {
                this.weaponID = data.readByte();
                this.num = 1;
                this.ammo = new short[] { data.readShort() };
                this.restAmmo = new short[] { data.readShort() };
            }
            this.valid = true;
        }
        catch (Exception e) {
            this.all = false;
            this.num = 0;
            this.weaponID = -1;
            this.ammo = new short[0];
            this.restAmmo = new short[0];
        }
    }
    
    @Override
    public void writeData(final DataOutputStream dos) {
        try {
            dos.writeInt(this.entityID_Ac);
            dos.writeByte(this.all ? 1 : 0);
            if (this.all) {
                dos.writeByte(this.num);
                for (int i = 0; i < this.num; ++i) {
                    dos.writeShort(this.ammo[i]);
                    dos.writeShort(this.restAmmo[i]);
                }
            }
            else {
                dos.writeByte(this.weaponID);
                dos.writeShort(this.ammo[0]);
                dos.writeShort(this.restAmmo[0]);
            }
        }
        catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    public static void sendAllAmmoNum(final MCH_EntityAircraft ac, final EntityPlayer target) {
        final MCH_PacketNotifyAmmoNum s = new MCH_PacketNotifyAmmoNum();
        s.entityID_Ac = W_Entity.getEntityId((Entity)ac);
        s.all = true;
        s.num = (byte)ac.getWeaponNum();
        s.ammo = new short[s.num];
        s.restAmmo = new short[s.num];
        for (int i = 0; i < s.num; ++i) {
            s.ammo[i] = (short)ac.getWeapon(i).getAmmoNum();
            s.restAmmo[i] = (short)ac.getWeapon(i).getRestAllAmmoNum();
        }
        send(s, ac, target);
    }
    
    public static void sendAmmoNum(final MCH_EntityAircraft ac, final EntityPlayer target, final int wid) {
        sendAmmoNum(ac, target, wid, ac.getWeapon(wid).getAmmoNum(), ac.getWeapon(wid).getRestAllAmmoNum());
    }
    
    public static void sendAmmoNum(final MCH_EntityAircraft ac, final EntityPlayer target, final int wid, final int ammo, final int rest_ammo) {
        final MCH_PacketNotifyAmmoNum s = new MCH_PacketNotifyAmmoNum();
        s.entityID_Ac = W_Entity.getEntityId((Entity)ac);
        s.all = false;
        s.weaponID = (byte)wid;
        s.ammo = new short[] { (short)ammo };
        s.restAmmo = new short[] { (short)rest_ammo };
        send(s, ac, target);
    }
    
    public static void send(final MCH_PacketNotifyAmmoNum s, final MCH_EntityAircraft ac, final EntityPlayer target) {
        if (target == null) {
            for (int i = 0; i < ac.getSeatNum() + 1; ++i) {
                final Entity e = ac.getEntityBySeatId(i);
                if (e instanceof EntityPlayer) {
                    W_Network.sendToPlayer(s, (EntityPlayer)e);
                }
            }
        }
        else {
            W_Network.sendToPlayer(s, target);
        }
    }
}
