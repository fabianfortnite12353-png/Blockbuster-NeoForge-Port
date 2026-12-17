package mchorse.blockbuster.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import mchorse.blockbuster.api.ModelPose;
import mchorse.blockbuster.client.model.ModelCustom;
import mchorse.blockbuster.client.model.ModelCustomRenderer;
import mchorse.blockbuster.client.model.PoseContext;
import mchorse.metamorph.api.morphs.AbstractMorph;
import mchorse.metamorph.bodypart.BodyPart;
import mchorse.metamorph.bodypart.BodyPartManager;
import mchorse.metamorph.bodypart.BodyPartRenderer;
import mchorse.metamorph.client.render.MorphRenderContext;
import net.minecraft.world.entity.LivingEntity;

public final class LayerBodyPart
{
    public static final String LAYER_STATE_RESTORE_NOTE =
        "restore swingProgress+pose+setRotationAngles per part; restore renderer.current+setupModel after all parts";

    private LayerBodyPart()
    {
    }

    public static void renderBodyParts(LivingEntity target, AbstractMorph parent, BodyPartManager parts, ModelCustom model, PoseContext context, float partialTicks, float scale)
    {
        if (parent == null || parts == null || model == null || model.limbs == null)
        {
            return;
        }

        MorphRenderContext frame = MorphRenderContext.current();

        if (frame == null || frame.matrices == null)
        {
            return;
        }

        PoseStack matrices = frame.matrices;
        ModelPose pose = model.pose;

        for (BodyPart part : parts.parts)
        {
            for (ModelCustomRenderer limb : model.limbs)
            {
                if (limb.limb != null && limb.limb.name.equals(part.limb))
                {
                    matrices.pushPose();

                    try
                    {
                        limb.postRender(matrices, scale);
                        BodyPartRenderer.render(part, parent, target, partialTicks);
                    }
                    finally
                    {
                        matrices.popPose();
                    }

                    break;
                }
            }

            model.pose = pose;

            if (context != null)
            {
                model.setRotationAngles(context);
            }
        }
    }

    public static final class YawState
    {
        public float yaw;
        public float prevYaw;
        public float bodyYaw;
        public float prevBodyYaw;
        public float headYaw;
        public float prevHeadYaw;

        public YawState(float yaw, float prevYaw, float bodyYaw, float prevBodyYaw, float headYaw, float prevHeadYaw)
        {
            this.yaw = yaw;
            this.prevYaw = prevYaw;
            this.bodyYaw = bodyYaw;
            this.prevBodyYaw = prevBodyYaw;
            this.headYaw = headYaw;
            this.prevHeadYaw = prevHeadYaw;
        }
    }

    public static void renderWithYawRebase(YawState state, Runnable nestedRender)
    {
        float yaw = state.yaw;
        float prevYaw = state.prevYaw;
        float bodyYaw = state.bodyYaw;
        float prevBodyYaw = state.prevBodyYaw;
        float headYaw = state.headYaw;
        float prevHeadYaw = state.prevHeadYaw;

        state.yaw = state.yaw - state.bodyYaw;
        state.prevYaw = state.prevYaw - state.prevBodyYaw;
        state.headYaw = state.headYaw - state.bodyYaw;
        state.prevHeadYaw = state.prevHeadYaw - state.prevBodyYaw;
        state.bodyYaw = state.prevBodyYaw = 0;

        nestedRender.run();

        state.yaw = yaw;
        state.prevYaw = prevYaw;
        state.bodyYaw = bodyYaw;
        state.prevBodyYaw = prevBodyYaw;
        state.headYaw = headYaw;
        state.prevHeadYaw = prevHeadYaw;
    }
}
