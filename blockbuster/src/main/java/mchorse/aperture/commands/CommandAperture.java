package mchorse.aperture.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import mchorse.aperture.camera.CameraAPI;
import mchorse.mclib.utils.OpHelper;
import mchorse.mclib.utils.resources.RLUtils;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.server.level.ServerPlayer;

public class CommandAperture
{
    public static final SuggestionProvider<CommandSourceStack> PROFILE_SUGGESTIONS =
        (context, builder) -> SharedSuggestionProvider.suggest(CameraAPI.getServerProfiles(), builder);

    public String getName()
    {
        return "aperture";
    }

    public int getRequiredPermissionLevel()
    {
        return OpHelper.VANILLA_OP_LEVEL;
    }

    public void register(CommandDispatcher<CommandSourceStack> dispatcher)
    {
        dispatcher.register(Commands.literal(this.getName())
            .requires(source -> source.hasPermission(this.getRequiredPermissionLevel()))
            .then(Commands.literal("play")
                .then(Commands.argument("profile", StringArgumentType.string())
                    .suggests(PROFILE_SUGGESTIONS)
                    .executes(this::playSelf)
                    .then(Commands.argument("player", EntityArgument.player())
                        .executes(this::playOther)))));
    }

    private int playSelf(CommandContext<CommandSourceStack> context) throws CommandSyntaxException
    {
        ServerPlayer player = context.getSource().getPlayerOrException();

        CameraAPI.playCameraProfile(player, RLUtils.create(StringArgumentType.getString(context, "profile")));

        return 1;
    }

    private int playOther(CommandContext<CommandSourceStack> context) throws CommandSyntaxException
    {
        ServerPlayer player = EntityArgument.getPlayer(context, "player");

        CameraAPI.playCameraProfile(player, RLUtils.create(StringArgumentType.getString(context, "profile")));

        return 1;
    }
}
