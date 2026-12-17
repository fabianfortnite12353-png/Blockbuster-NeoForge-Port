package mchorse.metamorph.network.client.survival;

import mchorse.mclib.network.ClientMessageHandler;
import mchorse.metamorph.api.morphs.AbstractMorph;
import mchorse.metamorph.api.morphs.EntityMorph;
import mchorse.metamorph.capabilities.morphing.IMorphing;
import mchorse.metamorph.capabilities.morphing.Morphing;
import mchorse.metamorph.client.ClientMorphFlow;
import mchorse.metamorph.client.MetamorphHudWiring;
import mchorse.metamorph.network.common.survival.PacketMorphState;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;

public class ClientHandlerMorphState extends ClientMessageHandler<PacketMorphState>
{
    @Override
    public void run(LocalPlayer player, PacketMorphState message)
    {
        IMorphing capability = Morphing.get(player);

        if (capability == null)
        {
            return;
        }

        AbstractMorph morph = capability.getCurrentMorph();

        if (morph instanceof EntityMorph)
        {
            Entity entity = ((EntityMorph) morph).getEntity(player.level());

            if (entity != null)
            {
                entity.setId(message.entityID);
            }
        }

        ClientMorphFlow.applyMorphState(capability, MetamorphHudWiring.HUD, message.hasSquidAir, message.squidAir);
    }
}
