package mchorse.blockbuster.client.render;

import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.client.KeyboardHandler;
import mchorse.blockbuster.common.GunProps;
import mchorse.blockbuster.network.Dispatcher;
import mchorse.blockbuster.network.common.guns.PacketZoomCommand;
import mchorse.blockbuster.utils.NBTUtils;
import mchorse.metamorph.api.morphs.AbstractMorph;
import mchorse.blockbuster.fabric.ClientPlayConnectionEvents;
import mchorse.blockbuster.fabric.HudRenderCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;

public class GunMiscRender
{
    /** The held gun's zoom factor this frame (for the FOV mixin); 0 when none. */
    private static float zoomFactor;

    /** The held gun's mouse-zoom factor this frame (for sensitivity). */
    private static float mouseZoom = 0.5F;

    /** Whether a gun is currently held (gates the FOV / sensitivity overrides). */
    private static boolean holdingGun;

    private boolean registered;

    public void register()
    {
        if (this.registered)
        {
            return;
        }

        this.registered = true;

        HudRenderCallback.EVENT.register(this::onHud);
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> GunZoomRamp.reset());
    }

    private void onHud(GuiGraphics context, float tickDelta)
    {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;

        if (player == null)
        {
            holdingGun = false;

            return;
        }

        ItemStack held = player.getMainHandItem();
        GunProps props = held.getItem() == Blockbuster.GUN ? NBTUtils.getGunProps(held) : null;

        holdingGun = props != null;

        if (props != null)
        {
            this.handleZoom(player, tickDelta);

            zoomFactor = props.zoomFactor;
            mouseZoom = props.mouseZoom;

            this.drawCrosshair(props, context);
        }
        else
        {
            zoomFactor = 0;
        }
    }

    private void handleZoom(LocalPlayer player, float partialTick)
    {
        boolean keyDown = KeyboardHandler.zoom != null && KeyboardHandler.zoom.isDown();

        GunZoomRamp.advance(keyDown, partialTick, zoomOn ->
            Dispatcher.sendToServer(new PacketZoomCommand(player.getId(), zoomOn)));
    }

    private void drawCrosshair(GunProps props, GuiGraphics context)
    {
        boolean zooming = KeyboardHandler.zoom != null && KeyboardHandler.zoom.isDown();

        if (props.crosshairMorph == null || (zooming && props.hideCrosshairOnZoom))
        {
            return;
        }

        AbstractMorph morph = props.currentCrosshair.get();

        if (morph == null)
        {
            return;
        }

        int width = context.guiWidth();
        int height = context.guiHeight();

        GunMorphRenderer.drawOnScreen(morph, width / 2, height / 2, 15, 1F);
    }

    /* ------------------------------------------------------------------ *
     * Values read by the FOV / sensitivity mixins                         *
     * ------------------------------------------------------------------ */

    public static Double fovOverride(double baseFov)
    {
        if (isZoomActive())
        {
            return GunZoomRamp.zoomedFov(baseFov, GunZoomRamp.ZOOM_TIME, zoomFactor);
        }

        return null;
    }

    public static Double sensitivityOverride(double baseSensitivity)
    {
        if (isZoomActive())
        {
            return GunZoomRamp.zoomedSensitivity(baseSensitivity, mouseZoom);
        }

        return null;
    }

    private static boolean isZoomActive()
    {
        return holdingGun
            && GunZoomRamp.ZOOM_TIME != 0
            && KeyboardHandler.zoom != null
            && KeyboardHandler.zoom.isDown();
    }

    public static boolean shouldCancelCrosshair(boolean hideCrosshairOnZoom, boolean zoomKeyDown, boolean currentCrosshairPresent)
    {
        return (hideCrosshairOnZoom && zoomKeyDown) || currentCrosshairPresent;
    }

    public static boolean shouldCancelCrosshair()
    {
        Minecraft mc = Minecraft.getInstance();

        if (mc.player == null)
        {
            return false;
        }

        ItemStack held = mc.player.getMainHandItem();

        if (held.getItem() != Blockbuster.GUN)
        {
            return false;
        }

        GunProps props = NBTUtils.getGunProps(held);

        if (props == null)
        {
            return false;
        }

        boolean zooming = KeyboardHandler.zoom != null && KeyboardHandler.zoom.isDown();

        return shouldCancelCrosshair(props.hideCrosshairOnZoom, zooming, !props.currentCrosshair.isEmpty());
    }
}
