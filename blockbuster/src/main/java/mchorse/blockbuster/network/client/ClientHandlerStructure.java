package mchorse.blockbuster.network.client;

import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.network.common.structure.PacketStructure;
import mchorse.blockbuster_pack.morphs.structure.StructureData;
import mchorse.blockbuster_pack.morphs.structure.StructureRenderer;
import mchorse.blockbuster_pack.morphs.structure.StructureRenderers;
import mchorse.mclib.network.ClientMessageHandler;
import net.minecraft.client.player.LocalPlayer;

public class ClientHandlerStructure extends ClientMessageHandler<PacketStructure>
{
    @Override
    public void run(LocalPlayer player, PacketStructure message)
    {
        try
        {
            if (message.tag == null)
            {
                StructureRenderer renderer = StructureRenderers.STRUCTURES.get(message.name);

                if (renderer != null)
                {
                    renderer.delete();
                }

                return;
            }

            StructureData data = StructureData.parse(message.tag);
            StructureRenderer renderer = new StructureRenderer(data);
            StructureRenderer old = StructureRenderers.STRUCTURES.remove(message.name);

            if (old != null)
            {
                old.delete();
            }

            StructureRenderers.STRUCTURES.put(message.name, renderer);
        }
        catch (Exception e)
        {
            Blockbuster.LOGGER.warn("Failed to bake structure \"{}\"", message.name, e);
        }
    }
}
