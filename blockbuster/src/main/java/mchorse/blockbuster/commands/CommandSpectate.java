package mchorse.blockbuster.commands;

import java.util.List;

import mchorse.blockbuster.Blockbuster;
import mchorse.mclib.commands.utils.CommandException;
import mchorse.mclib.commands.utils.EntitySelectorUtils;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.selector.EntitySelector;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.GameType;

public class CommandSpectate extends BBCommandBase
{
    @Override
    public String getName()
    {
        return "spectate";
    }

    @Override
    public String getUsage(CommandSourceStack sender)
    {
        return "blockbuster.commands.spectate.help";
    }

    @Override
    public String getSyntax()
    {
        return "{l}{6}/{r}spectate {8}<player>{r} {7}<entity>{r}";
    }

    @Override
    public int getRequiredArgs()
    {
        return 2;
    }

    @Override
    public void executeCommand(MinecraftServer server, CommandSourceStack sender, String[] args) throws CommandException
    {
        ServerPlayer player = getPlayer(sender, args[0]);

        if (player == null)
        {
            Blockbuster.l10n.error(sender, "commands.no_player", args[0]);

            return;
        }

        List<? extends Entity> entities = getEntities(sender, args[1]);

        if (entities.isEmpty())
        {
            Blockbuster.l10n.error(sender, "commands.no_entity", args[1]);

            return;
        }

        if (!player.isSpectator())
        {
            player.setGameMode(GameType.SPECTATOR);
        }

        for (Entity entity : entities)
        {
            if (entity != player)
            {
                player.setCamera(entity);

                break;
            }
        }
    }

    private static ServerPlayer getPlayer(CommandSourceStack sender, String target)
    {
        return EntitySelectorUtils.getPlayer(sender, target);
    }

    private static List<? extends Entity> getEntities(CommandSourceStack sender, String target)
    {
        return EntitySelectorUtils.getEntities(sender, target);
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, CommandSourceStack sender, String[] args)
    {
        if (args.length == 1)
        {
            return getListOfStringsMatchingLastWord(args, server.getPlayerNames());
        }

        return super.getTabCompletions(server, sender, args);
    }
}
