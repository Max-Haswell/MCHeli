//Deobfuscated with https://github.com/SimplyProgrammer/Minecraft-Deobfuscator3000 using mappings "D:\mcp_stable-12-1.7.10"!

//Decompiled by Procyon!

package mcheli.wrapper;

import net.minecraft.client.model.*;
import net.minecraft.util.*;
import cpw.mods.fml.common.*;
import net.minecraftforge.client.model.*;
import mcheli.wrapper.modelloader.*;

public abstract class W_ModelBase extends ModelBase
{
    private static IModelCustomLoader objLoader;
    private static IModelCustomLoader mqoLoader;
    
    public static IModelCustom loadModel(final String name) throws IllegalArgumentException, ModelFormatException {
        final ResourceLocation resource = new ResourceLocation("mcheli", name);
        final String path = resource.getResourcePath();
        final int i = path.lastIndexOf(46);
        if (i == -1) {
            FMLLog.severe("The resource name %s is not valid", new Object[] { resource });
            throw new IllegalArgumentException("The resource name is not valid");
        }
        final String test = path.substring(i);
        if (path.substring(i).equalsIgnoreCase(".mqo")) {
            return W_ModelBase.mqoLoader.loadInstance(resource);
        }
        if (path.substring(i).equalsIgnoreCase(".obj")) {
            return W_ModelBase.objLoader.loadInstance(resource);
        }
        return AdvancedModelLoader.loadModel(resource);
    }
    
    /**
     * Parses a model straight from a stream.
     *
     * Models are registered during pre-initialisation, at which point the
     * client resource manager has not loaded any pack yet, so going through
     * ResourceLocation/getResource() always failed there. Reading the file
     * directly (from the jar, an unpacked folder or the classpath) removes
     * that dependency - the geometry only needs to be in memory by the time
     * something is rendered.
     */
    public static IModelCustom loadModel(final String name, final java.io.InputStream stream)
            throws IllegalArgumentException, ModelFormatException {
        if (name == null || stream == null) {
            return null;
        }
        final String lower = name.toLowerCase();
        if (lower.endsWith(".mqo")) {
            return (IModelCustom)new W_MetasequoiaObject(name, stream);
        }
        if (lower.endsWith(".obj")) {
            return (IModelCustom)new W_WavefrontObject(name, stream);
        }
        return null;
    }

    static {
        W_ModelBase.objLoader = (IModelCustomLoader)new W_ObjModelLoader();
        W_ModelBase.mqoLoader = (IModelCustomLoader)new W_MqoModelLoader();
    }
}
