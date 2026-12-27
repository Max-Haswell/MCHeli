//Deobfuscated with https://github.com/SimplyProgrammer/Minecraft-Deobfuscator3000 using mappings "D:\mcp_stable-12-1.7.10"!

//Decompiled by Procyon!

package mcheli.weapon;

import mcheli.*;
import java.io.*;
import mcheli.wrapper.*;
import net.minecraft.item.*;
import java.util.*;

public class MCH_WeaponInfoManager
{
    private static MCH_WeaponInfoManager instance;
    private static HashMap<String, MCH_WeaponInfo> map;
    private static String lastPath;
    
    private MCH_WeaponInfoManager() {
        MCH_WeaponInfoManager.map = new HashMap<String, MCH_WeaponInfo>();
    }
    
    public static boolean reload() {
        boolean ret = false;
        try {
            MCH_WeaponInfoManager.map.clear();
            ret = load(MCH_WeaponInfoManager.lastPath);
            setRoundItems();
            MCH_MOD.proxy.registerModels();
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        return ret;
    }
    
    public static boolean load(String path) {
        MCH_WeaponInfoManager.lastPath = path;
        path = path.replace('\\', '/');
        // Read from the unpacked folder or from inside the mod jar; a plain
        // File listing of a path inside a jar always comes back empty, which
        // is why no weapon was known and every aircraft failed to register.
        final List files = MCH_Assets.list(path, ".txt");
        if (files == null || files.isEmpty()) {
            MCH_Lib.Log("[mcheli] No weapon files found in %s", path);
            return false;
        }
        for (final Object o : files) {
            final String source = (String)o;
            BufferedReader br = null;
            int line = 0;
            try {
                String name = MCH_Assets.baseName(source, ".txt").toLowerCase();
                if (MCH_WeaponInfoManager.map.containsKey(name)) {
                    continue;
                }
                br = new BufferedReader(new InputStreamReader(MCH_Assets.openStream(source), "UTF-8"));
                final MCH_WeaponInfo info = new MCH_WeaponInfo(name);
                String str;
                while ((str = br.readLine()) != null) {
                    ++line;
                    str = str.trim();
                    // UTF-8 BOM from Windows editors would corrupt the first key.
                    if (str.startsWith("\uFEFF")) {
                        str = str.substring(1).trim();
                    }
                    final int eqIdx = str.indexOf(61);
                    if (eqIdx < 0) {
                        continue;
                    }
                    if (str.length() <= eqIdx + 1) {
                        continue;
                    }
                    // Skip a single malformed entry instead of losing the
                    // whole weapon table to a NumberFormatException.
                    try {
                        info.loadItemData(str.substring(0, eqIdx).trim().toLowerCase(), str.substring(eqIdx + 1).trim());
                    }
                    catch (RuntimeException ex) {
                        MCH_Lib.Log("### Bad line %s : line=%d : %s", new Object[] { MCH_Assets.fileName(source), line, str });
                    }
                }
                info.checkData();
                MCH_WeaponInfoManager.map.put(name, info);
            }
            // A malformed number in a weapon table throws NumberFormatException,
            // which is a RuntimeException and was not caught here: one bad line
            // aborted the whole weapon table load at mod start-up.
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
                try {
                    if (br != null) {
                        br.close();
                    }
                }
                catch (Exception ex) {}
            }
        }
        MCH_Lib.Log("[mcheli] Read %d weapons", new Object[] { MCH_WeaponInfoManager.map.size() });
        return MCH_WeaponInfoManager.map.size() > 0;
    }
    
    public static void setRoundItems() {
        for (final MCH_WeaponInfo w : MCH_WeaponInfoManager.map.values()) {
            for (final MCH_WeaponInfo.RoundItem r : w.roundItems) {
                final Item item = W_Item.getItemByName(r.itemName);
                if (item == null) {
                    MCH_Lib.Log("[mcheli] Unknown round item '%s'", r.itemName);
                }
                else {
                    r.itemStack = new ItemStack(item, 1, r.damage);
                }
            }
        }
    }
    
    public static MCH_WeaponInfo get(final String name) {
        return MCH_WeaponInfoManager.map.get(name);
    }
    
    public static boolean contains(final String name) {
        return MCH_WeaponInfoManager.map.containsKey(name);
    }
    
    public static Set<String> getKeySet() {
        return MCH_WeaponInfoManager.map.keySet();
    }
    
    public static Collection<MCH_WeaponInfo> getValues() {
        return MCH_WeaponInfoManager.map.values();
    }
    
    static {
        MCH_WeaponInfoManager.instance = new MCH_WeaponInfoManager();
    }
}
