package mchorse.blockbuster.network.client.guns;

import mchorse.blockbuster.common.entity.EntityGunProjectile;
import mchorse.blockbuster.network.common.guns.PacketGunProjectileSpawnData;
import mchorse.mclib.network.ClientMessageHandler;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;

public class ClientHandlerGunProjectileSpawnData extends ClientMessageHandler<PacketGunProjectileSpawnData>
{
    @Override
    public void run(LocalPlayer player, PacketGunProjectileSpawnData message)
    {
        Entity entity = player.level().getEntity(message.entity);

        if (entity instanceof EntityGunProjectile)
        {
            ((EntityGunProjectile) entity).applySpawnData(message);
        }
    }
}
