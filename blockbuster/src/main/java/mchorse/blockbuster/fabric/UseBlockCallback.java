package mchorse.blockbuster.fabric;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;

@FunctionalInterface
public interface UseBlockCallback
{
    Event<UseBlockCallback> EVENT = EventFactory.resultEvent(UseBlockCallback.class, r -> r != InteractionResult.PASS, InteractionResult.PASS);

    InteractionResult interact(Player player, Level world, InteractionHand hand, BlockHitResult hitResult);
}
