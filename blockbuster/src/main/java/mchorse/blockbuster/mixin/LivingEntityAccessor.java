package mchorse.blockbuster.mixin;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(LivingEntity.class)
public interface LivingEntityAccessor
{
    @Invoker("getHurtSound")
    SoundEvent metamorph$invokeGetHurtSound(DamageSource source);

    @Invoker("getDeathSound")
    SoundEvent metamorph$invokeGetDeathSound();
}
