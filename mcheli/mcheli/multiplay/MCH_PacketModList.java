//Deobfuscated with https://github.com/SimplyProgrammer/Minecraft-Deobfuscator3000 using mappings "D:\mcp_stable-12-1.7.10"!

//Decompiled by Procyon!

package mcheli.multiplay;

import mcheli.*;
import com.google.common.io.*;
import java.io.*;
import java.util.*;
import net.minecraft.entity.player.*;
import mcheli.wrapper.*;

public class MCH_PacketModList extends MCH_Packet
{
    public boolean firstData;
    public int id;
    public int num;
    public List<String> list;
    public boolean valid;
    
    public MCH_PacketModList() {
        this.firstData = false;
        this.id = 0;
        this.num = 0;
        this.list = new ArrayList<String>();
        this.valid = true;
    }
    
    public int getMessageID() {
        return 536873473;
    }
    
    public void readData(final ByteArrayDataInput data) {
        this.valid = false;
        try {
            this.firstData = (data.readByte() == 1);
            this.id = data.readInt();
            this.num = data.readInt();
            // num is a packet-supplied loop bound; the sender chunks the list
            // at ~1 KiB, so anything above this cap is malformed.
            if (this.num < 0 || this.num > 512) {
                this.num = 0;
                this.list.clear();
                return;
            }
            for (int i = 0; i < this.num; ++i) {
                // readUTF uses an unsigned-short length.  Bound the string
                // before decoding it.  ByteArrayDataInput has no available();
                // readFully rejects a truncated body via the catch below.
                final int length = data.readUnsignedShort();
                if (length > 4096) {
                    throw new EOFException("Invalid mod-list string length");
                }
                final byte[] encoded = new byte[length + 2];
                encoded[0] = (byte)(length >>> 8);
                encoded[1] = (byte)length;
                data.readFully(encoded, 2, length);
                this.list.add(new DataInputStream(new ByteArrayInputStream(encoded)).readUTF());
            }
            this.valid = true;
        }
        catch (Exception e) {
            // A malformed network packet is not a server error.  Fail the
            // whole packet rather than exposing a partially populated list.
            this.num = 0;
            this.list.clear();
        }
    }
    
    public void writeData(final DataOutputStream dos) {
        try {
            dos.writeByte(this.firstData ? 1 : 0);
            dos.writeInt(this.id);
            dos.writeInt(this.num);
            for (final String s : this.list) {
                dos.writeUTF(s);
            }
        }
        catch (Exception e2) {
            e2.printStackTrace();
        }
    }
    
    public static void send(final EntityPlayer player, final MCH_PacketModList p) {
        W_Network.sendToPlayer((W_PacketBase)p, player);
    }
    
    public static void send(final List<String> list, final int id) {
        MCH_PacketModList p = null;
        int size = 0;
        boolean isFirst = true;
        for (final String s : list) {
            if (p == null) {
                p = new MCH_PacketModList();
                p.id = id;
                p.firstData = isFirst;
                isFirst = false;
            }
            p.list.add(s);
            size += s.length() + 2;
            if (size > 1024) {
                p.num = p.list.size();
                W_Network.sendToServer((W_PacketBase)p);
                p = null;
                size = 0;
            }
        }
        if (p != null) {
            p.num = p.list.size();
            W_Network.sendToServer((W_PacketBase)p);
        }
        else if (isFirst) {
            // An empty mod list still needs a first packet so the requester
            // receives its header and the server can complete the request.
            p = new MCH_PacketModList();
            p.id = id;
            p.firstData = true;
            p.num = 0;
            W_Network.sendToServer((W_PacketBase)p);
        }
        // A zero-length packet is the end-of-list marker.  It is separate
        // from the final data chunk so the server can retire the request.
        final MCH_PacketModList end = new MCH_PacketModList();
        end.id = id;
        end.firstData = false;
        end.num = 0;
        W_Network.sendToServer((W_PacketBase)end);
    }
}
