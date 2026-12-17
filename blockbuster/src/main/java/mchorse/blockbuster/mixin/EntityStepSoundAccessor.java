package mchorse.blockbuster.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Entity.class)
public interface EntityStepSoundAccessor
{
    @Invoker("playStepSound")
    void metamorph$invokePlayStepSound(BlockPos pos, BlockState state);
}
