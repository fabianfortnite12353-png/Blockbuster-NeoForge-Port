package mchorse.blockbuster.commands;

import mchorse.mclib.commands.utils.CommandException;
import mchorse.mclib.commands.utils.EntitySelectorUtils;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.selector.EntitySelector;
import net.minecraft.commands.arguments.selector.EntitySelectorParser;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.Entity;

public class CommandMount extends BBCommandBase
{
    @Override
    public String getName()
    {
        return "mount";
    }

    @Override
    public String getUsage(CommandSourceStack sender)
    {
        return "blockbuster.commands.mount.help";
    }

    @Override
    public String getSyntax()
    {
        return "{l}{6}/{r}mount {8}<target>{r} {7}[destination]{r}";
    }

    @Override
    public int getRequiredArgs()
    {
        return 1;
    }

    @Override
    public void executeCommand(MinecraftServer server, CommandSourceStack sender, String[] args) throws CommandException
    {
        Entity target = getEntity(sender, args[0]);

        if (args.length > 1)
        {
            target.startRiding(getEntity(sender, args[1]));
        }
        else
        {
            target.stopRiding();
        }
    }

    private static Entity getEntity(CommandSourceStack sender, String target) throws CommandException
    {
        Entity entity = EntitySelectorUtils.getEntity(sender, target);

        if (entity == null)
        {
            throw new CommandException("argument.entity.notfound.entity");
        }

        return entity;
    }
}
