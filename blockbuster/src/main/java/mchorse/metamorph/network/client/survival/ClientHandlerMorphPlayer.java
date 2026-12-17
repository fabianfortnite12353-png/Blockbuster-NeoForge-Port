package mchorse.metamorph.network.client.survival;

import mchorse.mclib.network.ClientMessageHandler;
import mchorse.metamorph.capabilities.morphing.IMorphing;
import mchorse.metamorph.capabilities.morphing.Morphing;
import mchorse.metamorph.network.common.survival.PacketMorphPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

public class ClientHandlerMorphPlayer extends ClientMessageHandler<PacketMorphPlayer>
{
    @Override
    public void run(LocalPlayer player, PacketMorphPlayer message)
    {
        Entity entity = player.level().getEntity(message.id);

        if (!(entity instanceof Player))
        {
            return;
        }

        IMorphing capability = Morphing.get((Player) entity);

        if (capability != null)
        {
            capability.setCurrentMorph(message.morph, (Player) entity, true);
        }
    }
}
