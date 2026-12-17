package mchorse.blockbuster.mixin;

import mchorse.blockbuster.events.PlayerHandler;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Inventory.class)
public abstract class PlayerInventoryPickupMixin
{
    @Inject(method = "add(Lnet/minecraft/world/item/ItemStack;)Z", at = @At("HEAD"))
    private void blockbuster$beforeItemStackAdd(ItemStack stack, CallbackInfoReturnable<Boolean> info)
    {
        PlayerHandler.beforeItemStackAdd((Inventory) (Object) this);
    }

    @Inject(method = "add(Lnet/minecraft/world/item/ItemStack;)Z", at = @At("RETURN"))
    private void blockbuster$afterItemStackAdd(ItemStack stack, CallbackInfoReturnable<Boolean> info)
    {
        PlayerHandler.afterItemStackAdd((Inventory) (Object) this);
    }
}
