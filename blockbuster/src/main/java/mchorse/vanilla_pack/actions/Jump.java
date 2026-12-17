package mchorse.vanilla_pack.actions;

import org.jetbrains.annotations.Nullable;

import mchorse.metamorph.api.abilities.IAction;
import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public class Jump implements IAction
{
    @Override
    public void execute(LivingEntity target, @Nullable AbstractMorph morph)
    {
        if (target.onGround() && !target.isInWaterRainOrBubble())
        {
            Vec3 motion = target.getDeltaMovement();

            target.setDeltaMovement(motion.x * 4.0, 0.75, motion.z * 4.0);
            target.hurtMarked = true;
        }
    }
}
