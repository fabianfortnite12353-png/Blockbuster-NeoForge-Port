package mchorse.blockbuster.commands.action;

import mchorse.blockbuster.CommonProxy;
import mchorse.blockbuster.commands.BBCommandBase;
import mchorse.blockbuster.recording.data.Mode;
import mchorse.mclib.commands.utils.CommandException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

public class SubCommandActionAppend extends BBCommandBase
{
    @Override
    public String getName()
    {
        return "append";
    }

    @Override
    public String getUsage(CommandSourceStack sender)
    {
        return "blockbuster.commands.action.append";
    }

    @Override
    public String getSyntax()
    {
        return "{l}{6}/{r}action {8}append{r} {7}<filename> <offset> [scene]{r}";
    }

    @Override
    public int getRequiredArgs()
    {
        return 2;
    }

    @Override
    public void executeCommand(MinecraftServer server, CommandSourceStack sender, String[] args) throws CommandException
    {
        ServerPlayer player = getCommandSenderAsPlayer(sender);
        int offset = parseInt(args[1], 0);

        if (args.length >= 3)
        {
            Object scene = CommonProxy.scenes.get(args[2], sender.getLevel());

            if (scene != null)
            {
                CommonProxy.scenes.record(args[2], args[0], offset, player);
            }
        }
        else
        {
            CommonProxy.manager.record(args[0], player, Mode.ACTIONS, true, true, offset, null);
        }
    }
}
