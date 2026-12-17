package mchorse.blockbuster.recording.scene.fake;

import net.minecraft.network.PacketSendListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.jetbrains.annotations.Nullable;

public class FakePlayerNetworkHandler extends ServerGamePacketListenerImpl
{
    public FakePlayerNetworkHandler(ServerPlayer player)
    {
        super(player.getServer(), new FakeClientConnection(), player, CommonListenerCookie.createInitial(player.getGameProfile(), false));
    }

    @Override
    public void send(Packet<?> packet, @Nullable PacketSendListener callbacks)
    {
    }
}
