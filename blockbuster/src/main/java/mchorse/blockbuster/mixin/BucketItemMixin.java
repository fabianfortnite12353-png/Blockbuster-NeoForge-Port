package mchorse.blockbuster.mixin;

import mchorse.blockbuster.recording.capturing.ActionHandler;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BucketItem.class)
public abstract class BucketItemMixin extends Item
{
    public BucketItemMixin(Properties settings)
    {
        super(settings);
    }

    @Inject(method = "use", at = @At("HEAD"))
    private void blockbuster$onUseBucket(Level world, Player user, InteractionHand hand, CallbackInfoReturnable<InteractionResultHolder<ItemStack>> cir)
    {
        if (world.isClientSide())
        {
            return;
        }

        ItemStack stack = user.getItemInHand(hand);

        if (stack.is(Items.WATER_BUCKET) || stack.is(Items.LAVA_BUCKET))
        {
            BlockHitResult target = getPlayerPOVHitResult(world, user, ClipContext.Fluid.NONE);

            ActionHandler.onPlayerUseBucket(user, stack, target);
        }
    }
}
