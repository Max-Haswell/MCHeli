//Deobfuscated with https://github.com/SimplyProgrammer/Minecraft-Deobfuscator3000 using mappings "D:\mcp_stable-12-1.7.10"!

//Decompiled by Procyon!

package mcheli.multiplay;

import mcheli.*;
import com.google.common.io.*;
import java.io.*;
import mcheli.wrapper.*;

public class MCH_PacketLargeData extends MCH_Packet
{
    // One chunk is MCH_OStream.SIZE (30720) on the sending side; allow some
    // headroom but keep a hard cap so a malformed packet cannot exhaust memory.
    public static final int MAX_CHUNK_SIZE = 1048576;
    public static final int MAX_IMAGE_SIZE = 16777216;
    public int imageDataIndex;
    public int imageDataSize;
    public int imageDataTotalSize;
    public byte[] buf;
    public boolean valid;
    
    public MCH_PacketLargeData() {
        this.valid = false;
        this.imageDataIndex = -1;
        this.imageDataSize = 0;
        this.imageDataTotalSize = 0;
    }
    
    public int getMessageID() {
        return 536873472;
    }
    
    public void readData(final ByteArrayDataInput data) {
        this.valid = false;
        try {
            this.imageDataIndex = data.readInt();
            this.imageDataSize = data.readInt();
            this.imageDataTotalSize = data.readInt();
            // imageDataSize comes straight from the packet and was used as an
            // allocation size: a crafted value (negative or huge) either threw
            // NegativeArraySizeException or tried to allocate gigabytes. The
            // sender sends at most MCH_OStream.SIZE per chunk.
            if (this.imageDataSize < 0 || this.imageDataSize > MAX_CHUNK_SIZE
                    || this.imageDataTotalSize < 0 || this.imageDataTotalSize > MAX_IMAGE_SIZE
                    || this.imageDataIndex < 0 || this.imageDataIndex > MAX_IMAGE_SIZE) {
                this.imageDataSize = 0;
                this.buf = new byte[0];
                return;
            }
            data.readFully(this.buf = new byte[this.imageDataSize]);
            this.valid = true;
        }
        catch (Exception e) {
            this.valid = false;
            this.imageDataSize = 0;
            this.buf = new byte[0];
        }
    }
    
    public void writeData(final DataOutputStream dos) {
        try {
            MCH_MultiplayClient.readImageData(dos);
        }
        catch (Exception e2) {
            e2.printStackTrace();
        }
    }
    
    public static void send() {
        final MCH_PacketLargeData p = new MCH_PacketLargeData();
        W_Network.sendToServer((W_PacketBase)p);
    }
}
