package mchorse.blockbuster.network.server.gun;

import mchorse.blockbuster.common.GunProps;
import mchorse.blockbuster.common.item.ItemGun;
import mchorse.blockbuster.network.common.guns.PacketZoomCommand;
import mchorse.blockbuster.utils.NBTUtils;
import mchorse.mclib.network.ServerMessageHandler;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

public class ServerHandlerZoomCommand extends ServerMessageHandler<PacketZoomCommand>
{
    @Override
    public void run(ServerPlayer player, PacketZoomCommand message)
    {
        if (!(player.getMainHandItem().getItem() instanceof ItemGun))
        {
            return;
        }

        Entity entity = player.level().getEntity(message.entity);
        GunProps props = NBTUtils.getGunProps(player.getMainHandItem());

        if (props == null || !(entity instanceof Player))
        {
            return;
        }

        if (message.zoomOn)
        {
            ItemGun.commandSink.execute(player, props.zoomOnCommand);
        }
        else
        {
            ItemGun.commandSink.execute(player, props.zoomOffCommand);
        }
    }
}
