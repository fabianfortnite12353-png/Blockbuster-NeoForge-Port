package mchorse.blockbuster.network.common;

import io.netty.buffer.ByteBuf;
import mchorse.blockbuster.common.entity.EntityActor;
import mchorse.mclib.network.IMessage;
import mchorse.metamorph.api.MorphUtils;
import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.network.FriendlyByteBuf;

public class PacketModifyActor implements IMessage
{
    public int id;
    public AbstractMorph morph;
    public boolean invisible;

    public int offset;
    public AbstractMorph previous;
    public int previousOffset;
    public boolean forceMorph;

    public PacketModifyActor()
    {}

    public PacketModifyActor(EntityActor actor)
    {
        this.id = actor.getId();
        this.morph = actor.morph.get();
        this.invisible = actor.invisible;

        this.offset = actor.pauseOffset;
        this.previous = actor.pausePreviousMorph;
        this.previousOffset = actor.pausePreviousOffset;
        this.forceMorph = actor.forceMorph;
    }

    @Override
    public void fromBytes(ByteBuf buf)
    {
        FriendlyByteBuf pbuf = buf instanceof FriendlyByteBuf ? (FriendlyByteBuf) buf : new FriendlyByteBuf(buf);

        this.id = pbuf.readInt();
        this.invisible = pbuf.readBoolean();
        this.morph = MorphUtils.morphFromBuf(pbuf);

        this.offset = pbuf.readInt();

        if (pbuf.readBoolean())
        {
            this.previous = MorphUtils.morphFromBuf(pbuf);
        }

        this.previousOffset = pbuf.readInt();
        this.forceMorph = pbuf.readBoolean();
    }

    @Override
    public void toBytes(ByteBuf buf)
    {
        FriendlyByteBuf pbuf = buf instanceof FriendlyByteBuf ? (FriendlyByteBuf) buf : new FriendlyByteBuf(buf);

        pbuf.writeInt(this.id);
        pbuf.writeBoolean(this.invisible);
        MorphUtils.morphToBuf(pbuf, this.morph);

        pbuf.writeInt(this.offset);
        pbuf.writeBoolean(this.previous != null);

        if (this.previous != null)
        {
            MorphUtils.morphToBuf(pbuf, this.previous);
        }

        pbuf.writeInt(this.previousOffset);
        pbuf.writeBoolean(this.forceMorph);
    }
}
