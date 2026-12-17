package mchorse.metamorph.network.client;

import mchorse.mclib.network.ClientMessageHandler;
import mchorse.metamorph.entity.EntityMorph;
import mchorse.metamorph.network.common.PacketMorphSpawnData;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;

public class ClientHandlerMorphSpawnData extends ClientMessageHandler<PacketMorphSpawnData>
{
    @Override
    public void run(LocalPlayer player, PacketMorphSpawnData message)
    {
        Entity entity = player.level().getEntity(message.entity);

        if (entity instanceof EntityMorph ghost)
        {
            ghost.applySpawnData(message);
        }
    }
}
