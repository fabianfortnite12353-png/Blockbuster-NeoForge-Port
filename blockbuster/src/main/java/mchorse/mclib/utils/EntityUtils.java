package mchorse.mclib.utils;

import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;

public class EntityUtils
{
    private static Supplier<GameType> gameModeProvider = EntityUtils::localGameMode;

    public static void setGameModeProvider(Supplier<GameType> provider)
    {
        gameModeProvider = provider == null ? EntityUtils::localGameMode : provider;
    }

    private static GameType localGameMode()
    {
        Minecraft mc = Minecraft.getInstance();

        if (mc != null && mc.gameMode != null)
        {
            return mc.gameMode.getPlayerMode();
        }

        return null;
    }

    public static GameType getGameMode()
    {
        GameType mode = gameModeProvider.get();

        return mode == null ? GameType.SURVIVAL : mode;
    }

    public static GameType getGameMode(Player player)
    {
        return getGameMode();
    }

    public static boolean isAdventureMode(Player player)
    {
        return getGameMode(player) == GameType.ADVENTURE;
    }
}
