package mchorse.blockbuster.client.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;

import mchorse.blockbuster.Blockbuster;
import mchorse.mclib.commands.McCommandBase;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import java.util.concurrent.CompletableFuture;

public class ItemNBTCommand
{
    private static final String SYNTAX = "{l}{6}/{r}item_nbt {7}<give_command>{r}";

    public static void register()
    {
        NeoForge.EVENT_BUS.addListener(ItemNBTCommand::registerCommands);
    }

    private static void registerCommands(RegisterClientCommandsEvent event)
    {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();

        dispatcher.register(Commands.literal("item_nbt")
            .executes(context ->
            {
                usage(context.getSource());

                return 1;
            })
            .then(Commands.argument("args", StringArgumentType.greedyString())
                .suggests(ItemNBTCommand::suggestBooleans)
                .executes(context ->
                {
                    run(context.getSource(), StringArgumentType.getString(context, "args").split(" "));

                    return 1;
                })));
    }

    private static void usage(CommandSourceStack source)
    {
        MutableComponent message = Component.literal(McCommandBase.processSyntax(SYNTAX));

        message.withStyle(ChatFormatting.WHITE);
        message.append(Component.literal("\n\n"));
        message.append(Component.translatable("blockbuster.commands.item_nbt.help"));

        source.sendSystemMessage(message);
    }

    private static void run(CommandSourceStack source, String[] args)
    {
        LocalPlayer player = Minecraft.getInstance().player;

        if (player == null)
        {
            return;
        }

        ItemStack stack = player.getMainHandItem();

        if (stack.isEmpty())
        {
            source.sendSystemMessage(Blockbuster.l10n.error("commands.item_nbt_empty"));

            return;
        }

        if (!McCommandBase.BOOLEANS.contains(args[0]))
        {
            source.sendSystemMessage(Component.translatable("commands.generic.boolean.invalid", args[0]));

            return;
        }

        boolean command = args[0].equals("true") || args[0].equals("1");

        CompoundTag stackTag = new CompoundTag();
        Tag saved = stack.save(player.registryAccess());

        if (saved instanceof CompoundTag compound)
        {
            stackTag = compound;
        }

        CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
        String nbt = customData != null && !customData.isEmpty() ? customData.copyTag().toString() : null;
        String output = formatOutput(command, stackTag.getString("id"), stack.getCount(), stack.getDamageValue(), nbt);

        Minecraft.getInstance().keyboardHandler.setClipboard(output);
        source.sendSystemMessage(Blockbuster.l10n.success("commands.item_nbt"));
    }

    public static String formatOutput(boolean command, String id, int count, int damage, String nbt)
    {
        if (command)
        {
            String output = "/give @p " + id + " " + count + " " + damage;

            if (nbt != null)
            {
                output += " " + nbt;
            }

            return output;
        }

        return nbt != null ? nbt : "{}";
    }

    private static CompletableFuture<Suggestions> suggestBooleans(CommandContext<CommandSourceStack> context, SuggestionsBuilder builder)
    {
        /* Tab-complete only the first arg (the boolean); the greedy tail keeps
         * the remaining text as one token. */
        String remaining = builder.getRemaining();

        if (!remaining.contains(" "))
        {
            for (String option : McCommandBase.BOOLEANS)
            {
                if (option.regionMatches(true, 0, remaining, 0, remaining.length()))
                {
                    builder.suggest(option);
                }
            }
        }

        return builder.buildFuture();
    }
}
