package mchorse.blockbuster.mixin;

import mchorse.metamorph.api.MorphHandler;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Mob.class)
public abstract class MobEntityMorphTargetMixin
{
    @ModifyVariable(method = "setTarget", at = @At("HEAD"), argsOnly = true)
    private LivingEntity metamorph$filterMorphTarget(LivingEntity target)
    {
        return MorphHandler.filterAttackTarget((Mob) (Object) this, target);
    }
}
