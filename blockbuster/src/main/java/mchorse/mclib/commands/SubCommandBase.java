package mchorse.mclib.commands;

import mchorse.mclib.commands.utils.CommandException;
import mchorse.mclib.commands.utils.WrongUsageException;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public abstract class SubCommandBase extends McCommandBase
{
    /**
     * Sub-commands list, add your sub commands in this list.
     */
    protected Map<String, McCommandBase> subcommands = new LinkedHashMap<String, McCommandBase>();

    /**
     * Drop only the first argument
     */
    public static String[] dropFirstArgument(String[] input)
    {
        return dropFirstArguments(input, 1);
    }

    /**
     * Totally not copied from CommandHandler.
     */
    public static String[] dropFirstArguments(String[] input, int amount)
    {
        String[] astring = new String[input.length - amount];
        System.arraycopy(input, amount, astring, 0, input.length - amount);

        return astring;
    }

    /**
     * Add a sub-command to the sub-commands map
     */
    protected void add(McCommandBase subcommand)
    {
        this.subcommands.put(subcommand.getName(), subcommand);
    }

    @Override
    public String getSyntax()
    {
        return "";
    }

    @Override
    public Component getUsageMessage(CommandSourceStack sender)
    {
        MutableComponent message = Component.translatable(this.getUsage(sender));

        message.withStyle(ChatFormatting.WHITE);
        message.append(Component.literal("\n\n"));

        int i = 0;
        int c = this.subcommands.size();

        for (McCommandBase command : this.subcommands.values())
        {
            String extra = i == c - 1 ? "" : "\n";

            message.append(Component.literal(command.getProcessedSyntax() + extra));

            i += 1;
        }

        return message;
    }

    @Override
    public void execute(MinecraftServer server, CommandSourceStack sender, String[] args) throws CommandException
    {
        if (args.length < 1)
        {
            throw new WrongUsageException(this.getUsageMessage(sender));
        }

        McCommandBase command = this.subcommands.get(args[0]);

        if (command != null)
        {
            if (args.length >= 2 && args[1].equals("-h"))
            {
                throw new WrongUsageException(command.getUsageMessage(sender));
            }

            command.execute(server, sender, dropFirstArgument(args));
        }
        else
        {
            throw new WrongUsageException(this.getUsageMessage(sender));
        }
    }

    @Override
    public void executeCommand(MinecraftServer server, CommandSourceStack sender, String[] args) throws CommandException
    {}

    /**
     * Get completions for this command or its sub-commands.
     */
    @Override
    public List<String> getTabCompletions(MinecraftServer server, CommandSourceStack sender, String[] args)
    {
        if (args.length == 0)
        {
            return Collections.emptyList();
        }

        Collection<McCommandBase> commands = this.subcommands.values();

        if (args.length == 1)
        {
            List<String> options = new ArrayList<String>();

            for (McCommandBase command : commands)
            {
                options.add(command.getName());
            }

            return getListOfStringsMatchingLastWord(args, options);
        }

        McCommandBase command = this.subcommands.get(args[0]);

        if (command != null)
        {
            return command.getTabCompletions(server, sender, dropFirstArgument(args));
        }

        return Collections.emptyList();
    }
}
