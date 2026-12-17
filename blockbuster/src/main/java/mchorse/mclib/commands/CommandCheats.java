package mchorse.mclib.commands;

import mchorse.blockbuster.mixin.LevelPropertiesAccessor;
import mchorse.mclib.McLib;
import mchorse.mclib.commands.utils.CommandException;
import mchorse.mclib.commands.utils.L10n;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.storage.WorldData;
import java.util.List;

public class CommandCheats extends McCommandBase
{
    @Override
    public L10n getL10n()
    {
        return McLib.l10n;
    }

    @Override
    public String getName()
    {
        return "cheats";
    }

    @Override
    public String getUsage(CommandSourceStack sender)
    {
        return "mclib.commands.cheats";
    }

    @Override
    public String getSyntax()
    {
        return "{l}{6}/{r}cheats {7}<enabled:true|false>{r}";
    }

    @Override
    public int getRequiredPermissionLevel()
    {
        return 0;
    }

    @Override
    public int getRequiredArgs()
    {
        return 1;
    }

    @Override
    public void executeCommand(MinecraftServer server, CommandSourceStack sender, String[] args) throws CommandException
    {
        this.setAllowCommands(server, parseBoolean(args[0]));

        this.saveAllWorlds(server);
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, CommandSourceStack sender, String[] args)
    {
        if (args.length == 1)
        {
            return getListOfStringsMatchingLastWord(args, McCommandBase.BOOLEANS);
        }

        return super.getTabCompletions(server, sender, args);
    }

    protected void setAllowCommands(MinecraftServer server, boolean enabled)
    {
        WorldData properties = server == null ? null : server.getWorldData();

        if (properties instanceof LevelPropertiesAccessor accessor)
        {
            accessor.mclib$setLevelInfo(withCommandsAllowed(properties.getLevelSettings(), enabled));
        }
    }

    protected void saveAllWorlds(MinecraftServer server)
    {
        if (server != null)
        {
            server.saveEverything(false, true, false);
        }
    }

    public static LevelSettings withCommandsAllowed(LevelSettings info, boolean enabled)
    {
        return new LevelSettings(
            info.levelName(),
            info.gameType(),
            info.hardcore(),
            info.difficulty(),
            enabled,
            info.gameRules(),
            info.getDataConfiguration());
    }
}
