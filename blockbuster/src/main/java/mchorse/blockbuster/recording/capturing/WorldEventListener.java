package mchorse.blockbuster.recording.capturing;

import java.util.List;

import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.CommonProxy;
import mchorse.blockbuster.common.block.BlockDirector;
import mchorse.blockbuster.common.entity.EntityActor;
import mchorse.blockbuster.recording.actions.Action;
import mchorse.blockbuster.recording.actions.BreakBlockAnimation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class WorldEventListener
{
    public static void setBlockState(Level world, BlockPos pos, BlockState newState, int flags)
    {
        if (world.isClientSide())
        {
            return;
        }

        if (Blockbuster.damageControl.get())
        {
            ActionHandler.lastTE = world.getBlockEntity(pos);
        }
    }

    public static void notifyBlockUpdate(Level world, BlockPos pos, BlockState oldState, BlockState newState, int flags)
    {
        if (world != null && world.isClientSide())
        {
            return;
        }

        if (!Blockbuster.damageControl.get())
        {
            return;
        }

        BlockState resolved = resolveDamageOldState(oldState);

        if (resolved == null)
        {
            return;
        }

        CommonProxy.damage.addBlock(pos, resolved, world);
    }

    static BlockState resolveDamageOldState(BlockState oldState)
    {
        if (oldState.getBlock() instanceof BlockDirector)
        {
            return null;
        }

        if (oldState.getBlock() == Blocks.MOVING_PISTON)
        {
            return Blocks.AIR.defaultBlockState();
        }

        return oldState;
    }

    public static void sendBlockBreakProgress(Level world, int breakerId, BlockPos pos, int progress)
    {
        Entity breaker = world.getEntity(breakerId);

        if (breaker instanceof Player player)
        {
            List<Action> events = CommonProxy.manager.getActions(player);

            if (!player.level().isClientSide() && events != null)
            {
                events.add(new BreakBlockAnimation(pos, progress));
            }
        }
    }

    public static void onEntityAdded(Entity entity)
    {
        if (!shouldTrackEntity(entity))
        {
            return;
        }

        CommonProxy.damage.addEntity(entity);
    }

    static boolean shouldTrackEntity(Entity entity)
    {
        return !(entity instanceof EntityActor || entity instanceof Player);
    }
}
