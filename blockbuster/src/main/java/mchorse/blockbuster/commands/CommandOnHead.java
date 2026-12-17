package mchorse.blockbuster.commands;

import mchorse.mclib.commands.utils.CommandException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

public class CommandOnHead extends BBCommandBase
{
    @Override
    public String getName()
    {
        return "on_head";
    }

    @Override
    public String getUsage(CommandSourceStack sender)
    {
        return "blockbuster.commands.on_head.help";
    }

    @Override
    public String getSyntax()
    {
        return "{l}{6}/{r}on_head{r}";
    }

    @Override
    public int getRequiredPermissionLevel()
    {
        return 2;
    }

    @Override
    public void executeCommand(MinecraftServer server, CommandSourceStack sender, String[] args) throws CommandException
    {
        ServerPlayer player = getCommandSenderAsPlayer(sender);
        ItemStack stack = player.getMainHandItem();

        if (!stack.isEmpty())
        {
            player.setItemSlot(EquipmentSlot.HEAD, stack.copy());
        }
    }
}
