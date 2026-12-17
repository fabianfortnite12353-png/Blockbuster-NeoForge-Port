package mchorse.vanilla_pack.actions;

import org.jetbrains.annotations.Nullable;

import mchorse.metamorph.api.abilities.IAction;
import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class SmallFireball implements IAction
{
    @Override
    public void execute(LivingEntity target, @Nullable AbstractMorph morph)
    {
        Level world = target.level();

        if (world.isClientSide)
        {
            return;
        }

        if (target instanceof Player && ((Player) target).getAttackStrengthScale(0.0F) < 1)
        {
            return;
        }

        Vec3 vec3d = target.getViewVector(1.0F);

        double d1 = 4.0D;
        double d2 = vec3d.x * d1;
        double d3 = vec3d.y * d1;
        double d4 = vec3d.z * d1;

        world.levelEvent((Player) null, 1016, target.blockPosition(), 0);

        net.minecraft.world.entity.projectile.SmallFireball fireball = new net.minecraft.world.entity.projectile.SmallFireball(world, target, new Vec3(d2, d3, d4));

        fireball.setPos(target.getX(), target.getY() + target.getBbHeight() * 0.9, target.getZ());

        world.addFreshEntity(fireball);

        if (target instanceof Player)
        {
            ((Player) target).resetAttackStrengthTicker();
        }
    }
}
