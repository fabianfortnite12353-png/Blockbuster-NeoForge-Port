package mchorse.mclib.network.mclib.client;

import mchorse.mclib.network.ClientMessageHandler;
import mchorse.mclib.network.mclib.Dispatcher;
import mchorse.mclib.network.mclib.common.PacketConfirm;
import net.minecraft.client.player.LocalPlayer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

public class ClientHandlerConfirm extends ClientMessageHandler<PacketConfirm>
{
    private static final Logger LOGGER = LoggerFactory.getLogger("mclib");

    private static PacketConfirm pendingPrompt;
    private static Consumer<Boolean> pendingAnswer;

    public static final BiConsumer<PacketConfirm, Consumer<Boolean>> HEADLESS_OPENER = (packet, answer) ->
    {
        LOGGER.info("Confirm prompt (no screen installed): {}", packet.langKey == null ? "<null key>" : packet.langKey.get());

        pendingPrompt = packet;
        pendingAnswer = answer;
    };

    public static BiConsumer<PacketConfirm, Consumer<Boolean>> screenOpener = HEADLESS_OPENER;

    public static PacketConfirm getPendingPrompt()
    {
        return pendingPrompt;
    }

    public static void answerPendingPrompt(boolean value)
    {
        Consumer<Boolean> answer = pendingAnswer;

        pendingPrompt = null;
        pendingAnswer = null;

        if (answer != null)
        {
            answer.accept(value);
        }
    }

    @Override
    public void run(LocalPlayer player, PacketConfirm packet)
    {
        switch (packet.gui)
        {
            case MCSCREEN:
                screenOpener.accept(packet, (value) ->
                {
                    this.dispatchPacket(packet, value);
                });
        }
    }

    private void dispatchPacket(PacketConfirm packet, boolean value)
    {
        packet.confirm = value;

        Dispatcher.sendToServer(packet);
    }
}
