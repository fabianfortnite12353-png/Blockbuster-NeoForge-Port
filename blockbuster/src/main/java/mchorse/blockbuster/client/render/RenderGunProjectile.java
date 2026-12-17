package mchorse.blockbuster.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.common.GunProps;
import mchorse.blockbuster.common.entity.EntityGunProjectile;
import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

public class RenderGunProjectile extends EntityRenderer<EntityGunProjectile>
{
    public RenderGunProjectile(EntityRendererProvider.Context context)
    {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(EntityGunProjectile entity)
    {
        return null;
    }

    @Override
    public boolean shouldRender(EntityGunProjectile entity, Frustum frustum, double x, double y, double z)
    {
        return shouldRender(Blockbuster.actorAlwaysRender.get(), super.shouldRender(entity, frustum, x, y, z));
    }

    public static boolean shouldRender(boolean actorAlwaysRender, boolean superShouldRender)
    {
        return actorAlwaysRender || superShouldRender;
    }

    @Override
    public void render(EntityGunProjectile entity, float entityYaw, float partialTicks, PoseStack matrices, MultiBufferSource vertexConsumers, int light)
    {
        GunProps props = entity.props;
        AbstractMorph morph = entity.morph.get();

        if (props == null || morph == null)
        {
            return;
        }

        float scale = GunProjectileRenderMath.scale(entity.getId(), entity.ticksExisted, partialTicks, props.lifeSpan, props.fadeIn, props.fadeOut, entity.vanish, entity.vanishDelay);

        matrices.pushPose();

        matrices.scale(scale, scale, scale);

        if (props.yaw)
        {
            matrices.mulPose(Axis.YP.rotationDegrees(GunProjectileRenderMath.yawAngle(entity.yRotO, entity.getYRot(), partialTicks)));
        }

        if (props.pitch)
        {
            matrices.mulPose(Axis.XP.rotationDegrees(GunProjectileRenderMath.pitchAngle(entity.xRotO, entity.getXRot(), partialTicks)));
        }

        GunPropsRenderer.applyTransform(matrices, props.projectileTransform);

        props.createEntity(entity.level());
        LivingEntity dummy = props.getEntity(entity);

        GunMorphRenderer.draw(morph, dummy, matrices, vertexConsumers, light, partialTicks);

        matrices.popPose();
    }
}
