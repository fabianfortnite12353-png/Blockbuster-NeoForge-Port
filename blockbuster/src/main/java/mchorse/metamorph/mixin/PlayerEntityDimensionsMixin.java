package mchorse.metamorph.mixin;

import mchorse.metamorph.capabilities.render.IMorphDimensionProvider;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class PlayerEntityDimensionsMixin implements IMorphDimensionProvider
{
    @Unique
    private boolean metamorph$active;

    @Unique
    private float metamorph$width;

    @Unique
    private float metamorph$height;

    @Unique
    private float metamorph$eye;

    @Unique
    private boolean metamorph$applyEye;

    @Override
    public void metamorph$applyMorphSize(float width, float height, float eyeHeight, boolean applyEye)
    {
        this.metamorph$active = true;
        this.metamorph$width = width;
        this.metamorph$height = height;
        this.metamorph$eye = eyeHeight;
        this.metamorph$applyEye = applyEye;
    }

    @Override
    public void metamorph$clearMorphSize()
    {
        this.metamorph$active = false;
    }

    @Override
    public boolean metamorph$hasMorphSize()
    {
        return this.metamorph$active;
    }

    @Override
    public float metamorph$morphWidth()
    {
        return this.metamorph$width;
    }

    @Override
    public float metamorph$morphHeight()
    {
        return this.metamorph$height;
    }

    @Override
    public float metamorph$morphEyeHeight()
    {
        return this.metamorph$eye;
    }

    @Override
    public boolean metamorph$applyMorphEye()
    {
        return this.metamorph$applyEye;
    }

    @Inject(method = "getDefaultDimensions", at = @At("RETURN"), cancellable = true)
    private void metamorph$onGetDimensions(Pose pose, CallbackInfoReturnable<EntityDimensions> cir)
    {
        if (this.metamorph$active)
        {
            float eye = this.metamorph$applyEye ? this.metamorph$eye : cir.getReturnValue().eyeHeight();

            cir.setReturnValue(EntityDimensions.scalable(this.metamorph$width, this.metamorph$height).withEyeHeight(eye));
        }
    }
}
