//Deobfuscated with https://github.com/SimplyProgrammer/Minecraft-Deobfuscator3000 using mappings "D:\mcp_stable-12-1.7.10"!

//Decompiled by Procyon!

package mcheli.container;

import mcheli.wrapper.*;
import cpw.mods.fml.relauncher.*;
import java.util.*;
import net.minecraft.entity.*;
import mcheli.aircraft.*;
import org.lwjgl.opengl.*;
import mcheli.*;
import net.minecraft.util.*;

@SideOnly(Side.CLIENT)
public class MCH_RenderContainer extends W_Render
{
    public static final Random rand;
    
    public MCH_RenderContainer() {
        this.shadowSize = 0.5f;
    }
    
    public void doRender(final Entity entity, final double posX, final double posY, final double posZ, final float par8, final float tickTime) {
        if (MCH_RenderAircraft.shouldSkipRender(entity)) {
            return;
        }
        GL11.glPushMatrix();
        GL11.glEnable(2884);
        GL11.glTranslated(posX, posY - 0.2, posZ);
        final float yaw = MCH_Lib.smoothRot(entity.rotationYaw, entity.prevRotationYaw, tickTime);
        final float pitch = MCH_Lib.smoothRot(entity.rotationPitch, entity.prevRotationPitch, tickTime);
        GL11.glRotatef(yaw, 0.0f, -1.0f, 0.0f);
        GL11.glRotatef(pitch, 1.0f, 0.0f, 0.0f);
        GL11.glColor4f(0.75f, 0.75f, 0.75f, 1.0f);
        this.bindTexture("textures/container.png");
        // The model is split into two groups (body / lid in container.obj), so
        // the lid can be rotated around its hinge like a chest lid instead of
        // being part of one rigid mesh. When the model has no groups (an
        // older/modified asset), the whole thing is drawn as before.
        final float lid = getLidAngle(entity, tickTime);
        if (MCH_ModelManager.hasPart("container", "body")) {
            MCH_ModelManager.renderPart("container", "body");
            GL11.glPushMatrix();
            // Hinge: the seam between lid and body (y = 0.52 in model space)
            // along the back edge (z = -0.69), so the lid tips backwards like
            // a chest lid instead of sliding out of the box.
            GL11.glTranslatef(0.0f, 0.52f, -0.69f);
            GL11.glRotatef(-lid * 90.0f, 1.0f, 0.0f, 0.0f);
            GL11.glTranslatef(0.0f, -0.52f, 0.69f);
            MCH_ModelManager.renderPart("container", "lid");
            GL11.glPopMatrix();
        }
        else {
            MCH_ModelManager.render("container");
        }
        GL11.glPopMatrix();
    }
    
    /**
     * Interpolated lid angle in the 0..1 range (0 = closed, 1 = fully open).
     */
    private static float getLidAngle(final Entity entity, final float tickTime) {
        if (!(entity instanceof MCH_EntityContainer)) {
            return 0.0f;
        }
        final MCH_EntityContainer container = (MCH_EntityContainer)entity;
        float angle = container.prevLidAngle + (container.lidAngle - container.prevLidAngle) * tickTime;
        if (angle < 0.0f) {
            angle = 0.0f;
        }
        if (angle > 1.0f) {
            angle = 1.0f;
        }
        return angle;
    }

    @Override
    protected ResourceLocation getEntityTexture(final Entity entity) {
        return MCH_RenderContainer.TEX_DEFAULT;
    }
    
    static {
        rand = new Random();
    }
}
