package mchorse.blockbuster.mixin;

import mchorse.blockbuster.recording.capturing.ActionHandler;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public abstract class PlayerEntityPlaybackTickMixin
{
    @Inject(method = "tick", at = @At("TAIL"))
    private void blockbuster$onClientPlayerTick(CallbackInfo info)
    {
        ActionHandler.onClientPlayerTick((Player) (Object) this);
    }
}
