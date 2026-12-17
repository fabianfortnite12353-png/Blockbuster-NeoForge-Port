package mchorse.blockbuster.mixin;

import mchorse.blockbuster.recording.capturing.WorldEventListener;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerLevel.class)
public abstract class ServerWorldMixin
{
    @Inject(method = "destroyBlockProgress(ILnet/minecraft/core/BlockPos;I)V", at = @At("HEAD"))
    private void blockbuster$onSetBlockBreakingInfo(int entityId, BlockPos pos, int progress, CallbackInfo info)
    {
        WorldEventListener.sendBlockBreakProgress((Level) (Object) this, entityId, pos, progress);
    }

    @Inject(method = "onBlockStateChange(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/state/BlockState;)V", at = @At("HEAD"))
    private void blockbuster$onBlockChanged(BlockPos pos, BlockState oldBlock, BlockState newBlock, CallbackInfo info)
    {
        WorldEventListener.notifyBlockUpdate((Level) (Object) this, pos, oldBlock, newBlock, 0);
    }
}
