package mchorse.blockbuster.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import mchorse.blockbuster.client.RenderingHandler;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.LevelRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public class WorldRendererMixin
{
    @Inject(
        method = "renderSky(Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;FLnet/minecraft/client/Camera;ZLjava/lang/Runnable;)V",
        at = @At("HEAD"),
        cancellable = true
    )
    private void blockbuster$onRenderSky(Matrix4f frustumMatrix, Matrix4f projectionMatrix, float tickDelta, Camera camera, boolean thickFog, Runnable fogCallback, CallbackInfo ci)
    {
        if (RenderingHandler.isGreenSky())
        {
            RenderingHandler.renderGreenSky();

            ci.cancel();
        }
    }

    @Inject(
        method = "renderClouds(Lcom/mojang/blaze3d/vertex/PoseStack;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;FDDD)V",
        at = @At("HEAD"),
        cancellable = true
    )
    private void blockbuster$onRenderClouds(PoseStack matrices, Matrix4f frustumMatrix, Matrix4f projectionMatrix, float tickDelta, double cameraX, double cameraY, double cameraZ, CallbackInfo ci)
    {
        if (RenderingHandler.isGreenSky())
        {
            ci.cancel();
        }
    }
}
