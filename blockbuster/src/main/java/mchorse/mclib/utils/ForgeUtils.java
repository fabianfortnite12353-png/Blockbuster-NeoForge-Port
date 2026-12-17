package mchorse.mclib.utils;

import mchorse.mclib.network.AbstractDispatcher;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import java.util.Collections;
import java.util.List;

public class ForgeUtils
{
    public static List<ServerPlayer> getServerPlayers()
    {
        MinecraftServer server = AbstractDispatcher.getServer();

        if (server == null)
        {
            return Collections.emptyList();
        }

        return server.getPlayerList().getPlayers();
    }
}
