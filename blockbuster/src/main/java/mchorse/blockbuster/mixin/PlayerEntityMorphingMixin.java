package mchorse.blockbuster.mixin;

import mchorse.metamorph.capabilities.morphing.IMorphing;
import mchorse.metamorph.capabilities.morphing.Morphing;
import mchorse.metamorph.capabilities.morphing.MorphingHolder;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(Player.class)
public abstract class PlayerEntityMorphingMixin implements MorphingHolder
{
    @Unique
    private IMorphing metamorph$morphing;

    @Override
    public IMorphing metamorph$getMorphing()
    {
        if (this.metamorph$morphing == null)
        {
            this.metamorph$morphing = new Morphing();
        }

        return this.metamorph$morphing;
    }
}
