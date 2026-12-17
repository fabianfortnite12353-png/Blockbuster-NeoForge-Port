package mchorse.blockbuster.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import mchorse.blockbuster.client.RenderingHandler;
import mchorse.metamorph.client.render.MorphRenderContext;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public class WorldRendererParticlesMixin
{
    @Inject(
        method = "renderLevel(Lnet/minecraft/client/DeltaTracker;ZLnet/minecraft/client/Camera;Lnet/minecraft/client/renderer/GameRenderer;Lnet/minecraft/client/renderer/LightTexture;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;)V",
        at = {
            @At(
                value = "INVOKE",
                target = "Lnet/minecraft/client/particle/ParticleEngine;render(Lnet/minecraft/client/renderer/LightTexture;Lnet/minecraft/client/Camera;FLnet/minecraft/client/renderer/culling/Frustum;Ljava/util/function/Predicate;)V",
                ordinal = 0,
                shift = At.Shift.AFTER
            ),
            @At(
                value = "INVOKE",
                target = "Lnet/minecraft/client/particle/ParticleEngine;render(Lnet/minecraft/client/renderer/LightTexture;Lnet/minecraft/client/Camera;FLnet/minecraft/client/renderer/culling/Frustum;Ljava/util/function/Predicate;)V",
                ordinal = 2,
                shift = At.Shift.AFTER
            )
        }
    )
    private void blockbuster$renderSnowstormParticles(DeltaTracker deltaTracker, boolean renderBlockOutline, Camera camera, GameRenderer gameRenderer, LightTexture lightTexture, Matrix4f frustumMatrix, Matrix4f projectionMatrix, CallbackInfo ci)
    {
        float tickDelta = deltaTracker.getGameTimeDeltaPartialTick(false);

        MultiBufferSource.BufferSource consumers = Minecraft.getInstance().renderBuffers().bufferSource();

        MorphRenderContext.push(new PoseStack(), consumers, MorphRenderContext.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, tickDelta);

        try
        {
            RenderingHandler.renderParticles(tickDelta);
            RenderingHandler.renderLitParticles(tickDelta);
        }
        finally
        {
            MorphRenderContext.pop();

            /* Still under vanilla's camera model-view (popped at the end of
             * renderLevel): the morph geometry is camera-relative world space
             * and relies on it for the camera rotation. */
            consumers.endBatch();
        }
    }
}
