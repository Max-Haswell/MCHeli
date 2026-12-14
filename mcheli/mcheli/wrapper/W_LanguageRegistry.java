//Deobfuscated with https://github.com/SimplyProgrammer/Minecraft-Deobfuscator3000 using mappings "D:\mcp_stable-12-1.7.10"!

//Decompiled by Procyon!

package mcheli.wrapper;

import net.minecraft.item.*;
import net.minecraft.block.*;
import net.minecraft.stats.*;
import net.minecraft.util.LanguageRegistry;
import mcheli.*;
import java.util.*;
import java.io.*;

public class W_LanguageRegistry
{
    private static HashMap<String, ArrayList<String>> map;
    
    public static void addName(final Object objectToName, final String name) {
        addNameForObject(objectToName, "en_US", name);
    }
    
    public static void addNameForObject(final Object o, final String lang, final String name) {
        addNameForObject(o, lang, name, "", "");
    }
    
    public static void addNameForObject(final Object o, final String lang, final String name, final String key, final String desc) {
        if (o == null) {
            return;
        }
        if (!W_LanguageRegistry.map.containsKey(lang)) {
            W_LanguageRegistry.map.put(lang, new ArrayList<String>());
        }
        if (o instanceof Item) {
            W_LanguageRegistry.map.get(lang).add(((Item)o).getUnlocalizedName() + ".name=" + name);
        }
        if (o instanceof Block) {
            W_LanguageRegistry.map.get(lang).add(((Block)o).getUnlocalizedName() + ".name=" + name);
        }
        else if (o instanceof Achievement) {
            W_LanguageRegistry.map.get(lang).add("achievement." + key + "=" + name);
            W_LanguageRegistry.map.get(lang).add("achievement." + key + ".desc=" + desc);
        }
    }
    
    public static void updateLang(final String filePath) {
        // 1.7.10 reads the shipped .lang tables from the jar, so the generated
        // list is only used as a fallback for locales that have no file of
        // their own. Writing to filePath would overwrite resources inside the
        // mod archive, so it is never done.
        for (final String key : W_LanguageRegistry.map.keySet()) {
            final ArrayList<String> list = W_LanguageRegistry.map.get(key);
            if (list == null) {
                continue;
            }
            for (final String line : list) {
                final int pos = line.indexOf('=');
                if (pos <= 0) {
                    continue;
                }
                final String entryKey = line.substring(0, pos).trim();
                final String value = line.substring(pos + 1).trim();
                if (entryKey.isEmpty() || value.isEmpty()) {
                    continue;
                }
                LanguageRegistry.instance().addStringLocalization(entryKey, key, value);
            }
        }
        W_LanguageRegistry.map = null;
    }
    
    /**
     * Registers every .lang file shipped in the mod as a proper resource pack
     * language table (1.7.10 loads "assets/mcheli/lang/<locale>.lang").
     *
     * Without this only en_US/ja_JP were known to the game, so a Russian
     * translation sitting in the jar was never picked up.
     *
     * The files are read straight from the mod jar/directory, so no entry has
     * to be renamed and nothing has to be listed in code.
     */
    public static void registerBundledLanguages(final String langPath) {
        final File dir = new File(langPath);
        if (!dir.isDirectory()) {
            return;
        }
        final File[] files = dir.listFiles();
        if (files == null) {
            return;
        }
        for (final File f : files) {
            final String fileName = f.getName();
            if (!fileName.endsWith(".lang")) {
                continue;
            }
            final String locale = fileName.substring(0, fileName.length() - 5);
            if (locale.isEmpty()) {
                continue;
            }
            try {
                // The language manager keeps its own copy of the strings; the
                // UTF-8 reader makes Cyrillic (and any other non-ASCII text)
                // survive, unlike the default platform encoding.
                LanguageRegistry.instance().loadLocalization(
                        fileName, locale, true);
                // loadLocalization resolves the file through the class loader,
                // which does not see loose files when the mod runs from an
                // unpacked directory; fall back to an explicit UTF-8 read.
                if (!languageHasEntries(locale)) {
                    loadFromFile(f, locale);
                }
                MCH_Lib.Log("[mcheli] Loaded language: " + locale, new Object[0]);
            }
            catch (Throwable t) {
                MCH_Lib.Log("[mcheli] Failed to load language " + locale + ": " + t,
                        new Object[0]);
            }
        }
    }
    
    private static boolean languageHasEntries(final String locale) {
        final String probe = "item.mcheli:rangefinder.name";
        final String s = LanguageRegistry.instance().getStringLocalization(probe, locale);
        return s != null && !s.isEmpty();
    }
    
    private static void loadFromFile(final File file, final String locale) {
        BufferedReader br = null;
        try {
            br = new BufferedReader(new InputStreamReader(
                    new FileInputStream(file), "UTF-8"));
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#") || line.indexOf('=') < 0) {
                    continue;
                }
                final int pos = line.indexOf('=');
                final String key = line.substring(0, pos).trim();
                final String value = line.substring(pos + 1).trim();
                if (!key.isEmpty()) {
                    LanguageRegistry.instance().addStringLocalization(key, locale, value);
                }
            }
        }
        catch (Throwable t) {
            MCH_Lib.Log("[mcheli] Failed to read " + file + ": " + t, new Object[0]);
        }
        finally {
            if (br != null) {
                try {
                    br.close();
                }
                catch (IOException ignored) {
                }
            }
        }
    }
    
    static {
        W_LanguageRegistry.map = new HashMap<String, ArrayList<String>>();
    }
}
