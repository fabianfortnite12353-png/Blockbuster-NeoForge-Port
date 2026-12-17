package mchorse.blockbuster.recording.actions;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.LivingEntity;

public class BreakBlockAnimation extends InteractBlockAction
{
    public int progress;

    public BreakBlockAnimation()
    {}

    public BreakBlockAnimation(BlockPos pos, int progress)
    {
        super(pos);
        this.progress = progress;
    }

    @Override
    public void apply(LivingEntity actor)
    {
        actor.level().destroyBlockProgress(-1, this.pos, this.progress);
    }

    @Override
    public void fromBuf(FriendlyByteBuf buf)
    {
        super.fromBuf(buf);
        this.progress = buf.readInt();
    }

    @Override
    public void toBuf(FriendlyByteBuf buf)
    {
        super.toBuf(buf);
        buf.writeInt(this.progress);
    }

    @Override
    public void fromNBT(CompoundTag tag)
    {
        super.fromNBT(tag);

        this.progress = tag.getInt("Progress");
    }

    @Override
    public void toNBT(CompoundTag tag)
    {
        super.toNBT(tag);

        tag.putInt("Progress", this.progress);
    }
}
