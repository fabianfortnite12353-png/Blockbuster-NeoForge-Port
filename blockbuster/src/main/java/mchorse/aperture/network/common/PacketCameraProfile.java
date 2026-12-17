package mchorse.aperture.network.common;

import io.netty.buffer.ByteBuf;
import mchorse.aperture.camera.CameraProfile;
import mchorse.mclib.network.ForgeByteBufUtils;
import mchorse.mclib.network.IMessage;

public class PacketCameraProfile implements IMessage
{
    public boolean play;
    public String filename;
    public CameraProfile profile;

    public PacketCameraProfile()
    {}

    public PacketCameraProfile(String filename, CameraProfile profile)
    {
        this(filename, profile, false);
    }

    public PacketCameraProfile(String filename, CameraProfile profile, boolean play)
    {
        this.play = play;
        this.filename = filename;
        this.profile = profile;
    }

    @Override
    public void fromBytes(ByteBuf buf)
    {
        this.play = buf.readBoolean();
        this.filename = ForgeByteBufUtils.readUTF8String(buf);
        this.profile = new CameraProfile(null);
        this.profile.fromBytes(buf);
    }

    @Override
    public void toBytes(ByteBuf buf)
    {
        buf.writeBoolean(this.play);
        ForgeByteBufUtils.writeUTF8String(buf, this.filename);
        this.profile.toBytes(buf);
    }
}
