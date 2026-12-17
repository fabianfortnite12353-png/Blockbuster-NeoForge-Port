package mchorse.blockbuster.network.client;

import mchorse.blockbuster.network.common.structure.PacketStructureList;
import mchorse.blockbuster_pack.BlockbusterFactory;
import mchorse.blockbuster_pack.BlockbusterSection;
import mchorse.blockbuster_pack.morphs.structure.StructureRenderer;
import mchorse.blockbuster_pack.morphs.structure.StructureRenderers;
import mchorse.mclib.network.ClientMessageHandler;
import net.minecraft.client.player.LocalPlayer;

public class ClientHandlerStructureList extends ClientMessageHandler<PacketStructureList>
{
    @Override
    public void run(LocalPlayer player, PacketStructureList message)
    {
        for (String str : message.structures)
        {
            StructureRenderer renderer = StructureRenderers.STRUCTURES.get(str);

            if (renderer == null)
            {
                renderer = new StructureRenderer();
                StructureRenderers.STRUCTURES.put(str, renderer);
            }
        }

        BlockbusterSection section = BlockbusterFactory.section();

        if (section != null)
        {
            section.addStructures(message.structures);
        }
    }
}
