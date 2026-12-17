package mchorse.blockbuster.mixin.client;

import mchorse.aperture.client.AsmRenderingHandler;
import mchorse.aperture.client.AsmRenderingHandler.Curve;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientLevel.class)
public class ClientWorldCurveMixin
{
    @Inject(method = "getSkyColor", at = @At("RETURN"), cancellable = true)
    private void blockbuster$onGetSkyColor(CallbackInfoReturnable<Vec3> info)
    {
        if (AsmRenderingHandler.values.isEmpty())
        {
            return;
        }

        Vec3 sky = info.getReturnValue();

        info.setReturnValue(new Vec3(
            AsmRenderingHandler.getOption(Curve.SkyR, sky.x),
            AsmRenderingHandler.getOption(Curve.SkyG, sky.y),
            AsmRenderingHandler.getOption(Curve.SkyB, sky.z)));
    }

    @Inject(method = "getCloudColor", at = @At("RETURN"), cancellable = true)
    private void blockbuster$onGetCloudsColor(CallbackInfoReturnable<Vec3> info)
    {
        if (AsmRenderingHandler.values.isEmpty())
        {
            return;
        }

        Vec3 cloud = info.getReturnValue();

        info.setReturnValue(new Vec3(
            AsmRenderingHandler.getOption(Curve.CloudR, cloud.x),
            AsmRenderingHandler.getOption(Curve.CloudG, cloud.y),
            AsmRenderingHandler.getOption(Curve.CloudB, cloud.z)));
    }
}
