package mchorse.mclib.commands.utils;

import net.minecraft.network.chat.Component;

public class WrongUsageException extends CommandException
{
    private final Component component;

    public WrongUsageException(Component component)
    {
        super("mclib.commands.wrapper");

        this.component = component;
    }

    public Component getComponent()
    {
        return this.component;
    }
}
