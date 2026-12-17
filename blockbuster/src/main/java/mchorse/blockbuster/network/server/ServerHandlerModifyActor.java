package mchorse.blockbuster.network.server;

import mchorse.blockbuster.common.entity.EntityActor;
import mchorse.blockbuster.network.common.PacketModifyActor;
import mchorse.mclib.network.ServerMessageHandler;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

public class ServerHandlerModifyActor extends ServerMessageHandler<PacketModifyActor>
{
    @Override
    public void run(ServerPlayer player, PacketModifyActor message)
    {
        if (player == null)
        {
            return;
        }

        Entity entity = player.level().getEntity(message.id);

        if (entity instanceof EntityActor actor)
        {
            actor.modify(message.morph, message.invisible, true);
        }
    }
}
