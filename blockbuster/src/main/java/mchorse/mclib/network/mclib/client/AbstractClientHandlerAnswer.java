package mchorse.mclib.network.mclib.client;

import mchorse.mclib.network.AbstractDispatcher;
import mchorse.mclib.network.ClientMessageHandler;
import mchorse.mclib.network.mclib.Dispatcher;
import mchorse.mclib.network.mclib.common.IAnswerRequest;
import mchorse.mclib.network.mclib.common.PacketAnswer;
import mchorse.mclib.utils.Consumers;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.server.level.ServerPlayer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.function.Consumer;

public abstract class AbstractClientHandlerAnswer<T extends PacketAnswer> extends ClientMessageHandler<T>
{
    private static final Logger LOGGER = LoggerFactory.getLogger("mclib");

    public static final long ANSWER_TIMEOUT_MS = 5 * 60000L;

    protected static final Consumers<Object> CONSUMERS = new Consumers<>();
    protected static final Map<Integer, Long> TIME = new HashMap<>();

    /**
     * For logging / debugging purposes
     */
    protected static final Map<Integer, IAnswerRequest<?>> REQUESTS = new HashMap<>();

    @Override
    public void run(LocalPlayer player, PacketAnswer message)
    {
        CONSUMERS.consume(message.getCallbackID(), message.getValue());
        TIME.remove(message.getCallbackID());
        REQUESTS.remove(message.getCallbackID());
    }

    public static void sweep(long now)
    {
        Iterator<Map.Entry<Integer, Long>> it = TIME.entrySet().iterator();

        while (it.hasNext())
        {
            Map.Entry<Integer, Long> entry = it.next();

            if (entry.getValue() + ANSWER_TIMEOUT_MS < now)
            {
                IAnswerRequest<?> request = REQUESTS.get(entry.getKey());

                LOGGER.info("Timeout for the answer request " + (request == null ? "<unknown>" : request.getClass().getSimpleName()) + ". The consumer has been removed.");

                CONSUMERS.remove(entry.getKey());
                REQUESTS.remove(entry.getKey());
                it.remove();
            }
        }
    }

    public static void resetAll()
    {
        for (Integer id : TIME.keySet())
        {
            CONSUMERS.remove(id);
        }

        TIME.clear();
        REQUESTS.clear();
    }

    public static <T extends Serializable> void requestServerAnswer(AbstractDispatcher dispatcher, IAnswerRequest<T> request, Consumer<T> callback)
    {
        int id = CONSUMERS.register((obj) ->
        {
            T param;

            try
            {
                param = (T) obj;
            }
            catch (ClassCastException e)
            {
                LOGGER.error("Type of the answer's value is incompatible with the consumer generic type!");
                e.printStackTrace();

                return;
            }

            callback.accept(param);
        });

        TIME.put(id, System.currentTimeMillis());
        REQUESTS.put(id, request);
        request.setCallbackID(id);

        dispatcher.sendToServer(request);
    }

    public static <T extends Serializable> void sendAnswerTo(ServerPlayer receiver, PacketAnswer<T> answer)
    {
        Dispatcher.sendTo(answer, receiver);
    }
}
