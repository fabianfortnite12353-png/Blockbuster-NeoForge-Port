package mchorse.blockbuster.mixin;

import mchorse.aperture.capabilities.CameraAccessor;
import mchorse.aperture.capabilities.camera.Camera;
import mchorse.aperture.capabilities.camera.ICamera;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerEntityCameraMixin implements CameraAccessor
{
    @Unique
    private final Camera aperture$camera = new Camera();

    @Override
    public ICamera aperture$getCamera()
    {
        return this.aperture$camera;
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void aperture$writeCamera(CompoundTag nbt, CallbackInfo info)
    {
        nbt.put("aperture:camera", this.aperture$camera.serializeNBT());
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void aperture$readCamera(CompoundTag nbt, CallbackInfo info)
    {
        if (nbt.contains("aperture:camera", Tag.TAG_COMPOUND))
        {
            this.aperture$camera.deserializeNBT(nbt.getCompound("aperture:camera"));
        }
    }
}
