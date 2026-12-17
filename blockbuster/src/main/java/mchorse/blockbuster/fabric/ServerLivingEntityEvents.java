package mchorse.blockbuster.fabric;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

public final class ServerLivingEntityEvents
{
    public static final Event<AfterDeath> AFTER_DEATH = EventFactory.voidEvent(AfterDeath.class);

    @FunctionalInterface
    public interface AfterDeath
    {
        void afterDeath(LivingEntity entity, DamageSource damageSource);
    }
}
