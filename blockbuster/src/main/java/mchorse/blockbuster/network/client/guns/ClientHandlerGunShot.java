package mchorse.blockbuster.network.client.guns;

import mchorse.blockbuster.client.render.item.TileEntityGunItemStackRenderer;
import mchorse.blockbuster.network.common.guns.PacketGunShot;
import mchorse.mclib.network.ClientMessageHandler;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public class ClientHandlerGunShot extends ClientMessageHandler<PacketGunShot>
{
    @Override
    public void run(LocalPlayer player, PacketGunShot message)
    {
        Entity entity = player.level().getEntity(message.entity);

        if (entity instanceof LivingEntity)
        {
            LivingEntity base = (LivingEntity) entity;

            TileEntityGunItemStackRenderer.shot(base.getMainHandItem());
        }
    }
}
