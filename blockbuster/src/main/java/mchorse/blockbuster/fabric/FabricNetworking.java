package mchorse.blockbuster.fabric;

import io.netty.buffer.Unpooled;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.DirectionalPayloadHandler;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class FabricNetworking
{
    public static final String PROTOCOL = "1";

    static final Map<ResourceLocation, CustomPacketPayload.Type<RawPayload>> TYPES = new ConcurrentHashMap<>();
    static final Map<ResourceLocation, ServerPlayNetworking.PlayChannelHandler> SERVER = new ConcurrentHashMap<>();
    static final Map<ResourceLocation, ClientPlayNetworking.PlayChannelHandler> CLIENT = new ConcurrentHashMap<>();

    private FabricNetworking()
    {}

    public record RawPayload(CustomPacketPayload.Type<RawPayload> type, byte[] data) implements CustomPacketPayload
    {}

    /** Declares a channel so it gets registered with NeoForge (call on both sides, in mod construction). */
    public static void declareChannel(ResourceLocation id)
    {
        type(id);
    }

    static CustomPacketPayload.Type<RawPayload> type(ResourceLocation id)
    {
        return TYPES.computeIfAbsent(id, CustomPacketPayload.Type::new);
    }

    static RawPayload payload(ResourceLocation id, FriendlyByteBuf buf)
    {
        byte[] bytes = new byte[buf.readableBytes()];

        buf.getBytes(buf.readerIndex(), bytes);

        return new RawPayload(type(id), bytes);
    }

    static FriendlyByteBuf buf(RawPayload payload)
    {
        return new FriendlyByteBuf(Unpooled.wrappedBuffer(payload.data()));
    }

    /** Mod-bus listener. */
    public static void register(RegisterPayloadHandlersEvent event)
    {
        PayloadRegistrar registrar = event.registrar(PROTOCOL).optional();

        for (CustomPacketPayload.Type<RawPayload> type : TYPES.values())
        {
            StreamCodec<FriendlyByteBuf, RawPayload> codec = StreamCodec.of(
                (buf, payload) -> buf.writeBytes(payload.data()),
                buf ->
                {
                    byte[] bytes = new byte[buf.readableBytes()];

                    buf.readBytes(bytes);

                    return new RawPayload(type, bytes);
                });

            registrar.playBidirectional(type, codec, new DirectionalPayloadHandler<>(FabricNetworking::onClient, FabricNetworking::onServer));
        }
    }

    private static void onClient(RawPayload payload, IPayloadContext context)
    {
        context.enqueueWork(() ->
        {
            ClientPlayNetworking.PlayChannelHandler handler = CLIENT.get(payload.type().id());

            if (handler != null)
            {
                Minecraft mc = Minecraft.getInstance();

                handler.receive(mc, mc.getConnection(), buf(payload), (channel, buf) -> ClientPlayNetworking.send(channel, buf));
            }
        });
    }

    private static void onServer(RawPayload payload, IPayloadContext context)
    {
        context.enqueueWork(() ->
        {
            ServerPlayNetworking.PlayChannelHandler handler = SERVER.get(payload.type().id());

            if (handler != null && context.player() instanceof ServerPlayer player)
            {
                handler.receive(player.server, player, player.connection, buf(payload),
                    (channel, buf) -> ServerPlayNetworking.send(player, channel, buf));
            }
        });
    }
}
