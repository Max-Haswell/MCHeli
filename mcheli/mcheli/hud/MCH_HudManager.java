//Deobfuscated with https://github.com/SimplyProgrammer/Minecraft-Deobfuscator3000 using mappings "D:\mcp_stable-12-1.7.10"!

//Decompiled by Procyon!

package mcheli.hud;

import net.minecraft.client.*;
import java.io.*;
import mcheli.*;
import java.util.*;

public class MCH_HudManager
{
    private static MCH_HudManager instance;
    private static HashMap<String, MCH_Hud> map;
    
    private MCH_HudManager() {
        MCH_HudManager.map = new HashMap<String, MCH_Hud>();
    }
    
    public static boolean load(String path) {
        MCH_HudItem.mc = Minecraft.getMinecraft();
        MCH_HudManager.map.clear();
        path = path.replace('\\', '/');
        // HUD scripts are listed through MCH_Assets: the mod jar is a normal
        // installation, and a File() listing inside a jar is always empty.
        final List files = MCH_Assets.list(path, ".txt");
        if (files == null || files.isEmpty()) {
            MCH_Lib.Log("[mcheli] No HUD files found in %s", path);
            return false;
        }
        for (final Object o : files) {
            final String source = (String)o;
            final MCH_InputFile inFile = new MCH_InputFile();
            int line = 0;
            Label_0368: {
                try {
                    String name = MCH_Assets.baseName(source, ".txt").toLowerCase();
                    if (MCH_HudManager.map.containsKey(name)) {
                        break Label_0368;
                    }
                    if (inFile.openUTF8(source)) {
                        final MCH_Hud info = new MCH_Hud(name, source);
                        String str;
                        while ((str = inFile.br.readLine()) != null) {
                            ++line;
                            str = str.trim();
                            if (str.equalsIgnoreCase("endif")) {
                                str = "endif=0";
                            }
                            if (str.equalsIgnoreCase("exit")) {
                                str = "exit=0";
                            }
                            final int eqIdx = str.indexOf(61);
                            if (eqIdx < 0) {
                                continue;
                            }
                            if (str.length() <= eqIdx + 1) {
                                continue;
                            }
                            // One malformed HUD line must not make the HUD
                            // unusable: report it and keep reading the file.
                            try {
                                info.loadItemData(line, str.substring(0, eqIdx).trim().toLowerCase(), str.substring(eqIdx + 1).trim());
                            }
                            catch (RuntimeException ex) {
                                MCH_Lib.Log("### Bad HUD line %s : line=%d : %s", new Object[] { MCH_Assets.fileName(source), line, str });
                            }
                        }
                        info.checkData();
                        MCH_HudManager.map.put(name, info);
                    }
                }
                catch (IOException e) {
                    e.printStackTrace();
                }
                catch (Exception e2) {
                    // Was rethrown as RuntimeException, and load() is called
                    // from preInit without a try/catch: one bad HUD file took
                    // the whole game start down. Report it and move on to the
                    // next file instead.
                    MCH_Lib.Log("### HUD file error! %s Line=%d", MCH_Assets.fileName(source), line);
                    e2.printStackTrace();
                }
                finally {
                    inFile.close();
                }
            }
        }
        MCH_Lib.Log("Read %d HUD", MCH_HudManager.map.size());
        return MCH_HudManager.map.size() > 0;
    }
    
    public static MCH_Hud get(final String name) {
        return MCH_HudManager.map.get(name.toLowerCase());
    }
    
    public static boolean contains(final String name) {
        return MCH_HudManager.map.containsKey(name);
    }
    
    public static Set<String> getKeySet() {
        return MCH_HudManager.map.keySet();
    }
    
    public static Collection<MCH_Hud> getValues() {
        return MCH_HudManager.map.values();
    }
    
    static {
        MCH_HudManager.instance = new MCH_HudManager();
    }
}
