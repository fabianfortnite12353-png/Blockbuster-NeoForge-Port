package mchorse.mclib.network.mclib.server;

import mchorse.mclib.McLib;
import mchorse.mclib.network.ServerMessageHandler;
import mchorse.mclib.network.mclib.common.PacketDropItem;
import mchorse.mclib.utils.OpHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import java.util.function.Supplier;

public class ServerHandlerDropItem extends ServerMessageHandler<PacketDropItem>
{
    public static Supplier<Boolean> opDropItems = () -> McLib.opDropItems.get();

    @Override
    public void run(ServerPlayer player, PacketDropItem message)
    {
        if (player.isCreative() && opDropItems.get() || OpHelper.isPlayerOp(player))
        {
            ItemStack stack = message.stack;

            player.getInventory().add(stack);
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2F, 1F);
            player.inventoryMenu.broadcastChanges();
        }
    }
}
