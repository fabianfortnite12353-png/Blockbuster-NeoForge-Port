package mchorse.blockbuster.commands.action;

import mchorse.blockbuster.capabilities.recording.Recording;
import mchorse.blockbuster.commands.BBCommandBase;
import mchorse.blockbuster.network.Dispatcher;
import mchorse.blockbuster.network.common.recording.PacketUnloadRecordings;
import mchorse.mclib.commands.utils.CommandException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

public class SubCommandActionClear extends BBCommandBase
{
    @Override
    public String getName()
    {
        return "clear";
    }

    @Override
    public String getUsage(CommandSourceStack sender)
    {
        return "blockbuster.commands.action.clear";
    }

    @Override
    public String getSyntax()
    {
        return "{l}{6}/{r}action {8}clear{r}";
    }

    @Override
    public void executeCommand(MinecraftServer server, CommandSourceStack sender, String[] args) throws CommandException
    {
        ServerPlayer player = getCommandSenderAsPlayer(sender);
        Recording.get(player).removeRecordings();

        Dispatcher.sendTo(new PacketUnloadRecordings(), player);
    }
}
