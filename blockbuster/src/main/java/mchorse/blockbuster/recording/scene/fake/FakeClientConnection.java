package mchorse.blockbuster.recording.scene.fake;

import net.minecraft.network.Connection;
import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketFlow;

public class FakeClientConnection extends Connection
{
    public FakeClientConnection()
    {
        super(PacketFlow.CLIENTBOUND);
    }

    @Override
    public <T extends PacketListener> void setupInboundProtocol(net.minecraft.network.ProtocolInfo<T> protocolInfo, T packetListener)
    {
    }
}
