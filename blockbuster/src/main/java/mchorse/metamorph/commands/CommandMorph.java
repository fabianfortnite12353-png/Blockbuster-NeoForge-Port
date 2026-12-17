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
import net.minecraft.nbt.TagParser;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public class CommandMorph
{
    public static final DynamicCommandExceptionType NBT_ERROR =
        new DynamicCommandExceptionType(message -> Component.translatable("metamorph.error.morph.nbt", message));

    public static final DynamicCommandExceptionType FACTORY_ERROR =
        new DynamicCommandExceptionType(name -> Component.translatable("metamorph.error.morph.factory", name));

    public String getName()
    {
        return "morph";
    }

    public int getRequiredPermissionLevel()
    {
        return 2;
    }

    public void register(CommandDispatcher<CommandSourceStack> dispatcher)
    {
        dispatcher.register(Commands.literal(this.getName())
            .requires(source -> source.hasPermission(this.getRequiredPermissionLevel()))
            .then(Commands.argument("target", EntityArgument.player())
                .executes(this::demorph)
                .then(Commands.argument("name", StringArgumentType.word())
                    .executes(context -> this.morph(context, ""))
                    .then(Commands.argument("nbt", StringArgumentType.greedyString())
                        .executes(context -> this.morph(context, StringArgumentType.getString(context, "nbt")))))));
    }

    private int demorph(CommandContext<CommandSourceStack> context) throws CommandSyntaxException
    {
        ServerPlayer player = EntityArgument.getPlayer(context, "target");

        MorphAPI.demorph(player);

        String name = player.getGameProfile().getName();

        context.getSource().sendSuccess(() -> Component.translatable("metamorph.success.demorph", name), false);

        return 1;
    }

    private int morph(CommandContext<CommandSourceStack> context, String mergedTagArgs) throws CommandSyntaxException
    {
        ServerPlayer player = EntityArgument.getPlayer(context, "target");
        String name = StringArgumentType.getString(context, "name");

        CompoundTag tag = parseTag(mergedTagArgs);

        tag.putString("Name", name);

        AbstractMorph newMorph = MorphManager.INSTANCE.morphFromNBT(tag);

        if (newMorph == null)
        {
            throw FACTORY_ERROR.create(name);
        }

        MorphAPI.morph(player, newMorph, true);

        context.getSource().sendSuccess(() -> Component.translatable("metamorph.success.morph", player.getGameProfile().getName(), name), false);

        return 1;
    }

    static CompoundTag parseTag(String mergedTagArgs) throws CommandSyntaxException
    {
        if (mergedTagArgs.isEmpty())
        {
            return new CompoundTag();
        }

        try
        {
            return TagParser.parseTag(mergedTagArgs);
        }
        catch (Exception e)
        {
            throw NBT_ERROR.create(e.getMessage());
        }
    }
}
