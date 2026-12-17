package mchorse.blockbuster.network.client.guns;

import mchorse.blockbuster.common.entity.EntityGunProjectile;
import mchorse.blockbuster.network.common.guns.PacketGunStuck;
import mchorse.mclib.network.ClientMessageHandler;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;

public class ClientHandlerGunStuck extends ClientMessageHandler<PacketGunStuck>
{
    @Override
    public void run(LocalPlayer player, PacketGunStuck packet)
    {
        Entity entity = player.level().getEntity(packet.id);

        if (entity instanceof EntityGunProjectile)
        {
            EntityGunProjectile bullet = (EntityGunProjectile) entity;

            bullet.stuck = true;
            bullet.targetX = packet.x;
            bullet.targetY = packet.y;
            bullet.targetZ = packet.z;
            bullet.setPos(packet.x, packet.y, packet.z);
        }
    }
}
