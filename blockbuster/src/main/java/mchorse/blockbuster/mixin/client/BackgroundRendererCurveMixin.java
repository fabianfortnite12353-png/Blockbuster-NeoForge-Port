package mchorse.blockbuster.mixin.client;

import com.mojang.blaze3d.systems.RenderSystem;
import mchorse.aperture.client.AsmRenderingHandler;
import mchorse.aperture.client.AsmRenderingHandler.Curve;
import net.minecraft.client.renderer.FogRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FogRenderer.class)
public class BackgroundRendererCurveMixin
{
    @Inject(method = "levelFogColor", at = @At("TAIL"))
    private static void blockbuster$onApplyFogColor(CallbackInfo info)
    {
        if (AsmRenderingHandler.values.isEmpty())
        {
            return;
        }

        float[] color = RenderSystem.getShaderFogColor();

        RenderSystem.setShaderFogColor(
            (float) AsmRenderingHandler.getOption(Curve.FogR, color[0]),
            (float) AsmRenderingHandler.getOption(Curve.FogG, color[1]),
            (float) AsmRenderingHandler.getOption(Curve.FogB, color[2]),
            color[3]);
    }

    @Inject(method = "setupFog", at = @At("TAIL"))
    private static void blockbuster$onApplyFog(CallbackInfo info)
    {
        if (AsmRenderingHandler.values.isEmpty())
        {
            return;
        }

        RenderSystem.setShaderFogStart((float) AsmRenderingHandler.getOption(Curve.FogStart, RenderSystem.getShaderFogStart()));
        RenderSystem.setShaderFogEnd((float) AsmRenderingHandler.getOption(Curve.FogEnd, RenderSystem.getShaderFogEnd()));
    }
}
