package mchorse.vanilla_pack.actions;

import org.jetbrains.annotations.Nullable;

import mchorse.metamorph.api.abilities.IAction;
import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public class Snowball implements IAction
{
    @Override
    public void execute(LivingEntity target, @Nullable AbstractMorph morph)
    {
        if (!target.level().isClientSide)
        {
            net.minecraft.world.entity.projectile.Snowball snowball = new net.minecraft.world.entity.projectile.Snowball(target.level(), target);
            Vec3 vec3d = target.getViewVector(1.0F);

            double d1 = 4.0D;
            double d2 = vec3d.x * d1;
            double d3 = vec3d.y * d1;
            double d4 = vec3d.z * d1;

            snowball.setPos(target.getX(), target.getY() + target.getBbHeight() * 0.9F, target.getZ());
            snowball.setDeltaMovement(d2, d3, d4);

            target.playSound(SoundEvents.SNOW_GOLEM_SHOOT, 1.0F, 1.0F / (target.getRandom().nextFloat() * 0.4F + 0.8F));
            target.level().addFreshEntity(snowball);
        }
    }
}
