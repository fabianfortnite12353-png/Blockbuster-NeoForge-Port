package mchorse.metamorph.mixin.client;

import mchorse.metamorph.client.render.MorphRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererFadeMixin
{
    @ModifyArg(
        method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/entity/LivingEntityRenderer;getRenderType(Lnet/minecraft/world/entity/LivingEntity;ZZZ)Lnet/minecraft/client/renderer/RenderType;"
        ),
        index = 2
    )
    private boolean metamorph$fadeNeedsBlending(boolean translucent)
    {
        return translucent || MorphRenderer.isVanillaFading();
    }

    @ModifyArg(
        method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/model/EntityModel;renderToBuffer(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;III)V"
        ),
        index = 4
    )
    private int metamorph$fadeAlpha(int color)
    {
        float alpha = (color >>> 24) / 255.0F;
        float faded = MorphRenderer.fadeAlphaOver(alpha);

        if (faded == alpha)
        {
            return color;
        }

        int a = Math.round(Math.max(0.0F, Math.min(1.0F, faded)) * 255.0F);

        return (a << 24) | (color & 0x00FFFFFF);
    }
}
