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
    private static boolean entityRendererFieldsReported;
    private static boolean boundingBoxFieldReported;
    private static final Set<String> clientFieldsReported = new HashSet<String>();

    /**
     * EntityRenderer keeps its camera state in private fields. In a release
     * build they only exist under their SRG names, so both spellings are
     * passed: the MCP one (development) and the SRG one (production).
     */
    private static final String[] F_THIRD_PERSON_DISTANCE = { "thirdPersonDistance", "field_78490_B" };
    private static final String[] F_CAM_ROLL = { "camRoll", "field_78495_O" };
    private static final String[] F_PREV_CAM_ROLL = { "prevCamRoll", "field_78505_P" };
    private static final String[] F_CAMERA_ZOOM = { "cameraZoom", "field_78503_V" };

    /**
     * Same story for the fields the first-person rendering tweaks touch: the
     * MCP names below only exist in a development setup. In a release build the
     * fields are field_78453_b (itemToRender), field_78454_c (equippedProgress)
     * and field_78781_i (blockHitDelay), and passing the MCP spelling twice
     * produced "NoSuchFieldException: itemToRender" on every client tick.
     */
    private static final String[] F_ITEM_TO_RENDER = { "itemToRender", "field_78453_b" };
    private static final String[] F_EQUIPPED_PROGRESS = { "equippedProgress", "field_78454_c" };
    private static final String[] F_BLOCK_HIT_DELAY = { "blockHitDelay", "field_78781_i" };
    private static final String[] F_NETWORK_MANAGERS = { "networkManagers", "field_151272_f" };
    private static final String[] F_RECEIVED_PACKETS_QUEUE = { "receivedPacketsQueue", "field_150748_i" };
    private static final String[] F_OUTBOUND_PACKETS_QUEUE = { "outboundPacketsQueue", "field_150745_j" };

    /**
     * These setters run several times per tick, so a failure used to print a
     * stack trace hundreds of times (the log had 741 copies of
     * "NoSuchFieldException: cameraZoom"). It is reported once instead.
     */
    private static void reportCameraFieldFailure(final Exception e) {
        if (entityRendererFieldsReported) {
            return;
        }
        entityRendererFieldsReported = true;
        MCH_Lib.Log("[mcheli] Camera fields of EntityRenderer are not accessible; "
                + "zoom and roll effects while riding are disabled (" + e + ")");
    }

    /**
     * Reports a missing client field once per field and session: the callers run
     * every tick, so an unconditional stack trace floods the log (the reported
     * log had hundreds of copies of "NoSuchFieldException: itemToRender").
     */
    private static void reportClientFieldFailure(final String field, final Exception e) {
        if (!clientFieldsReported.add(field)) {
            return;
        }
        MCH_Lib.Log("[mcheli] Client field " + field + " is not accessible, the related "
                + "tweak is disabled for this session (" + e + ")");
    }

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
                    + "texture replacement while riding is disabled (" + t + ")");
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
            ObfuscationReflectionHelper.setPrivateValue((Class)EntityRenderer.class, (Object)mc.entityRenderer, (Object)dist, W_Reflection.F_THIRD_PERSON_DISTANCE);
        }
        catch (Exception e2) {
            reportCameraFieldFailure(e2);
        }
    }
    
    public static float getThirdPersonDistance() {
        try {
            final Minecraft mc = Minecraft.getMinecraft();
            return (float)ObfuscationReflectionHelper.getPrivateValue((Class)EntityRenderer.class, (Object)mc.entityRenderer, W_Reflection.F_THIRD_PERSON_DISTANCE);
        }
        catch (Exception e3) {
            reportCameraFieldFailure(e3);
            return 4.0f;
        }
    }
    
    public static void setCameraRoll(float roll) {
        try {
            roll = MathHelper.wrapAngleTo180_float(roll);
            final Minecraft mc = Minecraft.getMinecraft();
            ObfuscationReflectionHelper.setPrivateValue((Class)EntityRenderer.class, (Object)Minecraft.getMinecraft().entityRenderer, (Object)roll, W_Reflection.F_CAM_ROLL);
            ObfuscationReflectionHelper.setPrivateValue((Class)EntityRenderer.class, (Object)Minecraft.getMinecraft().entityRenderer, (Object)roll, W_Reflection.F_PREV_CAM_ROLL);
        }
        catch (Exception e4) {
            reportCameraFieldFailure(e4);
        }
    }
    
    public static float getPrevCameraRoll() {
        try {
            final Minecraft mc = Minecraft.getMinecraft();
            return (float)ObfuscationReflectionHelper.getPrivateValue((Class)EntityRenderer.class, (Object)Minecraft.getMinecraft().entityRenderer, W_Reflection.F_PREV_CAM_ROLL);
        }
        catch (Exception e5) {
            reportCameraFieldFailure(e5);
            return 0.0f;
        }
    }
    
    public static void restoreCameraZoom() {
        setCameraZoom(1.0f);
    }
    
    public static void setCameraZoom(final float zoom) {
        try {
            final Minecraft mc = Minecraft.getMinecraft();
            ObfuscationReflectionHelper.setPrivateValue((Class)EntityRenderer.class, (Object)mc.entityRenderer, (Object)zoom, W_Reflection.F_CAMERA_ZOOM);
        }
        catch (Exception e6) {
            reportCameraFieldFailure(e6);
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
            ObfuscationReflectionHelper.setPrivateValue((Class)PlayerControllerMP.class, (Object)mc.playerController, (Object)n, W_Reflection.F_BLOCK_HIT_DELAY);
        }
        catch (Exception e8) {
            reportClientFieldFailure("blockHitDelay", e8);
        }
    }
    
    public static ItemRenderer getItemRenderer() {
        return Minecraft.getMinecraft().entityRenderer.itemRenderer;
    }
    
    public static void setItemRenderer_ItemToRender(final ItemStack itemToRender) {
        try {
            ObfuscationReflectionHelper.setPrivateValue((Class)ItemRenderer.class, (Object)getItemRenderer(), (Object)itemToRender, W_Reflection.F_ITEM_TO_RENDER);
        }
        catch (Exception e9) {
            reportClientFieldFailure("itemToRender", e9);
        }
    }
    
    public static ItemStack getItemRenderer_ItemToRender() {
        try {
            final ItemStack itemstack = (ItemStack)ObfuscationReflectionHelper.getPrivateValue((Class)ItemRenderer.class, (Object)getItemRenderer(), W_Reflection.F_ITEM_TO_RENDER);
            return itemstack;
        }
        catch (Exception e10) {
            reportClientFieldFailure("itemToRender", e10);
            return null;
        }
    }
    
    public static void setItemRendererProgress(final float equippedProgress) {
        try {
            ObfuscationReflectionHelper.setPrivateValue((Class)ItemRenderer.class, (Object)getItemRenderer(), (Object)equippedProgress, W_Reflection.F_EQUIPPED_PROGRESS);
        }
        catch (Exception e11) {
            reportClientFieldFailure("equippedProgress", e11);
        }
    }
    
    /**
     * Entity#boundingBox is final in 1.7.10, so the aircraft has to replace it
     * reflectively. The old code passed the MCP name twice, which is useless:
     * in a release build the field only exists under its SRG name, and that
     * made every aircraft construction print "NoSuchFieldException:
     * boundingBox". Both spellings are passed now and ObfuscationReflectionHelper
     * maps them onto whatever the running game actually calls the field.
     */
    public static void setBoundingBox(final Entity entity, final AxisAlignedBB bb) {
        if (entity == null || bb == null) {
            return;
        }
        try {
            ObfuscationReflectionHelper.setPrivateValue((Class)Entity.class, (Object)entity, (Object)bb, new String[] { "boundingBox", "field_70121_D" });
        }
        catch (Exception e) {
            if (!boundingBoxFieldReported) {
                boundingBoxFieldReported = true;
                MCH_Lib.Log("[mcheli] Entity#boundingBox is not writable, custom aircraft hitboxes are disabled (" + e + ")");
            }
        }
    }

    public static List getNetworkManagers() {
        try {
            final List list = (List)ObfuscationReflectionHelper.getPrivateValue((Class)NetworkSystem.class, (Object)MinecraftServer.getServer().getNetworkSystem(), W_Reflection.F_NETWORK_MANAGERS);
            return list;
        }
        catch (Exception e13) {
            e13.printStackTrace();
            return null;
        }
    }
    
    public static Queue getReceivedPacketsQueue(final NetworkManager nm) {
        try {
            final Queue queue = (Queue)ObfuscationReflectionHelper.getPrivateValue((Class)NetworkManager.class, (Object)nm, W_Reflection.F_RECEIVED_PACKETS_QUEUE);
            return queue;
        }
        catch (Exception e14) {
            e14.printStackTrace();
            return null;
        }
    }
    
    public static Queue getSendPacketsQueue(final NetworkManager nm) {
        try {
            final Queue queue = (Queue)ObfuscationReflectionHelper.getPrivateValue((Class)NetworkManager.class, (Object)nm, W_Reflection.F_OUTBOUND_PACKETS_QUEUE);
            return queue;
        }
        catch (Exception e15) {
            e15.printStackTrace();
            return null;
        }
    }
}
