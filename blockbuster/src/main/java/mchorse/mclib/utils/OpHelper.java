package mchorse.mclib.utils;

import java.util.function.IntPredicate;
import java.util.function.IntSupplier;
import net.minecraft.server.level.ServerPlayer;

public class OpHelper
{
    /**
     * Minimum OP level according to vanilla code
     */
    public static final int VANILLA_OP_LEVEL = 2;

    private static IntSupplier clientOpLevelProvider = () -> 0;

    public static void setClientOpLevelProvider(IntSupplier provider)
    {
        clientOpLevelProvider = provider == null ? () -> 0 : provider;
    }

    /**
     * Highest vanilla op level (a level-4 owner in singleplayer-with-cheats).
     */
    public static final int MAX_OP_LEVEL = 4;

    public static int probeOpLevel(IntPredicate hasPermissionLevel)
    {
        if (hasPermissionLevel == null)
        {
            return 0;
        }

        for (int level = MAX_OP_LEVEL; level > 0; level--)
        {
            if (hasPermissionLevel.test(level))
            {
                return level;
            }
        }

        return 0;
    }

    public static int getPlayerOpLevel()
    {
        return clientOpLevelProvider.getAsInt();
    }

    public static boolean isPlayerOp()
    {
        return isOp(getPlayerOpLevel());
    }

    public static boolean isPlayerOp(ServerPlayer player)
    {
        if (player == null)
        {
            return false;
        }

        return player.hasPermissions(VANILLA_OP_LEVEL);
    }

    public static boolean isOp(int opLevel)
    {
        return opLevel >= VANILLA_OP_LEVEL;
    }
}
