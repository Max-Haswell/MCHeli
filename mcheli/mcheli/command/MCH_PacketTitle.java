//Deobfuscated with https://github.com/SimplyProgrammer/Minecraft-Deobfuscator3000 using mappings "D:\mcp_stable-12-1.7.10"!

//Decompiled by Procyon!

package mcheli.command;

import mcheli.*;
import net.minecraft.util.*;
import com.google.common.io.*;
import java.io.*;
import mcheli.wrapper.*;

public class MCH_PacketTitle extends MCH_Packet
{
    public IChatComponent chatComponent;
    public int showTime;
    public int position;
    public boolean valid;
    
    public MCH_PacketTitle() {
        this.chatComponent = null;
        this.showTime = 1;
        this.position = 0;
        this.valid = false;
    }
    
    @Override
    public int getMessageID() {
        return 268438272;
    }
    
    @Override
    public void readData(final ByteArrayDataInput data) {
        this.valid = false;
        try {
            this.chatComponent = IChatComponent.Serializer.jsonToComponent(readString(data, 16384));
            this.showTime = data.readShort();
            this.position = data.readShort();
            this.valid = this.chatComponent != null;
        }
        catch (Exception e) {
            this.chatComponent = null;
            this.showTime = 0;
            this.position = 0;
        }
    }
    
    @Override
    public void writeData(final DataOutputStream dos) {
        try {
            dos.writeUTF(IChatComponent.Serializer.componentToJson(this.chatComponent));
            dos.writeShort(this.showTime);
            dos.writeShort(this.position);
        }
        catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    public static void send(final IChatComponent chat, final int showTime, final int pos) {
        final MCH_PacketTitle s = new MCH_PacketTitle();
        s.chatComponent = chat;
        s.showTime = showTime;
        s.position = pos;
        W_Network.sendToAllPlayers(s);
    }
}
