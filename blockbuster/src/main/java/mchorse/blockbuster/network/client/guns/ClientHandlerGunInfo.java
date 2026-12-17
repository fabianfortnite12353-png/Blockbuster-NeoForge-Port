package mchorse.blockbuster.network.client.guns;

import mchorse.blockbuster.client.render.item.TileEntityGunItemStackRenderer;
import mchorse.blockbuster.common.GunProps;
import mchorse.blockbuster.network.common.guns.PacketGunInfo;
import mchorse.blockbuster.utils.NBTUtils;
import mchorse.mclib.network.ClientMessageHandler;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public class ClientHandlerGunInfo extends ClientMessageHandler<PacketGunInfo>
{
    @Override
    public void run(LocalPlayer player, PacketGunInfo message)
    {
        Entity entity = player.level().getEntity(message.entity);

        if (entity instanceof LivingEntity)
        {
            ItemStack stack = ((LivingEntity) entity).getMainHandItem();

            if (!stack.isEmpty())
            {
                NBTUtils.saveGunProps(stack, message.tag);

                GunProps fresh = NBTUtils.getGunProps(stack);

                if (fresh != null)
                {
                    TileEntityGunItemStackRenderer.transplantState(stack, fresh.state);
                }
            }
        }
    }
}
