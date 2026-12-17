package mchorse.metamorph.client;

import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.metamorph.capabilities.morphing.IMorphing;
import mchorse.metamorph.capabilities.morphing.Morphing;
import mchorse.metamorph.client.gui.overlays.GuiHud;
import mchorse.metamorph.client.gui.overlays.GuiOverlay;
import mchorse.blockbuster.fabric.HudRenderCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.world.entity.player.Player;
import mchorse.blockbuster.fabric.ClientTickEvents;

public final class MetamorphHudWiring
{
    public static final GuiOverlay OVERLAY = new GuiOverlay();

    public static final GuiHud HUD = new GuiHud();

    public static final String ACQUIRED_KEY = "metamorph.gui.acquired";

    private static boolean installed;

    private MetamorphHudWiring()
    {}

    public static void install()
    {
        if (installed)
        {
            return;
        }

        installed = true;

        HudRenderCallback.EVENT.register((context, tickDelta) ->
        {
            Minecraft mc = Minecraft.getInstance();

            if (mc != null && mc.getWindow() != null)
            {
                renderOverlay(context, mc.getWindow().getGuiScaledWidth(), mc.getWindow().getGuiScaledHeight());
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(MetamorphHudWiring::onClientTick);
    }

    public static boolean isInstalled()
    {
        return installed;
    }

    static void onClientTick(Minecraft client)
    {
        if (client != null && client.isPaused())
        {
            return;
        }

        mirrorSquidAir(client == null ? null : client.player);
    }

    public static int renderOverlay(GuiGraphics context, int width, int height)
    {
        if (OVERLAY.morphs.isEmpty())
        {
            return 0;
        }

        Minecraft mc = Minecraft.getInstance();
        Player player = mc == null ? null : mc.player;
        Font font = mc == null ? null : mc.font;

        GuiDraw.bindDrawContext(context);

        String string = I18n.get(ACQUIRED_KEY);
        int painted = 0;

        for (GuiOverlay.AcquiredMorph morph : OVERLAY.morphs)
        {
            int alpha = OVERLAY.alpha(morph.timer);
            int y = OVERLAY.y(morph.timer, height);
            int color = OVERLAY.color(morph.timer);

            MorphRenderUtils.renderOnScreen(morph.morph, player, 15, y, 15, (float) alpha / 255F);
            GuiDraw.drawString(font, string, 30, y - 7, color);

            painted++;
        }

        OVERLAY.tick();

        return painted;
    }

    public static void mirrorSquidAir(Player player)
    {
        mirrorSquidAir(player == null ? null : Morphing.get(player));
    }

    public static void mirrorSquidAir(IMorphing capability)
    {
        boolean hasSquidAir = false;
        int squidAir = GuiHud.MAX_AIR;

        if (capability != null)
        {
            hasSquidAir = capability.getHasSquidAir();
            squidAir = capability.getSquidAir();
        }

        HUD.renderSquidAir = hasSquidAir;
        HUD.squidAir = squidAir;
    }

    /* ================= InGameHud mixin seams ================= */

    public static int airBarValue(int vanillaAir)
    {
        return HUD.renderSquidAir ? HUD.squidAir : vanillaAir;
    }

    public static boolean airBarSubmerged(boolean vanillaSubmerged)
    {
        return HUD.renderSquidAir ? false : vanillaSubmerged;
    }
}
