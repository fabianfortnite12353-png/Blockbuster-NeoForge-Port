package mchorse.blockbuster.network.client.guns;

import mchorse.blockbuster.common.GunProps;
import mchorse.blockbuster.common.item.GunState;
import mchorse.blockbuster.common.item.ItemGun;
import mchorse.blockbuster.network.common.guns.PacketGunInteract;
import mchorse.blockbuster.utils.NBTUtils;
import mchorse.mclib.network.ClientMessageHandler;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

public class ClientHandlerGunInteract extends ClientMessageHandler<PacketGunInteract>
{
    @Override
    public void run(LocalPlayer player, PacketGunInteract packet)
    {
        if (packet.stack == null || !(packet.stack.getItem() instanceof ItemGun))
        {
            return;
        }

        ItemGun gun = (ItemGun) packet.stack.getItem();
        Entity entity = player.level().getEntity(packet.id);
        GunProps props = NBTUtils.getGunProps(packet.stack);

        if (entity instanceof Player && props != null)
        {
            if (props.state == GunState.READY_TO_SHOOT && props.storedShotDelay == 0)
            {
                gun.shootIt(packet.stack, player, entity.level());
            }
        }
    }
}
