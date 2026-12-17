package mchorse.blockbuster.recording.actions;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.LivingEntity;

public class BreakBlockAction extends InteractBlockAction
{
    public boolean drop = false;

    public BreakBlockAction()
    {}

    public BreakBlockAction(BlockPos pos, boolean drop)
    {
        super(pos);
        this.drop = drop;
    }

    @Override
    public void apply(LivingEntity actor)
    {
        actor.level().destroyBlock(this.pos, this.drop);
        actor.level().destroyBlockProgress(actor.getId(), this.pos, -1);
    }

    @Override
    public void fromBuf(FriendlyByteBuf buf)
    {
        super.fromBuf(buf);
        this.drop = buf.readBoolean();
    }

    @Override
    public void toBuf(FriendlyByteBuf buf)
    {
        super.toBuf(buf);
        buf.writeBoolean(this.drop);
    }

    @Override
    public void fromNBT(CompoundTag tag)
    {
        super.fromNBT(tag);

        this.drop = tag.getBoolean("Drop");
    }

    @Override
    public void toNBT(CompoundTag tag)
    {
        super.toNBT(tag);

        tag.putBoolean("Drop", this.drop);
    }
}
