package mchorse.blockbuster.fabric;

import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.server.level.ServerPlayer;

public final class ServerMessageEvents
{
    public static final Event<ChatMessage> CHAT_MESSAGE = EventFactory.voidEvent(ChatMessage.class);

    @FunctionalInterface
    public interface ChatMessage
    {
        void onChatMessage(PlayerChatMessage message, ServerPlayer sender, ChatType.Bound params);
    }
}
