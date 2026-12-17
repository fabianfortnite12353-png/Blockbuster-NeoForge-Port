package mchorse.blockbuster.mixin;

import mchorse.blockbuster.recording.capturing.ActionHandler;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BowItem.class)
public abstract class BowItemMixin
{
    @Inject(method = "releaseUsing", at = @At("HEAD"))
    private void blockbuster$onArrowLoose(ItemStack stack, Level world, LivingEntity user, int remainingUseTicks, CallbackInfo info)
    {
        if (!world.isClientSide() && user instanceof Player player)
        {
            int charge = ((BowItem) (Object) this).getUseDuration(stack, user) - remainingUseTicks;

            ActionHandler.onArrowLoose(player, charge);
        }
    }
}
