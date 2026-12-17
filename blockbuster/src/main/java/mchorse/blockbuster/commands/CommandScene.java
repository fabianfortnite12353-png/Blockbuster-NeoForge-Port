package mchorse.blockbuster.commands;

import java.util.List;

import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.CommonProxy;
import mchorse.blockbuster.recording.scene.Scene;
import mchorse.mclib.commands.utils.CommandException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;

public class CommandScene extends BBCommandBase
{
    @Override
    public String getName()
    {
        return "scene";
    }

    @Override
    public String getUsage(CommandSourceStack sender)
    {
        return "blockbuster.commands.scene";
    }

    @Override
    public String getSyntax()
    {
        return "{l}{6}/{r}scene {8}<play|toggle|stop|loop>{r} {7}<name> [flag]{r}";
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
        String action = args[0];
        String name = args[1];
        Scene scene = CommonProxy.scenes.get(name, sender.getLevel());

        if (scene == null)
        {
            Blockbuster.l10n.error(sender, "scene.no_scene", name);

            return;
        }

        String play = "scene.play";
        String stop = "scene.stop";

        if (action.equals("play"))
        {
            if (scene.playing)
            {
                Blockbuster.l10n.error(sender, "scene.playing", name);

                return;
            }

            scene.startPlayback(0);
            Blockbuster.l10n.success(sender, play, name);
        }
        else if (action.equals("stop"))
        {
            if (!scene.playing)
            {
                Blockbuster.l10n.error(sender, "scene.stopped", name);

                return;
            }

            scene.stopPlayback(true);
            Blockbuster.l10n.success(sender, stop, name);
        }
        else if (action.equals("loop") && args.length > 2)
        {
            scene.loops = parseBoolean(args[2]);

            try
            {
                CommonProxy.scenes.save(scene.getId(), scene);

                Blockbuster.l10n.info(sender, "scene." + (scene.loops ? "looped" : "unlooped"));
            }
            catch (Exception e)
            {}
        }
        else if (action.equals("toggle"))
        {
            boolean isPlaying = scene.togglePlayback();

            Blockbuster.l10n.success(sender, isPlaying ? play : stop, name);
        }
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, CommandSourceStack sender, String[] args)
    {
        if (args.length == 1)
        {
            return getListOfStringsMatchingLastWord(args, "play", "stop", "toggle", "loop");
        }

        return super.getTabCompletions(server, sender, args);
    }
}
