//Deobfuscated with https://github.com/SimplyProgrammer/Minecraft-Deobfuscator3000 using mappings "D:\mcp_stable-12-1.7.10"!

//Decompiled by Procyon!

package mcheli.wrapper;

import net.minecraft.item.*;
import net.minecraft.block.*;
import net.minecraft.stats.*;
import net.minecraft.util.StatCollector;
import cpw.mods.fml.common.registry.LanguageRegistry;
import mcheli.*;
import java.util.*;
import java.io.*;

public class W_LanguageRegistry
{
    /**
     * Translates a key through the game's language table, falling back to the
     * key itself when no translation is present. Used by the mod's GUIs: they
     * used to contain hardcoded English strings, so the Russian translation
     * shipped in the jar could not reach them.
     */
    public static String translate(final String key) {
        try {
            final String value = StatCollector.translateToLocal(key);
            return (value == null || value.isEmpty()) ? key : value;
        }
        catch (Throwable t) {
            return key;
        }
    }

    /**
     * Translates a HUD label taken from the mod's .txt HUD tables.
     *
     * Those tables are part of the mod's own data files and contain English
     * words ("FREE LOOK", "HOVERING", "NIGHT VISION"). The text is used as the
     * translation key with a HUD prefix, so a shipped language file can
     * translate it without the tables having to be rewritten; text that has no
     * translation is returned unchanged.
     */
    public static String translateHudLabel(final String label) {
        if (label == null || label.isEmpty()) {
            return label;
        }
        // "FREE LOOK" -> mcheli.hud.free_look, and "DIST = ----" -> mcheli.hud.dist:
        // punctuation and the padding around it are dropped instead of being
        // turned into underscores, which used to make the "dist" entry dead.
        String norm = label.trim().toLowerCase().replaceAll("[^a-z0-9]+", "_");
        norm = norm.replaceAll("^_+|_+$", "");
        if (norm.isEmpty()) {
            return label;
        }
        final String key = "mcheli.hud." + norm;
        final String value = translate(key);
        return (value == null || value.equals(key)) ? label : value;
    }

    /**
     * Same, with %s/%d placeholders filled in.
     */
    public static String format(final String key, final Object... args) {
        try {
            return StatCollector.translateToLocalFormatted(key, args);
        }
        catch (Throwable t) {
            return key;
        }
    }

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
        // MCH_Assets lists the folder *or* the contents of the mod jar, so
        // every shipped table is registered in both installations.
        final List files = MCH_Assets.list(langPath, ".lang");
        final List<String> locales = new ArrayList<String>();
        for (final Object o : files) {
            final String source = (String)o;
            final String fileName = MCH_Assets.fileName(source);
            if (!fileName.toLowerCase().endsWith(".lang")) {
                continue;
            }
            final String locale = fileName.substring(0, fileName.length() - 5);
            if (locale.isEmpty() || locales.contains(locale)) {
                continue;
            }
            locales.add(locale);
            try {
                loadFromResource(source, locale);
                MCH_Lib.Log("[mcheli] Loaded language: " + locale, new Object[0]);
            }
            catch (Throwable t) {
                MCH_Lib.Log("[mcheli] Failed to load language " + locale + ": " + t,
                        new Object[0]);
            }
        }
        if (locales.isEmpty()) {
            MCH_Lib.Log("[mcheli] No language tables found in " + langPath, new Object[0]);
        }
    }
    
    private static void loadFromResource(final String source, final String locale) {
        InputStream is = null;
        try {
            is = MCH_Assets.openStream(source);
            loadFromStream(is, locale);
        }
        catch (Throwable t) {
            MCH_Lib.Log("[mcheli] Failed to read " + source + ": " + t, new Object[0]);
        }
        finally {
            closeQuietly(is);
        }
    }
    
    private static void loadFromStream(final InputStream in, final String locale) {
        BufferedReader br = null;
        try {
            // The language manager keeps its own copy of the strings; the
            // UTF-8 reader makes Cyrillic (and any other non-ASCII text)
            // survive, unlike the default platform encoding.
            br = new BufferedReader(new InputStreamReader(in, "UTF-8"));
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                // UTF-8 BOM from Windows editors would corrupt the first key.
                if (line.startsWith("\uFEFF")) {
                    line = line.substring(1).trim();
                }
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
            MCH_Lib.Log("[mcheli] Failed to parse language " + locale + ": " + t, new Object[0]);
        }
        finally {
            closeQuietly(br);
        }
    }
    
    private static void closeQuietly(final Closeable c) {
        if (c != null) {
            try {
                c.close();
            }
            catch (IOException ignored) {
            }
        }
    }
    
    static {
        W_LanguageRegistry.map = new HashMap<String, ArrayList<String>>();
    }
}
