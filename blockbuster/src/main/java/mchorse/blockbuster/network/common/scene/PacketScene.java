package mchorse.blockbuster.network.common.scene;

import io.netty.buffer.ByteBuf;
import mchorse.blockbuster.CommonProxy;
import mchorse.blockbuster.recording.scene.Scene;
import mchorse.blockbuster.recording.scene.SceneLocation;
import mchorse.mclib.network.IMessage;
import net.minecraft.world.level.Level;

public abstract class PacketScene implements IMessage
{
    public SceneLocation location = new SceneLocation();

    public PacketScene()
    {}

    public PacketScene(SceneLocation location)
    {
        this.location = location;
    }

    public Scene get(Level world)
    {
        if (this.location.isScene())
        {
            return CommonProxy.scenes.get(this.location.getFilename(), world);
        }

        return null;
    }

    @Override
    public void fromBytes(ByteBuf buf)
    {
        if (buf.readBoolean())
        {
            this.location.fromByteBuf(buf);
        }
    }

    @Override
    public void toBytes(ByteBuf buf)
    {
        buf.writeBoolean(this.location != null);

        if (this.location != null)
        {
            this.location.toByteBuf(buf);
        }
    }
}
