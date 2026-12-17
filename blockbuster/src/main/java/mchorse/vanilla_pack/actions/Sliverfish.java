package mchorse.vanilla_pack.actions;

import mchorse.metamorph.api.EntityUtils;
import mchorse.metamorph.api.MorphAPI;
import mchorse.metamorph.api.abilities.IAction;
import mchorse.metamorph.api.morphs.AbstractMorph;
import mchorse.vanilla_pack.morphs.BlockMorph;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public class Sliverfish implements IAction
{
    @Override
    public void execute(LivingEntity target, AbstractMorph morph)
    {
        if (target.level().isClientSide)
        {
            return;
        }

        float reachDistance = 5;

        BlockHitResult result = EntityUtils.rayTrace(target, reachDistance, 1.0F);

        if (result != null && result.getType() == HitResult.Type.BLOCK && target instanceof Player)
        {
            BlockMorph block = new BlockMorph();

            block.blockPos = result.getBlockPos();
            block.block = target.level().getBlockState(block.blockPos);
            block.name = "block";

            target.level().removeBlock(block.blockPos, false);

            MorphAPI.morph((Player) target, block, true);
        }
    }
}
