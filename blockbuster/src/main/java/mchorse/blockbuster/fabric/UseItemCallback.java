package mchorse.blockbuster.fabric;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

@FunctionalInterface
public interface UseItemCallback
{
    Event<UseItemCallback> EVENT = EventFactory.resultEvent(UseItemCallback.class,
        r -> ((InteractionResultHolder<?>) r).getResult() != InteractionResult.PASS, InteractionResultHolder.pass(ItemStack.EMPTY));

    InteractionResultHolder<ItemStack> interact(Player player, Level world, InteractionHand hand);
}
