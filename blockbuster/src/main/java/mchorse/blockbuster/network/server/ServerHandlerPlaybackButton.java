package mchorse.blockbuster.network.server;

import mchorse.blockbuster.common.item.ItemPlayback;
import mchorse.blockbuster.network.common.PacketPlaybackButton;
import mchorse.mclib.network.ServerMessageHandler;
import mchorse.mclib.utils.OpHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public class ServerHandlerPlaybackButton extends ServerMessageHandler<PacketPlaybackButton>
{
    @Override
    public void run(ServerPlayer player, PacketPlaybackButton message)
    {
        if (!OpHelper.isPlayerOp(player))
        {
            return;
        }

        ItemStack stack = player.getMainHandItem();

        if (!(stack.getItem() instanceof ItemPlayback))
        {
            stack = player.getOffhandItem();
        }

        if (!(stack.getItem() instanceof ItemPlayback))
        {
            return;
        }

        rewrite(stack, message);
    }

    public static void rewrite(ItemStack stack, PacketPlaybackButton message)
    {
        CompoundTag compound = mchorse.blockbuster.utils.StackNBT.getOrCreateCopy(stack);

        compound.remove("CameraPlay");
        compound.remove("CameraProfile");
        compound.remove("Scene");

        if (message.location.isScene())
        {
            compound.putString("Scene", message.location.getFilename());
        }

        if (message.mode == 1)
        {
            compound.putBoolean("CameraPlay", true);
        }
        else if (message.mode == 2)
        {
            compound.putString("CameraProfile", message.profile);
        }

        mchorse.blockbuster.utils.StackNBT.set(stack, compound);
    }
}
