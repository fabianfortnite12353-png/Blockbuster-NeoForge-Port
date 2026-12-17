package mchorse.blockbuster.fabric;

import net.minecraft.client.gui.GuiGraphics;

@FunctionalInterface
public interface HudRenderCallback
{
    Event<HudRenderCallback> EVENT = EventFactory.voidEvent(HudRenderCallback.class);

    void onHudRender(GuiGraphics drawContext, float tickDelta);
}
