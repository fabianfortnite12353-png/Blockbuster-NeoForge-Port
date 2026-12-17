package mchorse.blockbuster.network.common;

import io.netty.buffer.ByteBuf;
import mchorse.blockbuster.common.entity.EntityActor;
import mchorse.mclib.network.ForgeByteBufUtils;
import mchorse.mclib.network.IMessage;
import mchorse.metamorph.api.MorphUtils;
import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.network.FriendlyByteBuf;

public class PacketActorSpawnData implements IMessage
{
    public int id;
    public AbstractMorph morph;
    public boolean invisible;
    public boolean enableBurning;
    public boolean noClip;

    /** Whether the playback block below is present. */
    public boolean hasPlayback;
    public boolean playing;
    public int tick;
    public String filename = "";

    public AbstractMorph replayMorph;

    public boolean invulnerable;
    public boolean renderLast;

    public PacketActorSpawnData()
    {}

    public PacketActorSpawnData(EntityActor actor)
    {
        this.id = actor.getId();
        this.morph = actor.morph.get();
        this.invisible = actor.invisible;
        this.enableBurning = actor.enableBurning;
        this.noClip = actor.noPhysics;

        this.hasPlayback = actor.playback != null;

        if (this.hasPlayback)
        {
            this.playing = actor.playback.playing;
            this.tick = actor.playback.tick;
            this.filename = actor.playback.record == null ? "" : actor.playback.record.filename;
            this.replayMorph = actor.playback.getReplay() == null ? null : actor.playback.getReplay().morph;
        }

        this.invulnerable = actor.isInvulnerable();
        this.renderLast = actor.renderLast;
    }

    @Override
    public void fromBytes(ByteBuf buf)
    {
        FriendlyByteBuf pbuf = buf instanceof FriendlyByteBuf ? (FriendlyByteBuf) buf : new FriendlyByteBuf(buf);

        this.id = pbuf.readInt();
        this.morph = MorphUtils.morphFromBuf(pbuf);
        this.invisible = pbuf.readBoolean();
        this.enableBurning = pbuf.readBoolean();
        this.noClip = pbuf.readBoolean();

        this.hasPlayback = pbuf.readBoolean();

        if (this.hasPlayback)
        {
            this.playing = pbuf.readBoolean();
            this.tick = pbuf.readInt();
            this.filename = ForgeByteBufUtils.readUTF8String(pbuf);

            if (pbuf.readBoolean())
            {
                this.replayMorph = MorphUtils.morphFromBuf(pbuf);
            }
        }

        this.invulnerable = pbuf.readBoolean();
        this.renderLast = pbuf.readBoolean();
    }

    @Override
    public void toBytes(ByteBuf buf)
    {
        FriendlyByteBuf pbuf = buf instanceof FriendlyByteBuf ? (FriendlyByteBuf) buf : new FriendlyByteBuf(buf);

        pbuf.writeInt(this.id);
        MorphUtils.morphToBuf(pbuf, this.morph);
        pbuf.writeBoolean(this.invisible);
        pbuf.writeBoolean(this.enableBurning);
        pbuf.writeBoolean(this.noClip);

        pbuf.writeBoolean(this.hasPlayback);

        if (this.hasPlayback)
        {
            pbuf.writeBoolean(this.playing);
            pbuf.writeInt(this.tick);
            ForgeByteBufUtils.writeUTF8String(pbuf, this.filename == null ? "" : this.filename);

            pbuf.writeBoolean(this.replayMorph != null);

            if (this.replayMorph != null)
            {
                MorphUtils.morphToBuf(pbuf, this.replayMorph);
            }
        }

        pbuf.writeBoolean(this.invulnerable);
        pbuf.writeBoolean(this.renderLast);
    }
}
