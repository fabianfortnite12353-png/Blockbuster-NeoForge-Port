package mchorse.blockbuster.mixin.client;

import mchorse.aperture.client.AsmRenderingHandler;
import mchorse.aperture.client.AsmRenderingHandler.Curve;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Level.class)
public class WorldCelestialCurveMixin
{
    @Inject(method = "getSunAngle", at = @At("RETURN"), cancellable = true)
    private void blockbuster$onGetSkyAngleRadians(float tickDelta, CallbackInfoReturnable<Float> info)
    {
        Double value = AsmRenderingHandler.values.get(Curve.CelestialAngle);

        if (value != null)
        {
            float fraction = AsmRenderingHandler.celestialFraction(value);

            info.setReturnValue((float) (fraction * Math.PI * 2.0));
        }
    }
}
