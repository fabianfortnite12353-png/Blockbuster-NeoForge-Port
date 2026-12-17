package mchorse.blockbuster.mixin;

import mchorse.blockbuster.recording.capturing.ActionHandler;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityMixin
{
    @Inject(method = "startRiding(Lnet/minecraft/world/entity/Entity;Z)Z", at = @At("RETURN"))
    private void blockbuster$onStartRiding(Entity entity, boolean force, CallbackInfoReturnable<Boolean> cir)
    {
        if (cir.getReturnValue() && (Object) this instanceof Player player && !player.level().isClientSide())
        {
            ActionHandler.onPlayerMountsSomething(player, entity, true);
        }
    }

    @Inject(method = "stopRiding()V", at = @At("HEAD"))
    private void blockbuster$onStopRiding(CallbackInfo info)
    {
        if ((Object) this instanceof Player player && !player.level().isClientSide())
        {
            Entity vehicle = player.getVehicle();

            if (vehicle != null)
            {
                ActionHandler.onPlayerMountsSomething(player, vehicle, false);
            }
        }
    }
}
