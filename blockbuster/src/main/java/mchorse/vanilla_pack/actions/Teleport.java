package mchorse.vanilla_pack.actions;

import org.jetbrains.annotations.Nullable;

import mchorse.metamorph.api.EntityUtils;
import mchorse.metamorph.api.abilities.IAction;
import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class Teleport implements IAction
{
    public static Vec3 teleportTarget(BlockPos hit, Direction side, boolean offset)
    {
        BlockPos block = offset ? hit.relative(side) : hit;

        return new Vec3(block.getX() + 0.5F, block.getY() + 1.0F, block.getZ() + 0.5F);
    }

    @Override
    public void execute(LivingEntity target, @Nullable AbstractMorph morph)
    {
        float reachDistance = 32;

        BlockHitResult result = EntityUtils.rayTrace(target, reachDistance, 1.0F);

        if (result != null && result.getType() == HitResult.Type.BLOCK)
        {
            BlockPos block = result.getBlockPos();

            if (target instanceof Player && ((Player) target).getAttackStrengthScale(0.0F) < 1)
            {
                return;
            }

            boolean offset = target.isShiftKeyDown() || !target.level().getBlockState(block.above()).isAir();
            Vec3 destination = teleportTarget(block, result.getDirection(), offset);

            target.level().playSound(null, target.xo, target.yo, target.zo, SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 1.0F, 1.0F);
            target.teleportTo(destination.x, destination.y, destination.z);

            if (target instanceof Player)
            {
                ((Player) target).resetAttackStrengthTicker();
            }

            target.level().playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 1.0F, 1.0F);
        }
    }
}
