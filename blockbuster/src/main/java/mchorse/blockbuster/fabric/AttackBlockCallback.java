package mchorse.blockbuster.fabric;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

@FunctionalInterface
public interface AttackBlockCallback
{
    Event<AttackBlockCallback> EVENT = EventFactory.resultEvent(AttackBlockCallback.class, r -> r != InteractionResult.PASS, InteractionResult.PASS);

    InteractionResult interact(Player player, Level world, InteractionHand hand, BlockPos pos, Direction direction);
}
