package mchorse.blockbuster.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import mchorse.blockbuster.api.ModelTransform;
import mchorse.blockbuster.common.GunProps;
import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;

public final class GunPropsRenderer
{
    private GunPropsRenderer()
    {}

    public static void createEntity(GunProps props)
    {
        if (props.target == null)
        {
            props.createEntity(Minecraft.getInstance().level);
        }
    }

    public static void render(GunProps props, LivingEntity holder, PoseStack matrices, MultiBufferSource vertexConsumers, int light, float partialTicks, boolean firstPerson)
    {
        renderMorph(props, props.getCurrent().get(), holder, matrices, vertexConsumers, light, partialTicks, firstPerson ? props.gunTransformFirstPerson : props.gunTransform, false);
    }

    public static void renderHands(GunProps props, LivingEntity holder, PoseStack matrices, MultiBufferSource vertexConsumers, int light, float partialTicks, boolean firstPerson)
    {
        renderMorph(props, props.getCurrentHands().get(), holder, matrices, vertexConsumers, light, partialTicks, firstPerson ? props.gunTransformFirstPerson : props.gunTransform, false);
    }

    public static void renderZoomOverlay(GunProps props, LivingEntity holder, PoseStack matrices, MultiBufferSource vertexConsumers, int light, float partialTicks)
    {
        renderMorph(props, props.getCurrentZoomOverlay().get(), holder, matrices, vertexConsumers, light, partialTicks, null, false);
    }

    public static void renderInventoryMorph(GunProps props, LivingEntity holder, PoseStack matrices, MultiBufferSource vertexConsumers, int light, float partialTicks)
    {
        renderMorph(props, props.getCurrentInventory().get(), holder, matrices, vertexConsumers, light, partialTicks, null, true);
    }

    private static void renderMorph(GunProps props, AbstractMorph morph, LivingEntity holder, PoseStack matrices, MultiBufferSource vertexConsumers, int light, float partialTicks, CompoundTag transform, boolean inventory)
    {
        if (props.renderLock)
        {
            return;
        }

        props.renderLock = true;

        try
        {
            createEntity(props);

            LivingEntity entity = props.useTarget ? holder : props.target;

            if (morph != null && entity != null)
            {
                float bodyYaw = entity.yBodyRot;
                float prevBodyYaw = entity.yBodyRotO;
                float headYaw = entity.yHeadRot;
                float prevHeadYaw = entity.yHeadRotO;

                if (!inventory)
                {
                    entity.yHeadRot -= entity.yBodyRot;
                    entity.yHeadRotO -= entity.yBodyRotO;
                    entity.yBodyRot = entity.yBodyRotO = 0.0F;
                }

                matrices.pushPose();
                matrices.translate(0.5F, 0, 0.5F);

                applyTransform(matrices, transform);

                props.setupEntity();
                GunMorphRenderer.draw(morph, entity, matrices, vertexConsumers, light, partialTicks);

                matrices.popPose();

                if (!inventory)
                {
                    entity.yBodyRot = bodyYaw;
                    entity.yBodyRotO = prevBodyYaw;
                    entity.yHeadRot = headYaw;
                    entity.yHeadRotO = prevHeadYaw;
                }
            }
        }
        finally
        {
            props.renderLock = false;
        }
    }

    public static void applyTransform(PoseStack matrices, CompoundTag transformNbt)
    {
        if (transformNbt == null || transformNbt.isEmpty())
        {
            return;
        }

        ModelTransform transform = new ModelTransform();
        transform.fromNBT(transformNbt);

        applyTransform(matrices, transform);
    }

    public static void applyTransform(PoseStack matrices, ModelTransform transform)
    {
        ModelTransforms.apply(matrices, transform);
    }
}
