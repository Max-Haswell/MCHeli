//Deobfuscated with https://github.com/SimplyProgrammer/Minecraft-Deobfuscator3000 using mappings "D:\mcp_stable-12-1.7.10"!

//Decompiled by Procyon!

package mcheli.wrapper;

import cpw.mods.fml.common.network.simpleimpl.*;
import io.netty.buffer.*;
import com.google.common.io.*;

public class W_PacketBase implements IMessage
{
    private static final int MAX_PACKET_SIZE = 2 * 1024 * 1024;
    ByteArrayDataInput data;

    public byte[] createData() {
        return null;
    }

    public void fromBytes(final ByteBuf buf) {
        try {
            if (buf == null || !buf.isReadable()) {
                this.data = ByteStreams.newDataInput(new byte[0]);
                return;
            }
            final int length = buf.readableBytes();
            if (length <= 0 || length > MAX_PACKET_SIZE) {
                // Do not allocate from an untrusted buffer length.  An empty
                // input is rejected by the packet dispatcher as an invalid ID.
                this.data = ByteStreams.newDataInput(new byte[0]);
                return;
            }
            final byte[] dst = new byte[length];
            // Use the readable region, not the backing array: Netty buffers
            // may be direct, sliced, or have a non-zero array offset.
            buf.getBytes(buf.readerIndex(), dst);
            this.data = ByteStreams.newDataInput(dst);
        }
        catch (Exception e) {
            this.data = ByteStreams.newDataInput(new byte[0]);
        }
    }

    public void toBytes(final ByteBuf buf) {
        buf.writeBytes(this.createData());
    }
}
