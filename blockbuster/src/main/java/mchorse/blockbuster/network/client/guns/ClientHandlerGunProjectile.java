package mchorse.blockbuster.network.client.guns;

import mchorse.blockbuster.common.entity.EntityGunProjectile;
import mchorse.blockbuster.network.common.guns.PacketGunProjectile;
import mchorse.mclib.network.ClientMessageHandler;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;

public class ClientHandlerGunProjectile extends ClientMessageHandler<PacketGunProjectile>
{
    @Override
    public void run(LocalPlayer player, PacketGunProjectile message)
    {
        Entity entity = player.level().getEntity(message.id);

        if (entity instanceof EntityGunProjectile)
        {
            ((EntityGunProjectile) entity).morph.set(message.morph);
        }
    }
}
