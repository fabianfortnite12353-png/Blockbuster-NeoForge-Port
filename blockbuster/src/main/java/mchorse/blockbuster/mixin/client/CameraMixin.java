package mchorse.blockbuster.mixin.client;

import mchorse.aperture.camera.data.Position;
import mchorse.aperture.client.ApertureClient;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin
{
    @Shadow
    protected abstract void setRotation(float yaw, float pitch);

    @Shadow
    protected abstract void setPosition(double x, double y, double z);

    @Inject(method = "setup", at = @At("RETURN"))
    private void blockbuster$onUpdate(BlockGetter area, Entity focusedEntity, boolean thirdPerson, boolean inverseView, float tickDelta, CallbackInfo info)
    {
        Position position = ApertureClient.frame(tickDelta);

        if (position != null)
        {
            this.setPosition(position.point.x, position.point.y, position.point.z);
            this.setRotation(position.angle.yaw, position.angle.pitch);
        }
    }
}
