package mchorse.mclib.commands.utils;

public class CommandException extends Exception
{
    private final Object[] objects;

    public CommandException(String message, Object... objects)
    {
        super(message);

        this.objects = objects;
    }

    public Object[] getErrorObjects()
    {
        return this.objects;
    }

    public boolean isVanilla()
    {
        String key = this.getMessage();

        return key.startsWith("commands.") || key.startsWith("permissions.") || key.startsWith("argument.");
    }
}
