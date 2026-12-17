package mchorse.vanilla_pack.actions;

import org.jetbrains.annotations.Nullable;

import mchorse.metamorph.api.abilities.IAction;
import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public class Endermite implements IAction
{
    @Override
    public void execute(LivingEntity target, @Nullable AbstractMorph morph)
    {
        RandomSource rand = target.getRandom();

        /* Teleports within 32 block radius */
        double x = target.getX() + (rand.nextDouble() - 0.5D) * 64.0D;
        double y = target.getY() + (double) (rand.nextInt(64) - 32);
        double z = target.getZ() + (rand.nextDouble() - 0.5D) * 64.0D;

        if (target.randomTeleport(x, y, z, true))
        {
            target.playSound(SoundEvents.ENDERMAN_TELEPORT, 1.0F, 1.0F);
            target.level().playSound((Player) null, target.xo, target.yo, target.zo, SoundEvents.ENDERMAN_TELEPORT, target.getSoundSource(), 1.0F, 1.0F);
        }
    }
}
