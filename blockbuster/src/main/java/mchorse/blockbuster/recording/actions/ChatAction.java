package mchorse.blockbuster.recording.actions;

import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.recording.RecordUtils;
import mchorse.mclib.utils.TextUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.LivingEntity;

public class ChatAction extends Action
{
    public String message = "";

    public ChatAction()
    {}

    public ChatAction(String message)
    {
        this.message = message;
    }

    public String getMessage(LivingEntity actor)
    {
        String message = this.message;
        String prefix = Blockbuster.recordChatPrefix.get();

        if (!prefix.isEmpty())
        {
            message = prefix.replace("%NAME%", actor == null ? "Player" : actor.getName().getString()) + message;
        }

        return TextUtils.processColoredText(message);
    }

    @Override
    public void apply(LivingEntity actor)
    {
        RecordUtils.broadcastMessage(this.getMessage(actor));
    }

    @Override
    public void fromBuf(FriendlyByteBuf buf)
    {
        super.fromBuf(buf);
        this.message = buf.readUtf();
    }

    @Override
    public void toBuf(FriendlyByteBuf buf)
    {
        super.toBuf(buf);
        buf.writeUtf(this.message);
    }

    @Override
    public void fromNBT(CompoundTag tag)
    {
        this.message = tag.getString("Message");
    }

    @Override
    public void toNBT(CompoundTag tag)
    {
        tag.putString("Message", this.message);
    }
}
