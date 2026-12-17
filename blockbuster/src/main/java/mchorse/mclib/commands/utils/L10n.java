package mchorse.mclib.commands.utils;

import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Player;

public class L10n
{
    public static String ERROR_MARKER = "§4(§cX§4)§r ";
    public static String SUCCESS_MARKER = "§2(§aV§2)§r ";
    public static String INFO_MARKER = "§9(§bi§9)§r ";

    private final String id;

    public L10n(String id)
    {
        this.id = id;
    }

    /**
     * Send a translated message to player
     */
    public void send(Player sender, String key, Object... objects)
    {
        sender.sendSystemMessage(Component.translatable(key, objects));
    }

    /**
     * Send error message to the sender
     */
    public void error(Player sender, String key, Object... objects)
    {
        this.sendWithMarker(sender, ERROR_MARKER, this.id + ".error." + key, objects);
    }

    /**
     * Get error message
     */
    public Component error(String key, Object... objects)
    {
        return this.messageWithMarker(ERROR_MARKER, this.id + ".error." + key, objects);
    }

    /**
     * Send success message to the sender
     */
    public void success(Player sender, String key, Object... objects)
    {
        this.sendWithMarker(sender, SUCCESS_MARKER, this.id + ".success." + key, objects);
    }

    /**
     * Get success message
     */
    public Component success(String key, Object... objects)
    {
        return this.messageWithMarker(SUCCESS_MARKER, this.id + ".success." + key, objects);
    }

    /**
     * Send informing message to the sender
     */
    public void info(Player sender, String key, Object... objects)
    {
        this.sendWithMarker(sender, INFO_MARKER, this.id + ".info." + key, objects);
    }

    /**
     * Get informing message
     */
    public Component info(String key, Object... objects)
    {
        return this.messageWithMarker(INFO_MARKER, this.id + ".info." + key, objects);
    }

    public void send(CommandSourceStack sender, String key, Object... objects)
    {
        Component message = Component.translatable(key, objects);

        sender.sendSuccess(() -> message, false);
    }

    public void error(CommandSourceStack sender, String key, Object... objects)
    {
        this.sendWithMarker(sender, ERROR_MARKER, this.id + ".error." + key, objects);
    }

    public void success(CommandSourceStack sender, String key, Object... objects)
    {
        this.sendWithMarker(sender, SUCCESS_MARKER, this.id + ".success." + key, objects);
    }

    public void info(CommandSourceStack sender, String key, Object... objects)
    {
        this.sendWithMarker(sender, INFO_MARKER, this.id + ".info." + key, objects);
    }

    public void sendWithMarker(CommandSourceStack sender, String marker, String key, Object... objects)
    {
        Component message = this.messageWithMarker(marker, key, objects);

        sender.sendSuccess(() -> message, false);
    }

    /**
     * Send a message with given marker
     */
    public void sendWithMarker(Player sender, String marker, String key, Object... objects)
    {
        sender.sendSystemMessage(this.messageWithMarker(marker, key, objects));
    }

    public Component messageWithMarker(String marker, String key, Object... objects)
    {
        MutableComponent message = Component.literal(marker);
        MutableComponent string = Component.translatable(key, objects);

        string.withStyle(ChatFormatting.GRAY);

        return message.append(string);
    }
}
