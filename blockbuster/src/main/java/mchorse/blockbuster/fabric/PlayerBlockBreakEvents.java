package mchorse.blockbuster.fabric;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class PlayerBlockBreakEvents
{
    public static final Event<After> AFTER = EventFactory.voidEvent(After.class);

    @FunctionalInterface
    public interface After
    {
        void afterBlockBreak(Level world, Player player, BlockPos pos, BlockState state, BlockEntity blockEntity);
    }
}
