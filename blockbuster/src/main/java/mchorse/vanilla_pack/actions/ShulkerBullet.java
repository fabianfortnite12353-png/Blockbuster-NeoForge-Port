package mchorse.vanilla_pack.actions;

import org.jetbrains.annotations.Nullable;

import mchorse.metamorph.api.EntityUtils;
import mchorse.metamorph.api.abilities.IAction;
import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class ShulkerBullet implements IAction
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

        Entity toShoot = EntityUtils.getTargetEntity(target, 32);

        if (toShoot != null)
        {
            target.playSound(SoundEvents.SHULKER_SHOOT, 2.0F, (target.getRandom().nextFloat() - target.getRandom().nextFloat()) * 0.2F + 1.0F);

            net.minecraft.world.entity.projectile.ShulkerBullet fireball = new net.minecraft.world.entity.projectile.ShulkerBullet(world, target, toShoot, Direction.Axis.Z);

            fireball.setPos(target.getX(), fireball.getY(), target.getZ());

            world.addFreshEntity(fireball);
        }

        if (target instanceof Player)
        {
            ((Player) target).resetAttackStrengthTicker();
        }
    }
}
