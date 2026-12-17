package mchorse.blockbuster_pack.client.render;

import mchorse.blockbuster.client.RenderingHandler;
import mchorse.blockbuster.client.particles.emitter.BedrockEmitter;
import mchorse.blockbuster_pack.morphs.SnowstormClient;
import mchorse.blockbuster_pack.morphs.SnowstormClient.State;
import mchorse.blockbuster_pack.morphs.SnowstormMorph;
import mchorse.mclib.client.gui.framework.elements.GuiModelRenderer;
import mchorse.mclib.client.render.RenderingUtilsClient;
import mchorse.mclib.utils.Interpolations;
import mchorse.mclib.utils.MatrixUtils;
import mchorse.metamorph.client.MorphRenderUtils;
import mchorse.metamorph.client.render.IMorphRenderer;
import mchorse.metamorph.client.render.MorphRenderContext;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import com.mojang.blaze3d.vertex.PoseStack;
import javax.vecmath.Matrix4f;
import javax.vecmath.Vector4f;

public class SnowstormMorphRenderer implements IMorphRenderer<SnowstormMorph>
{
    /* --------------------------------------------------------------------- */
    /* In-world                                                              */
    /* --------------------------------------------------------------------- */

    @Override
    public void render(SnowstormMorph morph, LivingEntity target, double x, double y, double z, float entityYaw, float partialTicks, MorphRenderContext context)
    {
        SnowstormClient client = client();

        if (client == null || target == null)
        {
            return;
        }

        if (GuiModelRenderer.isRendering() || MorphRenderUtils.isRenderingOnScreen)
        {
            return;
        }

        State state = client.state(morph);

        client.reloadIfStale(morph, state);

        BedrockEmitter emitter = client.emitter(morph);
        PoseStack matrices = context == null ? null : context.matrices;
        Matrix4f captured = MatrixUtils.matrix;

        if (captured != null && matrices != null)
        {
            MatrixUtils.Transformation transformation = MatrixUtils.extractTransformations(
                captured, RenderingUtilsClient.toVecmath(matrices.last().pose()), MatrixUtils.MatrixMajor.COLUMN);

            Vector4f zero = SnowstormMorph.calculateGlobal(transformation.translation, target, 0, 0, 0, partialTicks);

            /* Once per tick, not once per frame: prev-state is what the engine
             * interpolates against, so advancing it every frame would collapse
             * the interpolation to nothing. */
            if (state.lastAge != morph.age)
            {
                emitter.prevRotation.set(emitter.rotation);
                emitter.prevGlobal.set(emitter.lastGlobal);
            }

            state.lastAge = morph.age;

            emitter.lastGlobal.x = zero.x;
            emitter.lastGlobal.y = zero.y;
            emitter.lastGlobal.z = zero.z;

            emitter.translation.set(morph.cachedTranslation);

            emitter.rotation.set(transformation.getRotation3f());

            emitter.scale[0] = transformation.scale.m00;
            emitter.scale[1] = transformation.scale.m11;
            emitter.scale[2] = transformation.scale.m22;
        }
        else
        {
            emitter.lastGlobal.x = Interpolations.lerp(target.xo, target.getX(), partialTicks);
            emitter.lastGlobal.y = Interpolations.lerp(target.yo, target.getY(), partialTicks);
            emitter.lastGlobal.z = Interpolations.lerp(target.zo, target.getZ(), partialTicks);
            emitter.rotation.setIdentity();
        }

        client.mirrorLastEmitters(state, emitter);

        RenderingHandler.addEmitter(emitter, target);
        client.update(morph);
    }

    /* --------------------------------------------------------------------- */
    /* On screen (GUI)                                                       */
    /* --------------------------------------------------------------------- */

    @Override
    public void renderOnScreen(SnowstormMorph morph, Player player, int x, int y, float scale, float alpha)
    {
        SnowstormClient client = client();

        if (client == null)
        {
            return;
        }

        client.emitter(morph).renderOnScreen(x, y, scale);
    }

    private static SnowstormClient client()
    {
        return SnowstormMorph.CLIENT instanceof SnowstormClient ? (SnowstormClient) SnowstormMorph.CLIENT : null;
    }
}
