package mchorse.metamorph.client;

import mchorse.metamorph.api.morphs.AbstractMorph;
import mchorse.metamorph.capabilities.morphing.IMorphing;
import mchorse.metamorph.client.gui.overlays.GuiHud;
import mchorse.metamorph.client.gui.overlays.GuiOverlay;

public final class ClientMorphFlow
{
    private ClientMorphFlow()
    {}

    public static void acquire(IMorphing morphing, GuiOverlay overlay, AbstractMorph morph)
    {
        if (morphing != null)
        {
            morphing.acquireMorph(morph);
        }

        if (overlay != null)
        {
            overlay.add(morph);
        }
    }

    public static void applyMorphState(IMorphing morphing, GuiHud hud, boolean hasSquidAir, int squidAir)
    {
        if (morphing != null)
        {
            morphing.setHasSquidAir(hasSquidAir);
            morphing.setSquidAir(squidAir);
        }

        if (hud != null)
        {
            hud.renderSquidAir = hasSquidAir;
            hud.squidAir = squidAir;
        }
    }
}
