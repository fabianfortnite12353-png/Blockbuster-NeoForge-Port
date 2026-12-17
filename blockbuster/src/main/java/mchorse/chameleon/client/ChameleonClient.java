package mchorse.chameleon.client;

import mchorse.chameleon.Chameleon;
import mchorse.chameleon.client.gui.ChameleonMorphEditors;
import mchorse.chameleon.client.render.ChameleonMorphRenderer;
import mchorse.chameleon.lib.MolangHelper;
import mchorse.chameleon.mclib.ChameleonConfigButtons;
import mchorse.chameleon.mclib.ChameleonTree;
import mchorse.chameleon.metamorph.ChameleonMorph;
import mchorse.mclib.utils.files.GlobalTree;
import mchorse.metamorph.client.render.MorphRendererRegistry;
import mchorse.blockbuster.fabric.FabricLoader;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import java.io.File;

public class ChameleonClient
{
    private ChameleonClient()
    {}

    public static File configRoot()
    {
        return FabricLoader.getInstance().getConfigDir().resolve("chameleon").toFile();
    }

    public static void init()
    {
        File modelsFile = new File(configRoot(), "models");

        ChameleonModelLoader.install(modelsFile);

        ChameleonPack.INSTANCE = new ChameleonPack(modelsFile);

        if (Chameleon.tree == null)
        {
            Chameleon.tree = new ChameleonTree(modelsFile);

            GlobalTree.TREE.register(Chameleon.tree);
        }

        MolangHelper.context = new ClientContext();

        MorphRendererRegistry.register(ChameleonMorph.class, new ChameleonMorphRenderer());

        ChameleonMorphEditors.register();

        ChameleonConfigButtons.register();
    }

    public static class ClientContext implements MolangHelper.IClientContext
    {
        @Override
        public float partialTick()
        {
            Minecraft mc = Minecraft.getInstance();

            return mc == null ? 0F : mc.getTimer().getGameTimeDeltaPartialTick(false);
        }

        @Override
        public int actorCount(Level world)
        {
            return world instanceof ClientLevel
                ? ((ClientLevel) world).getEntityCount()
                : 0;
        }

        @Override
        public Vec3 cameraPosition()
        {
            Minecraft mc = Minecraft.getInstance();
            Camera camera = mc == null || mc.gameRenderer == null ? null : mc.gameRenderer.getMainCamera();

            return camera == null ? Vec3.ZERO : camera.getPosition();
        }
    }
}
