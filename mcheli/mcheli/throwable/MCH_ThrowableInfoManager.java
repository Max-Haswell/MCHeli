//Deobfuscated with https://github.com/SimplyProgrammer/Minecraft-Deobfuscator3000 using mappings "D:\mcp_stable-12-1.7.10"!

//Decompiled by Procyon!

package mcheli.throwable;

import mcheli.*;
import java.io.*;
import net.minecraft.item.*;
import java.util.*;

public class MCH_ThrowableInfoManager
{
    private static MCH_ThrowableInfoManager instance;
    private static HashMap<String, MCH_ThrowableInfo> map;
    
    private MCH_ThrowableInfoManager() {
    }
    
    public static boolean load(String path) {
        path = path.replace('\\', '/');
        // Works for an unpacked folder and for the mod jar alike.
        final List files = MCH_Assets.list(path, ".txt");
        if (files == null || files.isEmpty()) {
            MCH_Lib.Log("[mcheli] No throwable files found in %s", path);
            return false;
        }
        for (final Object o : files) {
            final String source = (String)o;
            final MCH_InputFile inFile = new MCH_InputFile();
            int line = 0;
            try {
                String name = MCH_Assets.baseName(source, ".txt").toLowerCase();
                if (!MCH_ThrowableInfoManager.map.containsKey(name)) {
                    if (inFile.openUTF8(source)) {
                        final MCH_ThrowableInfo info = new MCH_ThrowableInfo(name);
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
                            // A bad line is reported and skipped; it used to
                            // abort the whole throwable table.
                            try {
                                info.loadItemData(str.substring(0, eqIdx).trim().toLowerCase(), str.substring(eqIdx + 1).trim());
                            }
                            catch (RuntimeException ex) {
                                MCH_Lib.Log("### Bad line %s : line=%d : %s", new Object[] { MCH_Assets.fileName(source), line, str });
                            }
                        }
                        info.checkData();
                        MCH_ThrowableInfoManager.map.put(name, info);
                    }
                }
            }
            // NumberFormatException from a malformed number is a RuntimeException
            // and slipped past the previous catch (IOException), which aborted
            // the whole throwable table load at mod start-up.
            catch (Exception e) {
                final String fname = MCH_Assets.fileName(source);
                if (line > 0) {
                    MCH_Lib.Log("### Load failed %s : line=%d", new Object[] { fname, line });
                }
                else {
                    MCH_Lib.Log("### Load failed %s", new Object[] { fname });
                }
                e.printStackTrace();
            }
            finally {
                inFile.close();
            }
        }
        MCH_Lib.Log("Read %d throwable", new Object[] { MCH_ThrowableInfoManager.map.size() });
        return MCH_ThrowableInfoManager.map.size() > 0;
    }
    
    public static MCH_ThrowableInfo get(final String name) {
        return MCH_ThrowableInfoManager.map.get(name);
    }
    
    public static MCH_ThrowableInfo get(final Item item) {
        for (final MCH_ThrowableInfo info : MCH_ThrowableInfoManager.map.values()) {
            if (info.item == item) {
                return info;
            }
        }
        return null;
    }
    
    public static boolean contains(final String name) {
        return MCH_ThrowableInfoManager.map.containsKey(name);
    }
    
    public static Set<String> getKeySet() {
        return MCH_ThrowableInfoManager.map.keySet();
    }
    
    public static Collection<MCH_ThrowableInfo> getValues() {
        return MCH_ThrowableInfoManager.map.values();
    }
    
    static {
        MCH_ThrowableInfoManager.instance = new MCH_ThrowableInfoManager();
        MCH_ThrowableInfoManager.map = new LinkedHashMap<String, MCH_ThrowableInfo>();
    }
}
