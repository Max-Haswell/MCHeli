//Deobfuscated with https://github.com/SimplyProgrammer/Minecraft-Deobfuscator3000 using mappings "D:\mcp_stable-12-1.7.10"!

//Decompiled by Procyon!

package mcheli;

import net.minecraft.util.*;
import java.io.*;

public class MCH_BaseInfo
{
    public String filePath;
    
    public boolean toBool(final String s) {
        return s.equalsIgnoreCase("true");
    }
    
    public boolean toBool(final String s, final boolean defaultValue) {
        return s.equalsIgnoreCase("true") || (!s.equalsIgnoreCase("false") && defaultValue);
    }
    
    public float toFloat(final String s) {
        return Float.parseFloat(s);
    }
    
    public float toFloat(final String s, final float min, final float max) {
        final float f = Float.parseFloat(s);
        return (f < min) ? min : ((f > max) ? max : f);
    }
    
    public double toDouble(final String s) {
        return Double.parseDouble(s);
    }
    
    public Vec3 toVec3(final String x, final String y, final String z) {
        return Vec3.createVectorHelper(this.toDouble(x), this.toDouble(y), this.toDouble(z));
    }
    
    public int toInt(final String s) {
        return Integer.parseInt(s);
    }
    
    public int toInt(final String s, final int min, final int max) {
        final int f = Integer.parseInt(s);
        return (f < min) ? min : ((f > max) ? max : f);
    }
    
    public int hex2dec(final String s) {
        if (s == null) {
            return 0;
        }
        final String t = s.trim();
        if (t.isEmpty()) {
            return 0;
        }
        try {
            // "0xRRGGBBAA" (the form used by the tables), "#RRGGBBAA" and a
            // bare "RRGGBBAA" are all accepted. The check used to be
            // "s.indexOf(0) != 35" (looking for a NUL char and comparing it to
            // '#'), so a value written as "#FF000000" was turned into
            // "0x#FF000000" and Long.decode threw NumberFormatException.
            if (t.startsWith("0x") || t.startsWith("0X") || t.startsWith("#")) {
                return (int)(Long.decode(t.replace("#", "0x")) & 0xFFFFFFFFL);
            }
            return (int)(Long.decode("0x" + t) & 0xFFFFFFFFL);
        }
        catch (NumberFormatException e) {
            return 0;
        }
    }
    
    public String[] splitParam(final String data) {
        return data.split("\\s*,\\s*");
    }
    
    public String[] splitParamSlash(final String data) {
        return data.split("\\s*/\\s*");
    }
    
    public boolean isValidData() throws Exception {
        return true;
    }
    
    public void loadItemData(final String item, final String data) {
    }
    
    public void loadItemData(final int fileLine, final String item, final String data) {
    }
    
    public void preReload() {
    }
    
    public void postReload() {
    }
    
    public boolean canReloadItem(final String item) {
        return false;
    }
    
    public boolean reload() {
        return this.reload(this);
    }
    
    private boolean reload(final MCH_BaseInfo info) {
        int line = 0;
        final MCH_InputFile inFile = new MCH_InputFile();
        final BufferedReader br = null;
        // The identity of the source file: an absolute path for an unpacked
        // folder, or "/assets/mcheli/..." when the mod runs from its jar.
        final String source = info.filePath;
        final String fileName = MCH_Assets.fileName(source);
        try {
            if (inFile.openUTF8(source)) {
                info.preReload();
                String str;
                while ((str = inFile.br.readLine()) != null) {
                    ++line;
                    str = str.trim();
                    final int eqIdx = str.indexOf(61);
                    if (eqIdx < 0) {
                        continue;
                    }
                    if (str.length() <= eqIdx + 1) {
                        continue;
                    }
                    final String item = str.substring(0, eqIdx).trim().toLowerCase();
                    if (!info.canReloadItem(item)) {
                        continue;
                    }
                    // One malformed value must not abort the rest of the file:
                    // skip the line and report it, as MCH_InfoManagerBase does.
                    try {
                        info.loadItemData(item, str.substring(eqIdx + 1).trim());
                    }
                    catch (RuntimeException ex) {
                        MCH_Lib.Log("### Bad line %s : line=%d : %s", fileName, line, str);
                    }
                }
                line = 0;
                info.isValidData();
                info.postReload();
            }
        }
        catch (Exception e) {
            if (line > 0) {
                MCH_Lib.Log("### Load failed %s : line=%d", fileName, line);
            }
            else {
                MCH_Lib.Log("### Load failed %s", fileName);
            }
            e.printStackTrace();
        }
        finally {
            inFile.close();
        }
        return true;
    }
}
