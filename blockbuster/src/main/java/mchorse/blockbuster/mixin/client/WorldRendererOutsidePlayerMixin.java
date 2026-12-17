package mchorse.blockbuster.mixin.client;

import mchorse.aperture.camera.CameraOutside;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.Slice;

@Mixin(LevelRenderer.class)
public class WorldRendererOutsidePlayerMixin
{
    @Redirect(
        method = "renderLevel(Lnet/minecraft/client/DeltaTracker;ZLnet/minecraft/client/Camera;Lnet/minecraft/client/renderer/GameRenderer;Lnet/minecraft/client/renderer/LightTexture;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;)V",
        slice = @Slice(from = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;isSleeping()Z")),
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;getEntity()Lnet/minecraft/world/entity/Entity;", ordinal = 0)
    )
    private Entity blockbuster$focusedEntityForLocalPlayer(Camera camera)
    {
        /* Ordered so the off path never touches the config Value or the client. */
        if (CameraOutside.showsLocalPlayer())
        {
            return Minecraft.getInstance().player;
        }

        return camera.getEntity();
    }
}
