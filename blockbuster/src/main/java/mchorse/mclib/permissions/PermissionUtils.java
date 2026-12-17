package mchorse.mclib.permissions;

import mchorse.mclib.network.mclib.Dispatcher;
import mchorse.mclib.network.mclib.client.AbstractClientHandlerAnswer;
import mchorse.mclib.network.mclib.common.PacketRequestPermission;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import java.util.function.Consumer;

public class PermissionUtils
{
    public static void hasPermission(Player player, PermissionCategory permission, Consumer<Boolean> callback)
    {
        Minecraft mc = Minecraft.getInstance();

        /* In singleplayer there is no use in having a permission system */
        if (mc == null || mc.hasSingleplayerServer())
        {
            callback.accept(true);
        }
        else
        {
            AbstractClientHandlerAnswer.requestServerAnswer(Dispatcher.DISPATCHER, new PacketRequestPermission(-1, permission), callback);
        }
    }
}
