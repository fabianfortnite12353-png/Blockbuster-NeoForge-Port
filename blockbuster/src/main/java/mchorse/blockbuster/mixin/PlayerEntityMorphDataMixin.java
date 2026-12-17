package mchorse.blockbuster.mixin;

import mchorse.metamorph.capabilities.morphing.IMorphing;
import mchorse.metamorph.capabilities.morphing.MorphingHolder;
import mchorse.metamorph.capabilities.morphing.MorphingStorage;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public abstract class PlayerEntityMorphDataMixin
{
    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void metamorph$writeMorphing(CompoundTag nbt, CallbackInfo info)
    {
        IMorphing morphing = ((MorphingHolder) (Object) this).metamorph$getMorphing();

        CompoundTag tag = new CompoundTag();

        MorphingStorage.writeNBT(morphing, tag);

        nbt.put(MorphingStorage.MORPHING_KEY, tag);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void metamorph$readMorphing(CompoundTag nbt, CallbackInfo info)
    {
        IMorphing morphing = ((MorphingHolder) (Object) this).metamorph$getMorphing();

        CompoundTag tag = null;

        if (nbt.contains(MorphingStorage.MORPHING_KEY, Tag.TAG_COMPOUND))
        {
            tag = nbt.getCompound(MorphingStorage.MORPHING_KEY);
        }
        else if (nbt.contains("ForgeCaps", Tag.TAG_COMPOUND))
        {
            CompoundTag caps = nbt.getCompound("ForgeCaps");

            if (caps.contains(MorphingStorage.MORPHING_KEY, Tag.TAG_COMPOUND))
            {
                tag = caps.getCompound(MorphingStorage.MORPHING_KEY);
            }
        }

        MorphingStorage.readNBT(morphing, tag);
    }
}
