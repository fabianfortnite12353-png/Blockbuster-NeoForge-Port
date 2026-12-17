package mchorse.blockbuster.commands.action;

import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.CommonProxy;
import mchorse.blockbuster.commands.BBCommandBase;
import mchorse.mclib.commands.utils.CommandException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

public class SubCommandActionCancel extends BBCommandBase
{
    @Override
    public String getName()
    {
        return "cancel";
    }

    @Override
    public String getUsage(CommandSourceStack sender)
    {
        return "blockbuster.commands.action.cancel";
    }

    @Override
    public String getSyntax()
    {
        return "{l}{6}/{r}action {8}cancel{r}";
    }

    @Override
    public void executeCommand(MinecraftServer server, CommandSourceStack sender, String[] args) throws CommandException
    {
        ServerPlayer player = getCommandSenderAsPlayer(sender);

        if (CommonProxy.manager.cancel(player))
        {
            Blockbuster.l10n.info(sender, "action.cancel");
        }
    }
}
