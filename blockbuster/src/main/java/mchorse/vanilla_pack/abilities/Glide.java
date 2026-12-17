package mchorse.vanilla_pack.abilities;

import mchorse.metamorph.api.abilities.Ability;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class Glide extends Ability
{
    @Override
    public void update(LivingEntity target)
    {
        boolean isFlying = target instanceof Player && ((Player) target).getAbilities().flying;
        Vec3 motion = target.getDeltaMovement();

        if (!target.onGround() && motion.y < 0.0D && !isFlying && !target.isFallFlying() && !target.isShiftKeyDown())
        {
            target.setDeltaMovement(motion.x, motion.y * 0.6D, motion.z);
            target.hurtMarked = true;
            target.fallDistance = 0.0F;
        }
    }
}
