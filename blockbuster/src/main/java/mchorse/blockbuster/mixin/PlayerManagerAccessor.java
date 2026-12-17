package mchorse.blockbuster.mixin;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(PlayerList.class)
public interface PlayerManagerAccessor
{
    @Accessor("players")
    List<ServerPlayer> blockbuster$getPlayers();

    @Accessor("playersByUUID")
    Map<UUID, ServerPlayer> blockbuster$getPlayerMap();
}
