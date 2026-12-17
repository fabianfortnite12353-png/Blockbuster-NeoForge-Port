package mchorse.metamorph.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;

import mchorse.metamorph.api.MorphAPI;
import mchorse.metamorph.api.MorphManager;
import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public class CommandAcquireMorph
{
    public static final DynamicCommandExceptionType ACQUIRE_ERROR =
        new DynamicCommandExceptionType(name -> Component.translatable("metamorph.error.acquire", name));

    public String getName()
    {
        return "acquire_morph";
    }

    public int getRequiredPermissionLevel()
    {
        return 3;
    }

    public void register(CommandDispatcher<CommandSourceStack> dispatcher)
    {
        dispatcher.register(Commands.literal(this.getName())
            .requires(source -> source.hasPermission(this.getRequiredPermissionLevel()))
            .then(Commands.argument("target", EntityArgument.player())
                .then(Commands.argument("name", StringArgumentType.word())
                    .executes(context -> this.acquire(context, ""))
                    .then(Commands.argument("nbt", StringArgumentType.greedyString())
                        .executes(context -> this.acquire(context, StringArgumentType.getString(context, "nbt")))))));
    }

    private int acquire(CommandContext<CommandSourceStack> context, String mergedTagArgs) throws CommandSyntaxException
    {
        ServerPlayer player = EntityArgument.getPlayer(context, "target");
        String name = StringArgumentType.getString(context, "name");

        CompoundTag tag = CommandMorph.parseTag(mergedTagArgs);

        tag.putString("Name", name);

        AbstractMorph morph = MorphManager.INSTANCE.morphFromNBT(tag);

        if (!MorphAPI.acquire(player, morph))
        {
            throw ACQUIRE_ERROR.create(name);
        }

        context.getSource().sendSuccess(() -> Component.translatable("metamorph.success.acquire", player.getGameProfile().getName(), name), false);

        return 1;
    }
}
