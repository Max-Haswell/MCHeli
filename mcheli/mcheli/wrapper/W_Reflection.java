//Deobfuscated with https://github.com/SimplyProgrammer/Minecraft-Deobfuscator3000 using mappings "D:\mcp_stable-12-1.7.10"!

//Decompiled by Procyon!

package mcheli.wrapper;

import net.minecraft.client.renderer.entity.*;
import cpw.mods.fml.common.*;
import net.minecraft.client.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.multiplayer.*;
import net.minecraft.item.*;
import net.minecraft.entity.*;
import net.minecraft.util.*;
import net.minecraft.server.*;
import net.minecraft.network.*;
import mcheli.*;
import java.util.*;

public class W_Reflection
{
    /**
     * True once the reflective lookup has failed: the answer cannot change at
     * runtime, so a failure is reported once instead of every rendered frame
     * (the old code printed a stack trace for every living entity, which
     * flooded the client log with NoSuchFieldException: renderManager).
     */
    private static boolean renderManagerUnavailable;

    public static RenderManager getRenderManager(final Render render) {
        // 1.7.10 exposes the render manager as a public static field, so the
        // normal code path needs no reflection at all (and, unlike reflection,
        // it keeps working after reobfuscation).
        final RenderManager instance = RenderManager.instance;
        if (instance != null) {
            return instance;
        }
        if (render == null || renderManagerUnavailable) {
            return null;
        }
        try {
            // Fallback: Render#renderManager, a private instance field. In a
            // release build the field is reobfuscated, so only its SRG name is
            // reachable; the old code passed the MCP name twice, which could
            // never succeed.
            return (RenderManager)ObfuscationReflectionHelper.getPrivateValue(
                    (Class)Render.class, (Object)render,
                    new String[] { "renderManager", "field_76990_c" });
        }
        catch (Throwable t) {
            renderManagerUnavailable = true;
            MCH_Lib.Log("[mcheli] Render#renderManager is not accessible; "
                    + "texture replacement while riding is disabled (" + t + ")", new Object[0]);
            return null;
        }
    }
    
    public static void restoreDefaultThirdPersonDistance() {
        setThirdPersonDistance(4.0f);
    }
    
    public static void setThirdPersonDistance(final float dist) {
        if (dist < 0.1) {
            return;
        }
        try {
            final Minecraft mc = Minecraft.getMinecraft();
            ObfuscationReflectionHelper.setPrivateValue((Class)EntityRenderer.class, (Object)mc.entityRenderer, (Object)dist, new String[] { "thirdPersonDistance", "thirdPersonDistance" });
        }
        catch (Exception e2) {
            e2.printStackTrace();
        }
    }
    
    public static float getThirdPersonDistance() {
        try {
            final Minecraft mc = Minecraft.getMinecraft();
            return (float)ObfuscationReflectionHelper.getPrivateValue((Class)EntityRenderer.class, (Object)mc.entityRenderer, new String[] { "thirdPersonDistance", "thirdPersonDistance" });
        }
        catch (Exception e3) {
            e3.printStackTrace();
            return 4.0f;
        }
    }
    
    public static void setCameraRoll(float roll) {
        try {
            roll = MathHelper.wrapAngleTo180_float(roll);
            final Minecraft mc = Minecraft.getMinecraft();
            ObfuscationReflectionHelper.setPrivateValue((Class)EntityRenderer.class, (Object)Minecraft.getMinecraft().entityRenderer, (Object)roll, new String[] { "camRoll", "camRoll" });
            ObfuscationReflectionHelper.setPrivateValue((Class)EntityRenderer.class, (Object)Minecraft.getMinecraft().entityRenderer, (Object)roll, new String[] { "prevCamRoll", "prevCamRoll" });
        }
        catch (Exception e4) {
            e4.printStackTrace();
        }
    }
    
    public static float getPrevCameraRoll() {
        try {
            final Minecraft mc = Minecraft.getMinecraft();
            return (float)ObfuscationReflectionHelper.getPrivateValue((Class)EntityRenderer.class, (Object)Minecraft.getMinecraft().entityRenderer, new String[] { "prevCamRoll", "prevCamRoll" });
        }
        catch (Exception e5) {
            e5.printStackTrace();
            return 0.0f;
        }
    }
    
    public static void restoreCameraZoom() {
        setCameraZoom(1.0f);
    }
    
    public static void setCameraZoom(final float zoom) {
        try {
            final Minecraft mc = Minecraft.getMinecraft();
            ObfuscationReflectionHelper.setPrivateValue((Class)EntityRenderer.class, (Object)mc.entityRenderer, (Object)zoom, new String[] { "cameraZoom", "cameraZoom" });
        }
        catch (Exception e6) {
            e6.printStackTrace();
        }
    }
    
    public static void setItemRenderer(final ItemRenderer r) {
        try {
            final Minecraft mc = Minecraft.getMinecraft();
        }
        catch (Exception e7) {
            e7.printStackTrace();
        }
    }
    
    public static void setCreativeDigSpeed(final int n) {
        try {
            final Minecraft mc = Minecraft.getMinecraft();
            ObfuscationReflectionHelper.setPrivateValue((Class)PlayerControllerMP.class, (Object)mc.playerController, (Object)n, new String[] { "blockHitDelay", "blockHitDelay" });
        }
        catch (Exception e8) {
            e8.printStackTrace();
        }
    }
    
    public static ItemRenderer getItemRenderer() {
        return Minecraft.getMinecraft().entityRenderer.itemRenderer;
    }
    
    public static void setItemRenderer_ItemToRender(final ItemStack itemToRender) {
        try {
            ObfuscationReflectionHelper.setPrivateValue((Class)ItemRenderer.class, (Object)getItemRenderer(), (Object)itemToRender, new String[] { "itemToRender", "itemToRender" });
        }
        catch (Exception e9) {
            e9.printStackTrace();
        }
    }
    
    public static ItemStack getItemRenderer_ItemToRender() {
        try {
            final ItemStack itemstack = (ItemStack)ObfuscationReflectionHelper.getPrivateValue((Class)ItemRenderer.class, (Object)getItemRenderer(), new String[] { "itemToRender", "itemToRender" });
            return itemstack;
        }
        catch (Exception e10) {
            e10.printStackTrace();
            return null;
        }
    }
    
    public static void setItemRendererProgress(final float equippedProgress) {
        try {
            ObfuscationReflectionHelper.setPrivateValue((Class)ItemRenderer.class, (Object)getItemRenderer(), (Object)equippedProgress, new String[] { "equippedProgress", "equippedProgress" });
        }
        catch (Exception e11) {
            e11.printStackTrace();
        }
    }
    
    public static void setBoundingBox(final Entity entity, final AxisAlignedBB bb) {
        try {
            ObfuscationReflectionHelper.setPrivateValue((Class)Entity.class, (Object)entity, (Object)bb, new String[] { "boundingBox", "boundingBox" });
        }
        catch (Exception e12) {
            e12.printStackTrace();
        }
    }
    
    public static List getNetworkManagers() {
        try {
            final List list = (List)ObfuscationReflectionHelper.getPrivateValue((Class)NetworkSystem.class, (Object)MinecraftServer.getServer().getNetworkSystem(), new String[] { "networkManagers", "networkManagers" });
            return list;
        }
        catch (Exception e13) {
            e13.printStackTrace();
            return null;
        }
    }
    
    public static Queue getReceivedPacketsQueue(final NetworkManager nm) {
        try {
            final Queue queue = (Queue)ObfuscationReflectionHelper.getPrivateValue((Class)NetworkManager.class, (Object)nm, new String[] { "receivedPacketsQueue", "receivedPacketsQueue" });
            return queue;
        }
        catch (Exception e14) {
            e14.printStackTrace();
            return null;
        }
    }
    
    public static Queue getSendPacketsQueue(final NetworkManager nm) {
        try {
            final Queue queue = (Queue)ObfuscationReflectionHelper.getPrivateValue((Class)NetworkManager.class, (Object)nm, new String[] { "outboundPacketsQueue", "outboundPacketsQueue" });
            return queue;
        }
        catch (Exception e15) {
            e15.printStackTrace();
            return null;
        }
    }
}
