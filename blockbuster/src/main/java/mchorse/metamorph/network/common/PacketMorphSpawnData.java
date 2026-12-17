package mchorse.metamorph.network.common;

import java.util.UUID;

import io.netty.buffer.ByteBuf;
import mchorse.mclib.network.IMessage;
import mchorse.metamorph.api.MorphUtils;
import mchorse.metamorph.api.morphs.AbstractMorph;
import mchorse.metamorph.entity.EntityMorph;
import net.minecraft.network.FriendlyByteBuf;

public class PacketMorphSpawnData implements IMessage
{
    public int entity;
    public UUID owner;
    public AbstractMorph morph;

    public PacketMorphSpawnData()
    {}

    public PacketMorphSpawnData(int entity, UUID owner, AbstractMorph morph)
    {
        this.entity = entity;
        this.owner = owner;
        this.morph = morph;
    }

    @Override
    public void fromBytes(ByteBuf buf)
    {
        FriendlyByteBuf pbuf = buf instanceof FriendlyByteBuf ? (FriendlyByteBuf) buf : new FriendlyByteBuf(buf);

        this.entity = pbuf.readInt();
        this.owner = EntityMorph.parseOwner(pbuf.readUtf());
        this.morph = MorphUtils.morphFromBuf(pbuf);
    }

    @Override
    public void toBytes(ByteBuf buf)
    {
        FriendlyByteBuf pbuf = buf instanceof FriendlyByteBuf ? (FriendlyByteBuf) buf : new FriendlyByteBuf(buf);

        pbuf.writeInt(this.entity);
        pbuf.writeUtf(this.owner == null ? "" : this.owner.toString());
        MorphUtils.morphToBuf(pbuf, this.morph);
    }
}
