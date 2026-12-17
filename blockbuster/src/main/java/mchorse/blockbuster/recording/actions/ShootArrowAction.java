package mchorse.blockbuster.recording.actions;

import mchorse.blockbuster.recording.RecordPlayer;
import mchorse.blockbuster.recording.data.Frame;
import mchorse.blockbuster.utils.EntityUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

public class ShootArrowAction extends Action
{
    public int charge;

    public ShootArrowAction()
    {}

    public ShootArrowAction(int charge)
    {
        this.charge = charge;
    }

    @Override
    public void apply(LivingEntity actor)
    {
        RecordPlayer record = EntityUtils.getRecordPlayer(actor);

        if (record == null)
        {
            return;
        }

        Frame frame = record.getCurrentFrame();

        if (frame == null)
        {
            return;
        }

        Level world = actor.level();
        Arrow arrow = new Arrow(world, actor, new ItemStack(Items.ARROW), null);

        arrow.shootFromRotation(actor, frame.pitch, frame.yaw, 0.0F, arrowVelocity(this.charge), 1.0F);
        world.addFreshEntity(arrow);
    }

    static float arrowVelocity(int charge)
    {
        return BowItem.getPowerForTime(charge) * 3.0F;
    }

    @Override
    public void fromBuf(FriendlyByteBuf buf)
    {
        super.fromBuf(buf);
        this.charge = buf.readByte();
    }

    @Override
    public void toBuf(FriendlyByteBuf buf)
    {
        super.toBuf(buf);
        buf.writeByte(this.charge);
    }

    @Override
    public void fromNBT(CompoundTag tag)
    {
        this.charge = tag.getByte("Charge");
    }

    @Override
    public void toNBT(CompoundTag tag)
    {
        tag.putByte("Charge", (byte) this.charge);
    }
}
