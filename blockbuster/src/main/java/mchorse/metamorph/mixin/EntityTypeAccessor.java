package mchorse.metamorph.mixin;

import net.minecraft.world.entity.EntityType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(EntityType.class)
public interface EntityTypeAccessor
{
    @SuppressWarnings("rawtypes")
    @Accessor("factory")
    EntityType.EntityFactory metamorph$getFactory();
}
