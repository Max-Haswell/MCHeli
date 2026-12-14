//Deobfuscated with https://github.com/SimplyProgrammer/Minecraft-Deobfuscator3000 using mappings "D:\mcp_stable-12-1.7.10"!

//Decompiled by Procyon!

package mcheli;

import java.util.*;
import java.io.*;

public abstract class MCH_InfoManagerBase
{
    public abstract MCH_BaseInfo newInfo(final String p0);
    
    public abstract Map getMap();
    
    public boolean load(String path, final String type) {
        path = path.replace('\\', '/');
        // The tables are listed through MCH_Assets, so they are found both in
        // an unpacked folder and inside the mod jar (which is how the mod is
        // normally installed - a plain File() listing always came back empty).
        final List files = MCH_Assets.list(path + type, ".txt");
        if (files == null || files.isEmpty()) {
            MCH_Lib.Log("[mcheli] No %s found in %s", type, path + type);
            return false;
        }
        for (final Object o : files) {
            final String source = (String)o;
            int line = 0;
            final MCH_InputFile inFile = new MCH_InputFile();
            final BufferedReader br = null;
            try {
                String name = MCH_Assets.baseName(source, ".txt").toLowerCase();
                if (!this.getMap().containsKey(name)) {
                    if (inFile.openUTF8(source)) {
                        final MCH_BaseInfo info = this.newInfo(name);
                        info.filePath = source;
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
                            // One malformed number in a table entry must not
                            // abort the whole aircraft/vehicle: skip the line
                            // and report it instead.
                            try {
                                info.loadItemData(str.substring(0, eqIdx).trim().toLowerCase(), str.substring(eqIdx + 1).trim());
                            }
                            catch (RuntimeException ex) {
                                MCH_Lib.Log("### Bad line %s : line=%d : %s", new Object[] { MCH_Assets.fileName(source), line, str });
                            }
                        }
                        line = 0;
                        if (info.isValidData()) {
                            this.getMap().put(name, info);
                        }
                    }
                }
            }
            catch (Exception e) {
                final String name = MCH_Assets.fileName(source);
                if (line > 0) {
                    MCH_Lib.Log("### Load failed %s : line=%d", name, line);
                }
                else {
                    MCH_Lib.Log("### Load failed %s", name);
                }
                e.printStackTrace();
            }
            finally {
                inFile.close();
            }
        }
        MCH_Lib.Log("Read %d %s", this.getMap().size(), type);
        return this.getMap().size() > 0;
    }
}
