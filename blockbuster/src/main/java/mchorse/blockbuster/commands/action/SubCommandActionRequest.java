package mchorse.blockbuster.commands.action;

import mchorse.blockbuster.CommonProxy;
import mchorse.blockbuster.commands.BBCommandBase;
import mchorse.blockbuster.recording.RecordUtils;
import mchorse.mclib.commands.utils.CommandException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;

public class SubCommandActionRequest extends BBCommandBase
{
    @Override
    public String getName()
    {
        return "request";
    }

    @Override
    public String getUsage(CommandSourceStack sender)
    {
        return "blockbuster.commands.action.request";
    }

    @Override
    public String getSyntax()
    {
        return "{l}{6}/{r}action {8}request{r} {7}<filename>{r}";
    }

    @Override
    public int getRequiredArgs()
    {
        return 1;
    }

    @Override
    public void executeCommand(MinecraftServer server, CommandSourceStack sender, String[] args) throws CommandException
    {
        CommonProxy.scenes.play(args[0], sender.getLevel());
        RecordUtils.sendRecordTo(args[0], getCommandSenderAsPlayer(sender));
    }
}
