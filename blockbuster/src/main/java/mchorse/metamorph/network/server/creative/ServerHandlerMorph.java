package mchorse.metamorph.network.server.creative;

import mchorse.mclib.network.ServerMessageHandler;
import mchorse.metamorph.Metamorph;
import mchorse.metamorph.api.MorphAPI;
import mchorse.metamorph.network.common.creative.PacketMorph;
import net.minecraft.server.level.ServerPlayer;

public class ServerHandlerMorph extends ServerMessageHandler<PacketMorph>
{
    @Override
    public void run(ServerPlayer player, PacketMorph message)
    {
        if (player.isCreative() || Metamorph.allowMorphingIntoCategoryMorphs.get())
        {
            MorphAPI.morph(player, message.morph, Metamorph.allowMorphingIntoCategoryMorphs.get());
        }
    }
}
