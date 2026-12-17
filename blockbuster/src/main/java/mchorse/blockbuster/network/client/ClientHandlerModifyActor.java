package mchorse.blockbuster.network.client;

import mchorse.blockbuster.common.entity.EntityActor;
import mchorse.blockbuster.network.common.PacketModifyActor;
import mchorse.mclib.network.ClientMessageHandler;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;

public class ClientHandlerModifyActor extends ClientMessageHandler<PacketModifyActor>
{
    @Override
    public void run(LocalPlayer player, PacketModifyActor message)
    {
        if (player == null || player.level() == null)
        {
            return;
        }

        Entity entity = player.level().getEntity(message.id);

        if (entity instanceof EntityActor actor)
        {
            actor.modify.add(message);
        }
    }
}
