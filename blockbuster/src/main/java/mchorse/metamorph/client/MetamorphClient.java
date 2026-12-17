package mchorse.metamorph.client;

import mchorse.mclib.utils.OpHelper;
import mchorse.metamorph.Metamorph;
import mchorse.metamorph.client.gui.survival.GuiSurvivalScreen;
import mchorse.metamorph.client.render.EntityMorphBodyPartPass;
import mchorse.metamorph.client.render.MorphRenderPipeline;
import mchorse.blockbuster.fabric.ClientTickEvents;
import mchorse.blockbuster.fabric.FabricLoader;
import net.minecraft.client.Minecraft;
import java.io.File;

public final class MetamorphClient
{
    private static GuiSurvivalScreen survivalScreen;

    private MetamorphClient()
    {}

    public static void init()
    {
        EntityModelHandler.INSTANCE = new EntityModelHandler();
        EntityModelHandler.INSTANCE.loadSelectors(selectorsFile());

        ClientTickEvents.END_CLIENT_TICK.register(client ->
        {
            if (client.level == null || client.isPaused())
            {
                return;
            }

            EntityModelHandler.INSTANCE.updateEntities(client.level.entitiesForRendering());
        });

        KeyboardHandler.HANDLER.register();

        MorphRenderPipeline.install();

        MetamorphCreativeWiring.install();

        MetamorphHudWiring.install();

        EntityMorphBodyPartPass.install();

        NetworkHandler.register();
    }

    public static GuiSurvivalScreen getSurvivalScreen(Minecraft mc)
    {
        if (survivalScreen == null)
        {
            survivalScreen = new GuiSurvivalScreen(mc);
        }

        return survivalScreen;
    }

    public static File selectorsFile()
    {
        File config = FabricLoader.getInstance().getConfigDir().toFile();

        return new File(new File(config, "metamorph"), "selectors.json");
    }

    public static boolean canEditSelectors()
    {
        return Metamorph.opEntitySelector.get() && OpHelper.isPlayerOp();
    }
}
