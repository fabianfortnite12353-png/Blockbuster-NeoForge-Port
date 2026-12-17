package mchorse.blockbuster.mixin.client;

import mchorse.aperture.camera.CameraOutside;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(FogRenderer.class)
public class BackgroundRendererOutsideSkyMixin
{
    @ModifyArg(
        method = "setupColor",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;getSkyColor(Lnet/minecraft/world/phys/Vec3;F)Lnet/minecraft/world/phys/Vec3;"),
        index = 0)
    private static Vec3 blockbuster$outsideSkyPosition(Vec3 cameraPos)
    {
        return CameraOutside.skyColorPosition(cameraPos);
    }
}
