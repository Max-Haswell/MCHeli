package mcheli;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

/**
 * Access to the mod resources (assets/mcheli/...).
 *
 * MCHeli ships as a jar, but the 1.0.4 code opened every data file with
 * <code>new File(MCH_MOD.sourcePath + "/assets/mcheli/...")</code>. That path
 * points *inside* the archive, so it never exists: the aircraft/weapon/HUD
 * tables could not be listed, no aircraft items were registered (hence they
 * were missing from NEI and the creative tabs), the models were never found
 * (hence "no models/textures") and writing sounds.json failed with
 * FileNotFoundException.
 *
 * This helper resolves the same paths in all three situations:
 *   1. an unpacked folder (mods/mcheli/assets/...) - editable by the user,
 *   2. the mod jar itself (mods/MCHeli-vX.jar!),
 *   3. the development classpath (gradle run).
 */
public final class MCH_Assets
{
    private static Set<String> archiveEntries;
    private static boolean archiveChecked;

    /** Logging has to survive the very early load stages, when the proxy is
     *  not assigned yet (MCH_Lib.Log asks the proxy for the side). */
    private static void log(final String msg) {
        if (MCH_MOD.proxy != null) {
            MCH_Lib.Log(msg, new Object[0]);
        }
        else {
            System.out.println("[mcheli] " + msg);
        }
    }

    private MCH_Assets() {
    }

    /**
     * "/home/user/.minecraft/mods/MCHeli.jar/assets/mcheli/helicopters"
     * -&gt; "/assets/mcheli/helicopters"
     */
    public static String assetPath(final String path) {
        if (path == null) {
            return "/";
        }
        final String p = path.replace('\\', '/');
        String asset;
        final int i = p.indexOf("/assets/");
        if (i >= 0) {
            asset = p.substring(i);
        }
        else if (p.startsWith("assets/")) {
            asset = "/" + p;
        }
        else {
            asset = p.startsWith("/") ? p : "/" + p;
        }
        // "…/lang/" and "…/lang" must describe the same directory.
        while (asset.length() > 1 && asset.endsWith("/")) {
            asset = asset.substring(0, asset.length() - 1);
        }
        return asset;
    }

    /** True when the mod runs from an archive (a normal installation). */
    public static boolean isArchive() {
        final String src = MCH_MOD.sourcePath;
        if (src == null) {
            return false;
        }
        final String lower = src.toLowerCase();
        return lower.endsWith(".jar") || lower.endsWith(".zip");
    }

    private static synchronized Set<String> archiveEntries() {
        if (archiveChecked) {
            return archiveEntries;
        }
        archiveChecked = true;
        if (!isArchive()) {
            return null;
        }
        try {
            final JarFile jar = new JarFile(MCH_MOD.sourcePath);
            final Set<String> set = new HashSet<String>();
            final Enumeration<JarEntry> entries = jar.entries();
            while (entries.hasMoreElements()) {
                set.add(entries.nextElement().getName());
            }
            jar.close();
            archiveEntries = set;
        }
        catch (Exception e) {
            MCH_Assets.log("Cannot read the mod archive: " + e);
        }
        return archiveEntries;
    }

    /**
     * Lists the files of one resource directory, e.g.
     * list(sourcePath + "/assets/mcheli/", ...) or list(dir, ".txt").
     *
     * Every returned string is a path that openStream() understands: either an
     * absolute file path or an archive/classpath path ("/assets/mcheli/...").
     */
    public static List<String> list(final String dirPath, final String suffix) {
        final List<String> out = new ArrayList<String>();
        if (dirPath == null) {
            return out;
        }
        final String dir = dirPath.replace('\\', '/');
        final String sfx = (suffix == null) ? "" : suffix.toLowerCase();

        // 1. an unpacked folder next to the game (the user can edit these)
        final File folder = new File(dir);
        if (folder.isDirectory()) {
            final File[] files = folder.listFiles();
            if (files != null) {
                for (int i = 0; i < files.length; ++i) {
                    final File f = files[i];
                    if (f.isFile() && f.getName().toLowerCase().endsWith(sfx)) {
                        out.add(f.getAbsolutePath());
                    }
                }
            }
        }
        if (!out.isEmpty()) {
            Collections.sort(out);
            return out;
        }

        // 2. inside the mod jar
        final String prefix = assetPath(dir) + "/";
        final String entryPrefix = prefix.substring(1);
        final int slashOffset = entryPrefix.length();
        final Set<String> entries = archiveEntries();
        if (entries != null) {
            for (final String e : entries) {
                if (e.startsWith(entryPrefix) && e.toLowerCase().endsWith(sfx)
                        && e.indexOf('/', slashOffset) < 0) {
                    out.add("/" + e);
                }
            }
        }

        // 3. a classpath folder (development runs)
        if (out.isEmpty()) {
            try {
                final URL url = MCH_Assets.class.getResource(prefix);
                if (url != null && "file".equalsIgnoreCase(url.getProtocol())) {
                    final File devFolder = new File(url.toURI());
                    final File[] files = devFolder.listFiles();
                    if (files != null) {
                        for (int i = 0; i < files.length; ++i) {
                            final File f = files[i];
                            if (f.isFile() && f.getName().toLowerCase().endsWith(sfx)) {
                                out.add(f.getAbsolutePath());
                            }
                        }
                    }
                }
            }
            catch (Exception e) {
                MCH_Assets.log("Cannot list " + prefix + ": " + e);
            }
        }

        Collections.sort(out);
        return out;
    }

    /** True when the resource exists on disk or inside the mod jar. */
    public static boolean exists(final String path) {
        if (path == null) {
            return false;
        }
        final String p = path.replace('\\', '/');
        if (new File(p).isFile()) {
            return true;
        }
        final String asset = assetPath(p);
        final Set<String> entries = archiveEntries();
        if (entries != null && entries.contains(asset.substring(1))) {
            return true;
        }
        return MCH_Assets.class.getResource(asset) != null;
    }

    /** Opens a resource from disk, from the jar or from the classpath. */
    public static InputStream openStream(final String path) throws IOException {
        if (path == null) {
            throw new IOException("null asset path");
        }
        final String p = path.replace('\\', '/');
        final File file = new File(p);
        if (file.isFile()) {
            return new BufferedInputStream(new FileInputStream(file));
        }
        final String asset = assetPath(p);
        final InputStream is = MCH_Assets.class.getResourceAsStream(asset);
        if (is != null) {
            return new BufferedInputStream(is);
        }
        throw new IOException("missing asset: " + path);
    }

    /** "a/b/ah-6.txt" -&gt; "ah-6.txt" */
    public static String fileName(final String path) {
        if (path == null) {
            return "";
        }
        final String p = path.replace('\\', '/');
        final int i = p.lastIndexOf('/');
        return (i < 0) ? p : p.substring(i + 1);
    }

    /** "a/b/ah-6.txt" with suffix ".txt" -&gt; "ah-6" */
    public static String baseName(final String path, final String suffix) {
        String name = fileName(path);
        if (suffix != null && name.toLowerCase().endsWith(suffix.toLowerCase())) {
            name = name.substring(0, name.length() - suffix.length());
        }
        return name;
    }
}
