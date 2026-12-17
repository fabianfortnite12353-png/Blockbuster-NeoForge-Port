package mchorse.blockbuster_pack.client.render;

import mchorse.blockbuster_pack.morphs.ParticleMorph;
import mchorse.blockbuster_pack.morphs.ParticleMorph.MorphParticle;
import mchorse.blockbuster_pack.morphs.SnowstormMorph;
import mchorse.mclib.client.gui.framework.elements.GuiModelRenderer;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.render.RenderingUtilsClient;
import mchorse.mclib.utils.Interpolations;
import mchorse.mclib.utils.MatrixUtils;
import mchorse.metamorph.client.MorphRenderUtils;
import mchorse.metamorph.client.render.IMorphRenderer;
import mchorse.metamorph.client.render.MorphRenderContext;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import javax.vecmath.Matrix4f;
import javax.vecmath.Vector3f;
import javax.vecmath.Vector4f;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.List;

public class ParticleMorphRenderer implements IMorphRenderer<ParticleMorph>
{
    public static final ResourceLocation[] GENERIC = generic();

    public static final float GUI_SCALE = 1.5F;

    private static ResourceLocation[] generic()
    {
        ResourceLocation[] sprites = new ResourceLocation[8];

        for (int i = 0; i < sprites.length; i++)
        {
            sprites[i] = ResourceLocation.parse("textures/particle/generic_" + i + ".png");
        }

        return sprites;
    }

    /* --------------------------------------------------------------------- */
    /* In-world                                                              */
    /* --------------------------------------------------------------------- */

    @Override
    public void render(ParticleMorph morph, LivingEntity entity, double x, double y, double z, float entityYaw, float partialTicks, MorphRenderContext context)
    {
        if (GuiModelRenderer.isRendering() || MorphRenderUtils.isRenderingOnScreen)
        {
            return;
        }

        PoseStack matrices = context == null ? null : context.matrices;

        captureFrame(morph, entity, matrices, partialTicks);

        List<MorphParticle> particles = morph.getMorphParticles();

        if (particles.isEmpty() || matrices == null)
        {
            return;
        }

        matrices.pushPose();

        try
        {
            matrices.translate(x, y, z);

            for (MorphParticle particle : particles)
            {
                this.renderParticle(morph, particle, entity, matrices, partialTicks);
            }
        }
        finally
        {
            matrices.popPose();
        }
    }

    private void renderParticle(ParticleMorph morph, MorphParticle particle, LivingEntity entity, PoseStack matrices, float partialTicks)
    {
        double x = Interpolations.lerp(particle.prevX, particle.x, partialTicks) + morph.vanillaX;
        double y = Interpolations.lerp(particle.prevY, particle.y, partialTicks) + morph.vanillaY;
        double z = Interpolations.lerp(particle.prevZ, particle.z, partialTicks) + morph.vanillaZ;
        double scale = Interpolations.envelope(particle.timer + partialTicks, morph.lifeSpan, morph.fade);

        matrices.pushPose();

        try
        {
            matrices.translate(x, y, z);
            matrices.scale((float) scale, (float) scale, (float) scale);

            if (morph.yaw)
            {
                matrices.mulPose(Axis.YP.rotationDegrees(Interpolations.lerp(particle.prevYaw, particle.yaw, partialTicks)));
            }

            if (morph.pitch)
            {
                matrices.mulPose(Axis.XP.rotationDegrees(Interpolations.lerp(particle.prevPitch, particle.pitch, partialTicks)));
            }

            if (morph.yaw || morph.pitch)
            {
                this.renderUnrotated(particle, entity, partialTicks);
            }
            else
            {
                MorphRenderUtils.render(particle.morph, entity, 0, 0, 0, 0, partialTicks);
            }
        }
        finally
        {
            matrices.popPose();
        }
    }

    private void renderUnrotated(MorphParticle particle, LivingEntity entity, float partialTicks)
    {
        if (entity == null)
        {
            MorphRenderUtils.render(particle.morph, null, 0, 0, 0, 0, partialTicks);

            return;
        }

        float yaw = entity.getYRot();
        float pitch = entity.getXRot();
        float yawHead = entity.yHeadRot;
        float yawBody = entity.yBodyRot;
        float prevYaw = entity.yRotO;
        float prevPitch = entity.xRotO;
        float prevYawHead = entity.yHeadRotO;
        float prevYawBody = entity.yBodyRotO;

        entity.setYRot(0);
        entity.yRotO = 0;
        entity.yHeadRot = entity.yHeadRotO = 0;
        entity.setXRot(0);
        entity.xRotO = 0;
        entity.yBodyRot = entity.yBodyRotO = 0;

        try
        {
            MorphRenderUtils.render(particle.morph, entity, 0, 0, 0, 0, partialTicks);
        }
        finally
        {
            entity.setYRot(yaw);
            entity.setXRot(pitch);
            entity.yHeadRot = yawHead;
            entity.yBodyRot = yawBody;
            entity.yRotO = prevYaw;
            entity.xRotO = prevPitch;
            entity.yHeadRotO = prevYawHead;
            entity.yBodyRotO = prevYawBody;
        }
    }

    /* --------------------------------------------------------------------- */
    /* The emitter anchor capture                                            */
    /* --------------------------------------------------------------------- */

    public static void captureFrame(ParticleMorph morph, LivingEntity entity, PoseStack matrices, float partialTicks)
    {
        Matrix4f captured = MatrixUtils.matrix;

        if (captured != null && matrices != null)
        {
            Matrix4f parent = new Matrix4f(captured);

            parent.invert();
            parent.mul(RenderingUtilsClient.toVecmath(matrices.last().pose()));

            Vector4f zero = SnowstormMorph.calculateGlobal(parent, entity, 0, 0, 0, partialTicks);

            Vector3f ax = new Vector3f(parent.m00, parent.m01, parent.m02);
            Vector3f ay = new Vector3f(parent.m10, parent.m11, parent.m12);
            Vector3f az = new Vector3f(parent.m20, parent.m21, parent.m22);

            ax.normalize();
            ay.normalize();
            az.normalize();

            morph.lastRotation.setRow(0, ax);
            morph.lastRotation.setRow(1, ay);
            morph.lastRotation.setRow(2, az);

            morph.lastGlobal.x = zero.x;
            morph.lastGlobal.y = zero.y;
            morph.lastGlobal.z = zero.z;
        }
        else
        {
            morph.lastRotation.setIdentity();

            if (entity != null)
            {
                morph.lastGlobal.x = Interpolations.lerp(entity.xo, entity.getX(), partialTicks);
                morph.lastGlobal.y = Interpolations.lerp(entity.yo, entity.getY(), partialTicks);
                morph.lastGlobal.z = Interpolations.lerp(entity.zo, entity.getZ(), partialTicks);
            }
        }
    }

    /* --------------------------------------------------------------------- */
    /* On screen (GUI)                                                       */
    /* --------------------------------------------------------------------- */

    @Override
    public void renderOnScreen(ParticleMorph morph, Player player, int x, int y, float scale, float alpha)
    {
        GuiGraphics context = GuiDraw.getDrawContext();

        if (context == null)
        {
            return;
        }

        int size = (int) (scale * GUI_SCALE);

        context.blit(GENERIC[spriteIndex(System.currentTimeMillis())],
            x - size / 2, y - size + size / 8, size, size, 0, 0, 8, 8, 8, 8);
    }

    public static int spriteIndex(long millis)
    {
        double factor = millis % 1000 / 500.0 - 1;
        int index = (int) Math.floor(Math.abs(factor * factor) * 8);

        return index < 0 ? 0 : (index > 7 ? 7 : index);
    }
}
