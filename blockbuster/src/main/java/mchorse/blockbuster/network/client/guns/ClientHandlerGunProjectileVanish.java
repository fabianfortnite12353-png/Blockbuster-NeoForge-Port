package mchorse.blockbuster.network.client.guns;

import mchorse.blockbuster.common.entity.EntityGunProjectile;
import mchorse.blockbuster.network.common.guns.PacketGunProjectileVanish;
import mchorse.mclib.network.ClientMessageHandler;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;

public class ClientHandlerGunProjectileVanish extends ClientMessageHandler<PacketGunProjectileVanish>
{
    @Override
    public void run(LocalPlayer player, PacketGunProjectileVanish message)
    {
        Entity entity = player.level().getEntity(message.id);

        if (entity instanceof EntityGunProjectile)
        {
            EntityGunProjectile projectile = (EntityGunProjectile) entity;

            projectile.vanish = true;
            projectile.vanishDelay = message.delay;
        }
    }
}
