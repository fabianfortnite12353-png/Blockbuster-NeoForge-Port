package mchorse.blockbuster.network.common.guns;

import io.netty.buffer.ByteBuf;
import mchorse.mclib.network.IMessage;
import mchorse.metamorph.api.MorphUtils;
import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.network.FriendlyByteBuf;

public class PacketGunProjectile implements IMessage
{
    public int id;
    public AbstractMorph morph;

    public PacketGunProjectile()
    {}

    public PacketGunProjectile(int id, AbstractMorph morph)
    {
        this.id = id;
        this.morph = morph;
    }

    @Override
    public void fromBytes(ByteBuf buf)
    {
        FriendlyByteBuf pbuf = buf instanceof FriendlyByteBuf ? (FriendlyByteBuf) buf : new FriendlyByteBuf(buf);

        this.id = pbuf.readInt();
        this.morph = MorphUtils.morphFromBuf(pbuf);
    }

    @Override
    public void toBytes(ByteBuf buf)
    {
        FriendlyByteBuf pbuf = buf instanceof FriendlyByteBuf ? (FriendlyByteBuf) buf : new FriendlyByteBuf(buf);

        pbuf.writeInt(this.id);
        MorphUtils.morphToBuf(pbuf, this.morph);
    }
}
