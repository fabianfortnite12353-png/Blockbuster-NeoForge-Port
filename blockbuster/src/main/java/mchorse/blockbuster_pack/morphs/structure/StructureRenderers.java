package mchorse.blockbuster_pack.morphs.structure;

import java.util.HashMap;
import java.util.Map;

import mchorse.blockbuster.api.StructureReloader;
import mchorse.blockbuster.network.Dispatcher;
import mchorse.blockbuster.network.common.structure.PacketStructureRequest;
import mchorse.blockbuster_pack.morphs.StructureMorph;
import mchorse.blockbuster.fabric.EnvType;
import mchorse.blockbuster.fabric.Environment;

@Environment(EnvType.CLIENT)
public class StructureRenderers implements StructureMorph.IStructureClient
{
    /** Baked structure renderers keyed by structure name. */
    public static final Map<String, StructureRenderer> STRUCTURES = new HashMap<String, StructureRenderer>();

    private static boolean installed;

    public static void install()
    {
        if (installed)
        {
            return;
        }

        installed = true;

        StructureRenderers instance = new StructureRenderers();

        StructureMorph.client = instance;
        StructureReloader.register(instance::reloadStructures);
    }

    @Override
    public void request()
    {
        if (STRUCTURES.isEmpty())
        {
            Dispatcher.sendToServer(new PacketStructureRequest());
        }
    }

    @Override
    public void reloadStructures()
    {
        this.cleanUp();
        this.request();
    }

    @Override
    public void cleanUp()
    {
        for (StructureRenderer renderer : STRUCTURES.values())
        {
            renderer.delete();
        }

        STRUCTURES.clear();
    }

    public static StructureRenderer ensureLoaded(StructureMorph morph)
    {
        StructureRenderer renderer = STRUCTURES.get(morph.structure);

        if (renderer == null)
        {
            return null;
        }

        if (renderer.status != StructureStatus.LOADED)
        {
            if (renderer.status == StructureStatus.UNLOADED)
            {
                renderer.status = StructureStatus.LOADING;
                Dispatcher.sendToServer(new PacketStructureRequest(morph.structure));
            }

            return null;
        }

        return renderer;
    }
}
