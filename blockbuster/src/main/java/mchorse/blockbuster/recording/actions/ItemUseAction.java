package mchorse.blockbuster.recording.actions;

import mchorse.blockbuster.recording.RecordPlayer;
import mchorse.blockbuster.recording.data.Frame;
import mchorse.blockbuster.utils.EntityUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class ItemUseAction extends Action
{
    public InteractionHand hand = InteractionHand.MAIN_HAND;

    public ItemUseAction()
    {}

    public ItemUseAction(InteractionHand hand)
    {
        this.hand = hand;
    }

    @Override
    public void apply(LivingEntity actor)
    {
        ItemStack item = actor.getItemInHand(this.hand);

        if (item == null || item.isEmpty())
        {
            return;
        }

        RecordPlayer record = EntityUtils.getRecordPlayer(actor);

        if (record == null)
        {
            return;
        }

        Frame frame = record.getCurrentFrame();
        Player player = Action.resolvePlayer(actor);

        if (frame == null || player == null)
        {
            return;
        }

        this.copyActor(actor, player, frame);

        item.getItem().use(actor.level(), player, this.hand);
    }

    @Override
    public void fromBuf(FriendlyByteBuf buf)
    {
        super.fromBuf(buf);
        this.hand = buf.readByte() == 0 ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
    }

    @Override
    public void toBuf(FriendlyByteBuf buf)
    {
        super.toBuf(buf);
        buf.writeByte((byte) (this.hand.equals(InteractionHand.MAIN_HAND) ? 0 : 1));
    }

    @Override
    public void fromNBT(CompoundTag tag)
    {
        this.hand = tag.getByte("Hand") == 0 ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
    }

    @Override
    public void toNBT(CompoundTag tag)
    {
        tag.putByte("Hand", (byte) (this.hand.equals(InteractionHand.MAIN_HAND) ? 0 : 1));
    }
}
