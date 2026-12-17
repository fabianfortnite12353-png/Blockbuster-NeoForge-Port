package mchorse.metamorph;

import mchorse.metamorph.api.MorphManager;
import mchorse.metamorph.api.MorphUtils;
import mchorse.metamorph.api.RegisterHandler;
import mchorse.blockbuster.fabric.ServerLifecycleEvents;

public final class MetamorphSettingsWiring
{
    public static RegisterHandler handler;

    private static boolean installed;

    private MetamorphSettingsWiring()
    {}

    public static synchronized void install()
    {
        if (installed)
        {
            return;
        }

        installed = true;

        RegisterHandler registerHandler = new RegisterHandler();

        registerHandler.setupFiles();
        registerHandler.register();

        handler = registerHandler;

        ServerLifecycleEvents.SERVER_STARTING.register(server -> reload());
    }

    public static void reload()
    {
        MorphManager.INSTANCE.setActiveBlacklist(null, MorphUtils.reloadBlacklist());
        MorphManager.INSTANCE.setActiveSettings(MorphUtils.reloadMorphSettings());
        MorphManager.INSTANCE.setActiveMap(MorphUtils.reloadRemapper());
    }

    public static boolean isInstalled()
    {
        return installed;
    }
}
