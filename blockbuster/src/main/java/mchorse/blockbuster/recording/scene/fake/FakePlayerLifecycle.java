package mchorse.blockbuster.recording.scene.fake;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.mixin.PlayerManagerAccessor;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public class FakePlayerLifecycle
{
    public static boolean shouldLogIn(LivingEntity actor, boolean realPlayer)
    {
        return actor instanceof ServerPlayer && !realPlayer && !actor.isRemoved();
    }

    public static boolean shouldLogOut(LivingEntity actor, boolean realPlayer, boolean kill)
    {
        return kill && !realPlayer && actor instanceof ServerPlayer;
    }

    public static boolean logIn(ServerPlayer player)
    {
        if (player == null)
        {
            return false;
        }

        try
        {
            MinecraftServer server = player.getServer();

            if (server == null)
            {
                return false;
            }

            PlayerList manager = server.getPlayerList();
            List<ServerPlayer> players = players(manager);
            Map<UUID, ServerPlayer> playerMap = playerMap(manager);

            if (players == null || playerMap == null)
            {
                return false;
            }

            boolean added = false;

            if (!players.contains(player))
            {
                players.add(player);
                added = true;
            }

            playerMap.put(player.getUUID(), player);

            if (added)
            {
                manager.broadcastAll(ClientboundPlayerInfoUpdatePacket.createPlayerInitializing(Collections.singletonList(player)));
            }

            if (player.level() instanceof ServerLevel world)
            {
                if (world.getEntity(player.getId()) != player)
                {
                    world.addNewPlayer(player);
                }
            }

            return true;
        }
        catch (Exception e)
        {
            Blockbuster.LOGGER.warn("Failed to log in the scene fake player '" + name(player) + "'", e);

            return false;
        }
    }

    public static boolean logOut(ServerPlayer player)
    {
        if (player == null)
        {
            return false;
        }

        try
        {
            MinecraftServer server = player.getServer();

            if (server == null)
            {
                return false;
            }

            server.getPlayerList().remove(player);

            return true;
        }
        catch (Exception e)
        {
            Blockbuster.LOGGER.warn("Failed to log out the scene fake player '" + name(player) + "'", e);

            return false;
        }
    }

    /** {@code null} when the accessor mixin did not apply (plain unit tests). */
    private static List<ServerPlayer> players(PlayerList manager)
    {
        return manager instanceof PlayerManagerAccessor accessor ? accessor.blockbuster$getPlayers() : null;
    }

    /** {@code null} when the accessor mixin did not apply (plain unit tests). */
    private static Map<UUID, ServerPlayer> playerMap(PlayerList manager)
    {
        return manager instanceof PlayerManagerAccessor accessor ? accessor.blockbuster$getPlayerMap() : null;
    }

    private static String name(Entity player)
    {
        return player instanceof Player ? ((Player) player).getGameProfile().getName() : String.valueOf(player);
    }
}
