package mchorse.mclib.network;

import io.netty.buffer.Unpooled;
import mchorse.mclib.network.chunked.ChunkedTransport;
import mchorse.blockbuster.fabric.PacketByteBufs;
import mchorse.blockbuster.fabric.PlayerLookup;
import mchorse.blockbuster.fabric.ServerPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BiConsumer;

public abstract class AbstractDispatcher
{
    protected static final Logger LOGGER = LoggerFactory.getLogger("mclib");

    private static final List<AbstractDispatcher> INSTANCES = new CopyOnWriteArrayList<>();

    private static volatile MinecraftServer server;

    private static volatile BiConsumer<ResourceLocation, FriendlyByteBuf> clientSender;

    private final String modID;
    private final ResourceLocation chunkChannel;
    private final List<Registration> registrations = new ArrayList<>();
    private final Map<Class<? extends IMessage>, ResourceLocation> channelsByClass = new LinkedHashMap<>();
    private final Map<ResourceLocation, Registration> serverReceivers = new LinkedHashMap<>();
    private final Map<ResourceLocation, Registration> clientReceivers = new LinkedHashMap<>();
    private final AtomicInteger transferIds = new AtomicInteger();
    private final Map<UUID, ChunkedTransport.Reassembler> serverReassemblers = new ConcurrentHashMap<>();
    private final ChunkedTransport.Reassembler clientReassembler = new ChunkedTransport.Reassembler();
    private boolean chunkWired;

    private static final UUID NIL_UUID = new UUID(0L, 0L);

    public AbstractDispatcher(String modID)
    {
        this.modID = modID;
        this.chunkChannel = ResourceLocation.fromNamespaceAndPath(modID, "chunk");

        INSTANCES.add(this);
    }

    /**
     * Here you supposed to register packets to handlers
     */
    public abstract void register();

    /* Static lifecycle wiring (called from mod entrypoints) */

    public static void setServer(MinecraftServer runningServer)
    {
        server = runningServer;
    }

    public static MinecraftServer getServer()
    {
        return server;
    }

    public static void setClientSender(BiConsumer<ResourceLocation, FriendlyByteBuf> sender)
    {
        clientSender = sender;
    }

    /** Server-side per-player chunk state cleanup (ServerPlayConnectionEvents.DISCONNECT). */
    public static void onPlayerDisconnect(UUID player)
    {
        for (AbstractDispatcher dispatcher : INSTANCES)
        {
            dispatcher.serverReassemblers.remove(player);
        }
    }

    public static void resetAllClientState()
    {
        for (AbstractDispatcher dispatcher : INSTANCES)
        {
            dispatcher.clientReassembler.reset();
        }
    }

    /* Registration */

    public <REQ extends IMessage> void register(Class<REQ> message, Class<? extends AbstractMessageHandler<? super REQ>> handler, Side side)
    {
        this.registerInternal(message, handler.getName(), side);
    }

    public <REQ extends IMessage> void register(Class<REQ> message, String handlerClassName, Side side)
    {
        this.registerInternal(message, handlerClassName, side);
    }

    private void registerInternal(Class<? extends IMessage> message, String handlerClassName, Side side)
    {
        this.ensureChunkWired();

        ResourceLocation channel = this.channelsByClass.computeIfAbsent(message, clazz -> ResourceLocation.fromNamespaceAndPath(this.modID, channelName(clazz)));
        Registration registration = new Registration(message, handlerClassName, side, channel);

        this.registrations.add(registration);

        Map<ResourceLocation, Registration> receivers = side == Side.SERVER ? this.serverReceivers : this.clientReceivers;

        if (receivers.putIfAbsent(channel, registration) != null)
        {
            LOGGER.warn("Dispatcher {}: duplicate {}-side registration for {} - keeping the first handler", this.modID, side, channel);

            return;
        }

        if (side == Side.SERVER)
        {
            /* fail fast on the server side: bad handler = boot-time error, like Forge */
            registration.handler();
            this.wireRegisterServerReceiver(channel);
        }
    }

    private void ensureChunkWired()
    {
        if (!this.chunkWired)
        {
            this.chunkWired = true;
            this.wireRegisterServerReceiver(this.chunkChannel);
        }
    }

    public static String channelName(Class<?> packet)
    {
        String name = packet.getSimpleName();

        if (name.startsWith("Packet"))
        {
            name = name.substring("Packet".length());
        }

        return name.replaceAll("([a-z0-9])([A-Z])", "$1_$2").toLowerCase(Locale.ROOT);
    }

    /* Introspection (ledger test, client hooks) */

    public String getModID()
    {
        return this.modID;
    }

    public ResourceLocation getChunkChannel()
    {
        return this.chunkChannel;
    }

    public List<Registration> getRegistrations()
    {
        return Collections.unmodifiableList(this.registrations);
    }

    /** Unique CLIENT-side channels, for ClientDispatcherHooks wiring. */
    public List<ResourceLocation> getClientChannels()
    {
        return new ArrayList<>(this.clientReceivers.keySet());
    }

    public void sendToTracked(Entity entity, IMessage message)
    {
        for (ServerPlayer player : PlayerLookup.tracking(entity))
        {
            this.sendTo(message, player);
        }
    }

    /**
     * Send message to given player
     */
    public void sendTo(IMessage message, ServerPlayer player)
    {
        this.sendTo(message, player, null);
    }

    public void sendTo(IMessage message, ServerPlayer player, Runnable onSent)
    {
        ResourceLocation channel = this.channelFor(message);
        FriendlyByteBuf buf = this.encode(message);

        if (buf.readableBytes() > ChunkedTransport.CHUNK_SIZE)
        {
            for (byte[] frame : ChunkedTransport.split(this.transferIds.getAndIncrement(), this.innerPayload(channel, buf)))
            {
                this.wireSendToPlayer(this.chunkChannel, wrapFrame(frame), player);
            }
        }
        else
        {
            this.wireSendToPlayer(channel, buf, player);
        }

        if (onSent != null)
        {
            onSent.run();
        }
    }

    /**
     * Send message to all players
     */
    public void sendToAll(IMessage message)
    {
        MinecraftServer running = server;

        if (running == null)
        {
            LOGGER.warn("Dispatcher {}: sendToAll({}) with no running server - dropped", this.modID, message.getClass().getSimpleName());

            return;
        }

        for (ServerPlayer player : PlayerLookup.all(running))
        {
            this.sendTo(message, player);
        }
    }

    /**
     * Send message to all players around the given point
     */
    public void sendToAllAround(IMessage message, TargetPoint point)
    {
        MinecraftServer running = server;

        if (running == null)
        {
            LOGGER.warn("Dispatcher {}: sendToAllAround({}) with no running server - dropped", this.modID, message.getClass().getSimpleName());

            return;
        }

        ServerLevel world = running.getLevel(point.dimension);

        if (world == null)
        {
            LOGGER.warn("Dispatcher {}: sendToAllAround({}) - unknown dimension {}", this.modID, message.getClass().getSimpleName(), point.dimension);

            return;
        }

        for (ServerPlayer player : PlayerLookup.around(world, new Vec3(point.x, point.y, point.z), point.range))
        {
            this.sendTo(message, player);
        }
    }

    /**
     * Send message to the server
     */
    public void sendToServer(IMessage message)
    {
        this.sendToServer(message, null);
    }

    public void sendToServer(IMessage message, Runnable onSent)
    {
        ResourceLocation channel = this.channelFor(message);
        FriendlyByteBuf buf = this.encode(message);

        if (buf.readableBytes() > ChunkedTransport.CHUNK_SIZE)
        {
            for (byte[] frame : ChunkedTransport.split(this.transferIds.getAndIncrement(), this.innerPayload(channel, buf)))
            {
                this.wireSendToServer(this.chunkChannel, wrapFrame(frame));
            }
        }
        else
        {
            this.wireSendToServer(channel, buf);
        }

        if (onSent != null)
        {
            onSent.run();
        }
    }

    public void receiveServer(ResourceLocation channel, FriendlyByteBuf buf, ServerPlayer player)
    {
        if (channel.equals(this.chunkChannel))
        {
            UUID key = player != null ? player.getUUID() : NIL_UUID;
            ChunkedTransport.Reassembler reassembler = this.serverReassemblers.computeIfAbsent(key, uuid -> new ChunkedTransport.Reassembler());
            byte[] payload = reassembler.receive(buf);

            if (payload != null)
            {
                FriendlyByteBuf inner = new FriendlyByteBuf(Unpooled.wrappedBuffer(payload));

                this.receiveServer(ResourceLocation.parse(inner.readUtf()), inner, player);
            }

            return;
        }

        Registration registration = this.serverReceivers.get(channel);

        if (registration == null)
        {
            LOGGER.warn("Dispatcher {}: no server receiver for {} - dropped", this.modID, channel);

            return;
        }

        IMessage message = this.createPacket(registration);

        if (message == null)
        {
            return;
        }

        message.fromBytes(buf);

        IMessage reply = registration.handler().handleServerMessage(player, message);

        if (reply != null)
        {
            this.sendTo(reply, player);
        }
    }

    public void receiveClient(ResourceLocation channel, FriendlyByteBuf buf)
    {
        if (channel.equals(this.chunkChannel))
        {
            byte[] payload = this.clientReassembler.receive(buf);

            if (payload != null)
            {
                FriendlyByteBuf inner = new FriendlyByteBuf(Unpooled.wrappedBuffer(payload));

                this.receiveClient(ResourceLocation.parse(inner.readUtf()), inner);
            }

            return;
        }

        Registration registration = this.clientReceivers.get(channel);

        if (registration == null)
        {
            LOGGER.warn("Dispatcher {}: no client receiver for {} - dropped", this.modID, channel);

            return;
        }

        IMessage message = this.createPacket(registration);

        if (message == null)
        {
            return;
        }

        message.fromBytes(buf);

        IMessage reply = registration.handler().handleClientMessage(message);

        if (reply != null)
        {
            this.sendToServer(reply);
        }
    }

    protected void wireSendToPlayer(ResourceLocation channel, FriendlyByteBuf buf, ServerPlayer player)
    {
        ServerPlayNetworking.send(player, channel, buf);
    }

    protected void wireSendToServer(ResourceLocation channel, FriendlyByteBuf buf)
    {
        BiConsumer<ResourceLocation, FriendlyByteBuf> sender = clientSender;

        if (sender != null)
        {
            sender.accept(channel, buf);
        }
        else
        {
            LOGGER.warn("Dispatcher {}: sendToServer({}) with no client sender installed (dedicated server or headless) - dropped", this.modID, channel);
        }
    }

    protected void wireRegisterServerReceiver(ResourceLocation channel)
    {
        ServerPlayNetworking.registerGlobalReceiver(channel, (mcServer, player, handler, buf, responseSender) -> this.receiveServer(channel, buf, player));
    }

    /* Internals */

    private ResourceLocation channelFor(IMessage message)
    {
        ResourceLocation channel = this.channelsByClass.get(message.getClass());

        if (channel == null)
        {
            throw new IllegalStateException("Packet " + message.getClass().getName() + " was never registered on dispatcher " + this.modID);
        }

        return channel;
    }

    private FriendlyByteBuf encode(IMessage message)
    {
        FriendlyByteBuf buf = PacketByteBufs.create();

        message.toBytes(buf);

        return buf;
    }

    /** Chunked-inner layout: target Identifier string + the packet's own bytes. */
    private byte[] innerPayload(ResourceLocation channel, FriendlyByteBuf encoded)
    {
        FriendlyByteBuf inner = PacketByteBufs.create();

        inner.writeUtf(channel.toString());
        inner.writeBytes(encoded);

        byte[] payload = new byte[inner.readableBytes()];

        inner.readBytes(payload);

        return payload;
    }

    private static FriendlyByteBuf wrapFrame(byte[] frame)
    {
        FriendlyByteBuf buf = PacketByteBufs.create();

        buf.writeBytes(frame);

        return buf;
    }

    private IMessage createPacket(Registration registration)
    {
        try
        {
            return registration.packetClass().getDeclaredConstructor().newInstance();
        }
        catch (ReflectiveOperationException e)
        {
            LOGGER.error("Dispatcher {}: cannot instantiate packet {} - dropped", this.modID, registration.packetClass().getName(), e);

            return null;
        }
    }

    public static final class Registration
    {
        private final Class<? extends IMessage> packetClass;
        private final String handlerClassName;
        private final Side side;
        private final ResourceLocation channel;
        private AbstractMessageHandler<IMessage> handler;

        private Registration(Class<? extends IMessage> packetClass, String handlerClassName, Side side, ResourceLocation channel)
        {
            this.packetClass = packetClass;
            this.handlerClassName = handlerClassName;
            this.side = side;
            this.channel = channel;
        }

        public Class<? extends IMessage> packetClass()
        {
            return this.packetClass;
        }

        public String handlerClassName()
        {
            return this.handlerClassName;
        }

        public Side side()
        {
            return this.side;
        }

        public ResourceLocation channel()
        {
            return this.channel;
        }

        @SuppressWarnings("unchecked")
        public synchronized AbstractMessageHandler<IMessage> handler()
        {
            if (this.handler == null)
            {
                try
                {
                    this.handler = (AbstractMessageHandler<IMessage>) Class.forName(this.handlerClassName).getDeclaredConstructor().newInstance();
                }
                catch (ReflectiveOperationException e)
                {
                    throw new IllegalStateException("Cannot instantiate message handler " + this.handlerClassName, e);
                }
            }

            return this.handler;
        }
    }
}
