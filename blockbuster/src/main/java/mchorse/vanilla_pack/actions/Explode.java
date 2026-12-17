package mchorse.vanilla_pack.actions;

import org.jetbrains.annotations.Nullable;

import mchorse.metamorph.api.abilities.IAction;
import mchorse.metamorph.api.morphs.AbstractMorph;
import mchorse.metamorph.api.morphs.EntityMorph;
import mchorse.metamorph.mixin.CreeperEntityAccessor;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class Explode implements IAction
{
    @Override
    public void execute(LivingEntity target, @Nullable AbstractMorph morph)
    {
        if (target.level().isClientSide)
        {
            return;
        }

        int explosionPower = 3;
        boolean isPowered = false;

        if (morph instanceof EntityMorph)
        {
            LivingEntity entity = ((EntityMorph) morph).getEntity();

            if (entity instanceof Creeper)
            {
                explosionPower = ((CreeperEntityAccessor) entity).metamorph$getExplosionRadius();
                isPowered = ((Creeper) entity).isPowered();
            }
        }

        float f = isPowered ? 2.0F : 1.0F;

        target.level().explode(target, target.getX(), target.getY(), target.getZ(), explosionPower * f, Level.ExplosionInteraction.TNT);

        if (!(target instanceof Player) || (target instanceof Player && !((Player) target).isCreative()))
        {
            target.hurt(target.damageSources().fellOutOfWorld(), target.getMaxHealth());
        }
    }
}
