package mchorse.blockbuster.recording.actions;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

public class CommandAction extends Action
{
    /**
     * Command to be executed
     */
    public String command = "";

    public CommandAction()
    {}

    public CommandAction(String command)
    {
        this.command = command;
    }

    @Override
    public void apply(LivingEntity actor)
    {
        if (!this.command.isEmpty())
        {
            MinecraftServer server = actor.getServer();

            if (server != null)
            {
                CommandSourceStack source;

                if (actor instanceof ServerPlayer)
                {
                    source = ((ServerPlayer) actor).createCommandSourceStack().withPermission(4);
                }
                else
                {
                    source = new CommandSourceStack(server, actor.position(), actor.getRotationVector(),
                        actor.level() instanceof ServerLevel world ? world : server.overworld(),
                        4, "CommandAction", Component.literal("CommandAction"), server, actor).withSuppressedOutput();
                }

                server.getCommands().performPrefixedCommand(source, this.command);
            }
        }
    }

    @Override
    public void fromBuf(FriendlyByteBuf buf)
    {
        super.fromBuf(buf);
        this.command = buf.readUtf();
    }

    @Override
    public void toBuf(FriendlyByteBuf buf)
    {
        super.toBuf(buf);
        buf.writeUtf(this.command);
    }

    @Override
    public void fromNBT(CompoundTag tag)
    {
        this.command = tag.getString("Command");
    }

    @Override
    public void toNBT(CompoundTag tag)
    {
        tag.putString("Command", this.command);
    }
}
