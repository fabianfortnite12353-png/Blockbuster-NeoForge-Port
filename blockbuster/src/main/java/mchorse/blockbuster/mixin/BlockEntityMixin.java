package mchorse.blockbuster.mixin;

import mchorse.blockbuster.legacy.LegacyBlockEntityIds;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(BlockEntity.class)
public abstract class BlockEntityMixin
{
    @Redirect(
        method = "loadStatic",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/resources/ResourceLocation;tryParse(Ljava/lang/String;)Lnet/minecraft/resources/ResourceLocation;"))
    private static ResourceLocation blockbuster$aliasLegacyBlockEntityId(String raw)
    {
        return LegacyBlockEntityIds.resolve(raw);
    }
}
