package mchorse.mclib.commands.utils;

import java.util.Collections;
import java.util.List;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import mchorse.mclib.McLib;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.selector.EntitySelector;
import net.minecraft.commands.arguments.selector.EntitySelectorParser;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

public final class EntitySelectorUtils
{
    private EntitySelectorUtils()
    {}

    public static EntitySelector parse(String target)
    {
        if (target == null || target.isEmpty())
        {
            McLib.LOGGER.warn("Empty entity target selector");

            return null;
        }

        try
        {
            StringReader reader = new StringReader(target);
            EntitySelector selector = new EntitySelectorParser(reader, true).parse();

            if (reader.canRead())
            {
                McLib.LOGGER.warn("Trailing input in entity target selector: '" + target + "'");

                return null;
            }

            return selector;
        }
        catch (CommandSyntaxException e)
        {
            McLib.LOGGER.warn("Malformed entity target selector: '" + target + "' (" + e.getMessage() + ")");

            return null;
        }
    }

    public static CommandSourceStack selectorSource(CommandSourceStack sender)
    {
        return sender == null ? null : sender.withMaximumPermission(2);
    }

    public static Entity getEntity(CommandSourceStack sender, String target)
    {
        EntitySelector selector = parse(target);

        if (selector == null || sender == null)
        {
            return null;
        }

        try
        {
            return selector.findSingleEntity(selectorSource(sender));
        }
        catch (CommandSyntaxException e)
        {
            return null;
        }
    }

    public static ServerPlayer getPlayer(CommandSourceStack sender, String target)
    {
        EntitySelector selector = parse(target);

        if (selector == null || sender == null)
        {
            return null;
        }

        try
        {
            return selector.findSinglePlayer(selectorSource(sender));
        }
        catch (CommandSyntaxException e)
        {
            return null;
        }
    }

    public static List<? extends Entity> getEntities(CommandSourceStack sender, String target)
    {
        EntitySelector selector = parse(target);

        if (selector == null || sender == null)
        {
            return Collections.emptyList();
        }

        try
        {
            return selector.findEntities(selectorSource(sender));
        }
        catch (CommandSyntaxException e)
        {
            return Collections.emptyList();
        }
    }
}
