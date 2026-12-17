package mchorse.blockbuster.network.server.gun;

import mchorse.blockbuster.common.GunProps;
import mchorse.blockbuster.common.entity.EntityActor;
import mchorse.blockbuster.common.item.GunState;
import mchorse.blockbuster.common.item.ItemGun;
import mchorse.blockbuster.network.Dispatcher;
import mchorse.blockbuster.network.common.guns.PacketGunInteract;
import mchorse.blockbuster.utils.NBTUtils;
import mchorse.mclib.network.ServerMessageHandler;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class ServerHandlerGunInteract extends ServerMessageHandler<PacketGunInteract>
{
    @Override
    public void run(ServerPlayer player, PacketGunInteract packet)
    {
        interactWithGun(player, player.level().getEntity(packet.id), packet.stack);
    }

    public static void interactWithGun(ServerPlayer player, Entity entity, ItemStack stack)
    {
        if (stack == null || !(stack.getItem() instanceof ItemGun))
        {
            return;
        }

        ItemGun gun = (ItemGun) stack.getItem();
        GunProps props = NBTUtils.getGunProps(stack);

        if (props == null)
        {
            return;
        }

        if (props.state == GunState.READY_TO_SHOOT && (entity instanceof EntityActor || props.storedShotDelay == 0))
        {
            if (player != null)
            {
                Dispatcher.sendTo(new PacketGunInteract(stack, entity == null ? 0 : entity.getId()), player);
            }

            Player entityPlayer;

            if (entity instanceof Player)
            {
                entityPlayer = (Player) entity;
            }
            else if (entity instanceof EntityActor actor)
            {
                entityPlayer = actor.fakePlayer;
            }
            else
            {
                entityPlayer = null;
            }

            if (entityPlayer == null)
            {
                return;
            }

            gun.shootIt(stack, entityPlayer, entityPlayer.level());
        }
    }
}
