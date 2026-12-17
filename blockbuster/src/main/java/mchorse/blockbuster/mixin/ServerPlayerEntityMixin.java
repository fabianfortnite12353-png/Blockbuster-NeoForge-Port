package mchorse.blockbuster.mixin;

import mchorse.blockbuster.recording.capturing.ActionHandler;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerEntityMixin
{
    @Inject(method = "doTick", at = @At("TAIL"))
    private void blockbuster$onPlayerTick(CallbackInfo info)
    {
        ActionHandler.onPlayerTick((ServerPlayer) (Object) this);
    }

    @Inject(method = "drop(Lnet/minecraft/world/item/ItemStack;ZZ)Lnet/minecraft/world/entity/item/ItemEntity;", at = @At("RETURN"))
    private void blockbuster$onItemToss(ItemStack stack, boolean throwRandomly, boolean retainOwnership, CallbackInfoReturnable<ItemEntity> cir)
    {
        ItemEntity item = cir.getReturnValue();

        if (item != null && retainOwnership)
        {
            ActionHandler.onItemToss((ServerPlayer) (Object) this, item.getItem());
        }
    }
}
