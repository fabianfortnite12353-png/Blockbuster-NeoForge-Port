package mchorse.vanilla_pack.morphs;

import mchorse.metamorph.api.morphs.AbstractMorph;
import mchorse.metamorph.api.morphs.EntityMorph;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;

public class ShulkerMorph extends EntityMorph
{
    public BlockPos blockPos;

    @Override
    public void morph(LivingEntity target)
    {
        super.morph(target);

        this.blockPos = target.blockPosition();
    }

    @Override
    public void demorph(LivingEntity target)
    {
        super.demorph(target);

        this.blockPos = null;
    }

    /**
     * Holds the player at the morphed block position and aligns the body north.
     */
    @Override
    public void update(LivingEntity target)
    {
        if (this.blockPos != null)
        {
            target.setDeltaMovement(0, 0, 0);
            target.setPos(this.blockPos.getX() + 0.5, this.blockPos.getY(), this.blockPos.getZ() + 0.5);
        }

        super.update(target);

        if (this.entity != null)
        {
            this.entity.setYBodyRot(0);
            this.entity.yBodyRotO = 0;
        }
    }

    @Override
    public AbstractMorph create()
    {
        return new ShulkerMorph();
    }

    @Override
    public void fromNBT(CompoundTag tag)
    {
        super.fromNBT(tag);

        if (tag.contains("Pos"))
        {
            int[] pos = tag.getIntArray("Pos");

            if (pos.length == 3)
            {
                this.blockPos = new BlockPos(pos[0], pos[1], pos[2]);
            }
        }
    }

    @Override
    public void toNBT(CompoundTag tag)
    {
        super.toNBT(tag);

        if (this.blockPos != null)
        {
            tag.putIntArray("Pos", new int[] {this.blockPos.getX(), this.blockPos.getY(), this.blockPos.getZ()});
        }
    }
}
