package mchorse.metamorph.commands;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;

import mchorse.mclib.network.IMessage;
import mchorse.metamorph.api.MorphManager;
import mchorse.metamorph.api.MorphSettings;
import mchorse.metamorph.api.MorphUtils;
import mchorse.metamorph.network.Dispatcher;
import mchorse.metamorph.network.common.PacketBlacklist;
import mchorse.metamorph.network.common.PacketSettings;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.world.level.Level;

public class CommandMetamorph
{
    public String getName()
    {
        return "metamorph";
    }

    public int getRequiredPermissionLevel()
    {
        return 3;
    }

    public void register(CommandDispatcher<CommandSourceStack> dispatcher)
    {
        dispatcher.register(Commands.literal(this.getName())
            .requires(source -> source.hasPermission(this.getRequiredPermissionLevel()))
            .then(Commands.literal("reload")
                .then(Commands.argument("type", StringArgumentType.word())
                    .suggests((context, builder) -> SharedSuggestionProvider.suggest(List.of("blacklist", "morphs", "remapper"), builder))
                    .executes(this::reload))));
    }

    public Consumer<IMessage> broadcaster = Dispatcher::sendToAll;

    private int reload(CommandContext<CommandSourceStack> context)
    {
        CommandSourceStack source = context.getSource();

        this.reload(source.getLevel(), StringArgumentType.getString(context, "type"));

        return 1;
    }

    public void reload(Level world, String type)
    {
        if (type.equals("blacklist"))
        {
            Set<String> blacklist = MorphUtils.reloadBlacklist();

            MorphManager.INSTANCE.setActiveBlacklist(world, blacklist);
            this.broadcastPacket(new PacketBlacklist(blacklist));
        }
        else if (type.equals("morphs"))
        {
            Map<String, MorphSettings> settings = MorphUtils.reloadMorphSettings();

            MorphManager.INSTANCE.setActiveSettings(settings);
            this.broadcastPacket(new PacketSettings(settings));
        }
        else if (type.equals("remapper"))
        {
            Map<String, String> map = MorphUtils.reloadRemapper();

            MorphManager.INSTANCE.setActiveMap(map);
        }
    }

    private void broadcastPacket(IMessage packet)
    {
        this.broadcaster.accept(packet);
    }
}
