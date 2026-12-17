package mchorse.blockbuster.mixin.client;

import mchorse.blockbuster.utils.IEntityPrevPrevPos;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class EntityPrevPrevPosMixin implements IEntityPrevPrevPos
{
    @Unique
    private double blockbuster$prevPrevPosX;

    @Unique
    private double blockbuster$prevPrevPosY;

    @Unique
    private double blockbuster$prevPrevPosZ;

    @Inject(method = "baseTick", at = @At("HEAD"))
    private void blockbuster$capturePrevPrevPos(CallbackInfo info)
    {
        Entity self = (Entity) (Object) this;

        this.blockbuster$prevPrevPosX = self.xo;
        this.blockbuster$prevPrevPosY = self.yo;
        this.blockbuster$prevPrevPosZ = self.zo;
    }

    @Override
    public double blockbuster$getPrevPrevPosX()
    {
        return this.blockbuster$prevPrevPosX;
    }

    @Override
    public double blockbuster$getPrevPrevPosY()
    {
        return this.blockbuster$prevPrevPosY;
    }

    @Override
    public double blockbuster$getPrevPrevPosZ()
    {
        return this.blockbuster$prevPrevPosZ;
    }
}
