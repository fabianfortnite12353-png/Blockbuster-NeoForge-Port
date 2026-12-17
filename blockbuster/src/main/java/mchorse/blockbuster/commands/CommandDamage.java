package mchorse.blockbuster.commands;

import mchorse.mclib.commands.utils.CommandException;
import mchorse.mclib.commands.utils.EntitySelectorUtils;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.selector.EntitySelector;
import net.minecraft.commands.arguments.selector.EntitySelectorParser;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public class CommandDamage extends BBCommandBase
{
    @Override
    public String getName()
    {
        return "damage";
    }

    @Override
    public String getUsage(CommandSourceStack sender)
    {
        return "blockbuster.commands.damage.help";
    }

    @Override
    public String getSyntax()
    {
        return "{l}{6}/{r}damage {7}<entity> <amount>{r}";
    }

    @Override
    public int getRequiredPermissionLevel()
    {
        return 2;
    }

    @Override
    public int getRequiredArgs()
    {
        return 2;
    }

    @Override
    public void executeCommand(MinecraftServer server, CommandSourceStack sender, String[] args) throws CommandException
    {
        float damage = (float) parseDouble(args[1]);
        Entity entity = getEntity(sender, args[0]);

        if (damage < 0 && entity instanceof LivingEntity)
        {
            LivingEntity target = (LivingEntity) entity;

            target.setHealth(target.getHealth() + Math.abs(damage));
        }
        else if (damage > 0)
        {
            entity.hurt(entity.damageSources().fellOutOfWorld(), damage);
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
