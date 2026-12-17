package mchorse.metamorph.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import mchorse.metamorph.client.EntityModelHandler;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererSelectorMixin
{
    @Inject(
        method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
        at = @At("HEAD"),
        cancellable = true
    )
    private void metamorph$onRenderSelector(LivingEntity entity, float yaw, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int light, CallbackInfo ci)
    {
        EntityModelHandler handler = EntityModelHandler.INSTANCE;

        if (handler != null && handler.renderEntity(entity, 0.0D, 0.0D, 0.0D, matrices, vertexConsumers, light, tickDelta))
        {
            ci.cancel();
        }
    }
}
