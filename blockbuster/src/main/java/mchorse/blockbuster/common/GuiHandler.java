package mchorse.blockbuster.common;

import mchorse.blockbuster.network.Dispatcher;
import mchorse.blockbuster.network.common.PacketOpenGui;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

public class GuiHandler
{
    public static final int PLAYBACK = 0;
    public static final int ACTOR = 1;
    public static final int MODEL_BLOCK = 3;

    private static final Logger LOGGER = LoggerFactory.getLogger("blockbuster");

    private static final Map<Integer, GuiFactory> FACTORIES = new HashMap<>();

    private static ModelBlockOpener modelBlockOpener;

    @FunctionalInterface
    public interface ModelBlockOpener
    {
        void open(Player player, int x, int y, int z);
    }

    @FunctionalInterface
    public interface GuiFactory
    {
        void open(int x, int y, int z);
    }

    public static void register(int id, GuiFactory factory)
    {
        FACTORIES.put(id, factory);
    }

    /** Test/reset hook: drop every registered factory. */
    public static void clearFactories()
    {
        FACTORIES.clear();
    }

    public static void setModelBlockOpener(ModelBlockOpener opener)
    {
        modelBlockOpener = opener;
    }

    public static void openModelBlock(Player player, int x, int y, int z)
    {
        if (modelBlockOpener == null)
        {
            LOGGER.warn("GuiHandler.openModelBlock: no client opener installed - ignored");

            return;
        }

        modelBlockOpener.open(player, x, y, z);
    }

    public static void open(Player player, int id, int x, int y, int z)
    {
        if (player.level().isClientSide)
        {
            route(id, x, y, z);
        }
        else if (player instanceof ServerPlayer serverPlayer)
        {
            Dispatcher.sendTo(new PacketOpenGui(id, x, y, z), serverPlayer);
        }
        else
        {
            LOGGER.warn("GuiHandler.open: player is neither a client nor a server player (id={}) - dropped", id);
        }
    }

    public static void route(int id, int x, int y, int z)
    {
        GuiFactory factory = FACTORIES.get(id);

        if (factory == null)
        {
            LOGGER.warn("GuiHandler: no screen factory registered for GUI id {} - ignored", id);

            return;
        }

        factory.open(x, y, z);
    }
}
