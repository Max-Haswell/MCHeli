//Deobfuscated with https://github.com/SimplyProgrammer/Minecraft-Deobfuscator3000 using mappings "D:\mcp_stable-12-1.7.10"!

//Decompiled by Procyon!

package mcheli;

import cpw.mods.fml.relauncher.*;
import net.minecraftforge.client.model.*;
import net.minecraft.client.model.*;
import java.io.*;
import mcheli.wrapper.*;
import mcheli.wrapper.modelloader.*;
import java.util.*;

@SideOnly(Side.CLIENT)
public class MCH_ModelManager extends W_ModelBase
{
    /** Model formats the mod ships, in the order they are tried. */
    private static final String[] MODEL_EXTENSIONS = { ".mqo", ".obj", ".tcn" };

    private static MCH_ModelManager instance;
    private static HashMap<String, IModelCustom> map;
    private static ModelRenderer defaultModel;
    private static boolean forceReloadMode;
    private static Random rand;
    
    private MCH_ModelManager() {
        MCH_ModelManager.map = new HashMap<String, IModelCustom>();
        MCH_ModelManager.defaultModel = null;
        (MCH_ModelManager.defaultModel = new ModelRenderer((ModelBase)this, 0, 0)).addBox(-5.0f, -5.0f, -5.0f, 10, 10, 10, 0.0f);
    }
    
    public static void setForceReloadMode(final boolean b) {
        MCH_ModelManager.forceReloadMode = b;
    }
    
    public static IModelCustom load(final String path, final String name) {
        if (name == null || name.isEmpty()) {
            return null;
        }
        return load(path + "/" + name);
    }
    
    public static IModelCustom load(final String name) {
        if (name == null || name.isEmpty()) {
            return null;
        }
        final IModelCustom obj = MCH_ModelManager.map.get(name);
        if (obj != null) {
            if (!MCH_ModelManager.forceReloadMode) {
                return obj;
            }
            MCH_ModelManager.map.remove(name);
        }
        IModelCustom model = null;
        try {
            // The model may live in an unpacked folder, inside the mod jar or
            // on the development classpath; new File(sourcePath + ...) only
            // ever sees the first case, which is why a normal installation had
            // no models at all.
            final String base = "/assets/mcheli/models/" + name;
            String chosen = null;
            for (int i = 0; i < MCH_ModelManager.MODEL_EXTENSIONS.length; ++i) {
                final String candidate = base + MCH_ModelManager.MODEL_EXTENSIONS[i];
                if (MCH_Assets.exists(candidate)) {
                    chosen = candidate;
                    break;
                }
            }
            if (chosen != null) {
                final String relative = W_ResourcePath.getModelPath()
                        + chosen.substring("/assets/mcheli/".length());
                java.io.InputStream stream = null;
                try {
                    // Read the file directly: model registration happens during
                    // pre-initialisation, when the client resource manager has
                    // not loaded any resource pack yet.
                    stream = MCH_Assets.openStream(chosen);
                    model = W_ModelBase.loadModel(relative, stream);
                }
                finally {
                    if (stream != null) {
                        try {
                            stream.close();
                        }
                        catch (Exception ignored) {
                        }
                    }
                }
                if (model == null) {
                    // Unsupported format for the direct reader (.tcn or
                    // anything AdvancedModelLoader knows): let Forge handle it.
                    model = W_ModelBase.loadModel(relative);
                }
            }
            else {
                MCH_Lib.DbgLog(true, "[mcheli] Model not found: " + name, new Object[0]);
            }
        }
        catch (Exception e) {
            MCH_Lib.Log("[mcheli] Cannot load model %s: %s", name, e);
            model = null;
        }
        if (model != null) {
            MCH_ModelManager.map.put(name, model);
            return model;
        }
        return null;
    }
    
    public static void render(final String path, final String name) {
        render(path + "/" + name);
    }
    
    public static void render(final String name) {
        final IModelCustom model = MCH_ModelManager.map.get(name);
        if (model != null) {
            model.renderAll();
        }
        else if (MCH_ModelManager.defaultModel != null) {}
    }
    
    /**
     * True when the named model is loaded and carries a group with that name.
     * Lets a renderer fall back to the whole model when an asset lacks the
     * groups a newer renderer expects.
     */
    public static boolean hasPart(final String name, final String partName) {
        final IModelCustom model = MCH_ModelManager.map.get(name);
        if (model instanceof W_ModelCustom) {
            return ((W_ModelCustom)model).containsPart(partName);
        }
        return false;
    }

    public static void renderPart(final String name, final String partName) {
        final IModelCustom model = MCH_ModelManager.map.get(name);
        if (model != null) {
            model.renderPart(partName);
        }
    }
    
    public static void renderLine(final String path, final String name, final int startLine, final int maxLine) {
        final IModelCustom model = MCH_ModelManager.map.get(path + "/" + name);
        if (model instanceof W_ModelCustom) {
            ((W_ModelCustom)model).renderAllLine(startLine, maxLine);
        }
    }
    
    public static void render(final String path, final String name, final int startFace, final int maxFace) {
        final IModelCustom model = MCH_ModelManager.map.get(path + "/" + name);
        if (model instanceof W_ModelCustom) {
            ((W_ModelCustom)model).renderAll(startFace, maxFace);
        }
    }
    
    public static int getVertexNum(final String path, final String name) {
        final IModelCustom model = MCH_ModelManager.map.get(path + "/" + name);
        if (model instanceof W_ModelCustom) {
            return ((W_ModelCustom)model).getVertexNum();
        }
        return 0;
    }
    
    public static W_ModelCustom get(final String path, final String name) {
        final IModelCustom model = MCH_ModelManager.map.get(path + "/" + name);
        if (model instanceof W_ModelCustom) {
            return (W_ModelCustom)model;
        }
        return null;
    }
    
    public static W_ModelCustom getRandome() {
        final int size = MCH_ModelManager.map.size();
        if (size <= 0) {
            return null;
        }
        for (int i = 0; i < 10; ++i) {
            int idx = 0;
            final int index = MCH_ModelManager.rand.nextInt(size);
            for (final IModelCustom model : MCH_ModelManager.map.values()) {
                if (idx >= index && model instanceof W_ModelCustom) {
                    return (W_ModelCustom)model;
                }
                ++idx;
            }
        }
        return null;
    }
    
    public static boolean containsModel(final String path, final String name) {
        return containsModel(path + "/" + name);
    }
    
    public static boolean containsModel(final String name) {
        return MCH_ModelManager.map.containsKey(name);
    }
    
    static {
        MCH_ModelManager.instance = new MCH_ModelManager();
        MCH_ModelManager.forceReloadMode = false;
        MCH_ModelManager.rand = new Random();
    }
}
