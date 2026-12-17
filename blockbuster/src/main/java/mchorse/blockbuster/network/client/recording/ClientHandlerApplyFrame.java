package mchorse.blockbuster.network.client.recording;

import mchorse.blockbuster.network.common.recording.PacketApplyFrame;
import mchorse.mclib.network.ClientMessageHandler;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public class ClientHandlerApplyFrame extends ClientMessageHandler<PacketApplyFrame>
{
    @Override
    public void run(LocalPlayer player, PacketApplyFrame message)
    {
        Entity entity = player.level().getEntity(message.getEntityID());

        if (entity instanceof LivingEntity living)
        {
            message.getFrame().apply(living, true);

            /* Frame does not apply bodyYaw, EntityActor.updateDistance() does... TODO refactor this */
            living.yBodyRot = message.getFrame().bodyYaw;
        }
    }
}
