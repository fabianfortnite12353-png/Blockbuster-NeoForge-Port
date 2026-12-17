package mchorse.blockbuster.network.server;

import mchorse.blockbuster.network.Dispatcher;
import mchorse.blockbuster.recording.data.Frame;
import mchorse.blockbuster.network.common.recording.PacketApplyFrame;
import mchorse.mclib.network.ServerMessageHandler;
import mchorse.mclib.utils.OpHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public class ServerHandlerApplyFrame extends ServerMessageHandler<PacketApplyFrame>
{
    @Override
    public void run(ServerPlayer player, PacketApplyFrame packet)
    {
        if (!OpHelper.isPlayerOp(player))
        {
            return;
        }

        Entity entity = player.level().getEntity(packet.getEntityID());

        if (entity instanceof LivingEntity living)
        {
            Frame frame = packet.getFrame();

            frame.apply(living, true);

            /* Frame does not apply bodyYaw, EntityActor.updateDistance() does... TODO refactor this */
            living.yBodyRot = frame.bodyYaw;

            Dispatcher.sendToAll(packet);
        }
    }
}
