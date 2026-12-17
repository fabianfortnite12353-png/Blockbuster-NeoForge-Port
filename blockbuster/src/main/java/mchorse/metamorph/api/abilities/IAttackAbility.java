package mchorse.metamorph.api.abilities;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public interface IAttackAbility
{
    /**
     * Do something with attacked entity
     */
    public void attack(Entity target, LivingEntity source);
}
