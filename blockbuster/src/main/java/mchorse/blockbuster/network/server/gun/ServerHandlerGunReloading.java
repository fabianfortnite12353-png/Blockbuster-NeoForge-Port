package mchorse.blockbuster.network.server.gun;

import mchorse.blockbuster.common.item.ItemGun;
import mchorse.blockbuster.network.common.guns.PacketGunReloading;
import mchorse.mclib.network.ServerMessageHandler;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public class ServerHandlerGunReloading extends ServerMessageHandler<PacketGunReloading>
{
    @Override
    public void run(ServerPlayer player, PacketGunReloading packet)
    {
        ItemStack item = player.getMainHandItem();

        if (item.getItem() instanceof ItemGun)
        {
            ItemGun gun = (ItemGun) item.getItem();

            gun.reload(player, item);
        }
    }
}
