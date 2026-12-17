package mchorse.blockbuster.fabric;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;

public final class PlayerLookup
{
    private PlayerLookup()
    {}

    public static Collection<ServerPlayer> all(MinecraftServer server)
    {
        return server.getPlayerList().getPlayers();
    }

    public static Collection<ServerPlayer> world(ServerLevel world)
    {
        return new ArrayList<>(world.players());
    }

    public static Collection<ServerPlayer> tracking(Entity entity)
    {
        if (entity.level() instanceof ServerLevel level)
        {
            return new ArrayList<>(level.getChunkSource().chunkMap.getPlayers(entity.chunkPosition(), false));
        }

        return Collections.emptyList();
    }

    public static Collection<ServerPlayer> around(ServerLevel world, Vec3 pos, double radius)
    {
        double sq = radius * radius;
        ArrayList<ServerPlayer> list = new ArrayList<>();

        for (ServerPlayer player : world.players())
        {
            if (player.distanceToSqr(pos) <= sq)
            {
                list.add(player);
            }
        }

        return list;
    }
}
