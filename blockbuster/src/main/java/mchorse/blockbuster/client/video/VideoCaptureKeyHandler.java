package mchorse.blockbuster.client.video;

import com.mojang.blaze3d.platform.InputConstants;
import mchorse.aperture.camera.minema.MinemaIntegration;
import mchorse.blockbuster.client.gui.GuiCaptureConfiguration;
import mchorse.mclib.client.gui.utils.ScreenOpener;
import mchorse.blockbuster.fabric.ClientTickEvents;
import mchorse.blockbuster.fabric.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class VideoCaptureKeyHandler
{
    private static final Logger LOGGER = LoggerFactory.getLogger("blockbuster-video");

    private KeyMapping capture;
    private boolean registered;

    /** Register the binding + tick poll (idempotent). */
    public void register()
    {
        if (this.registered)
        {
            return;
        }

        this.registered = true;

        this.capture = this.registerBinding(new KeyMapping(
            "key.blockbuster.capture",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_F4,
            "key.blockbuster.category"));

        ClientTickEvents.END_CLIENT_TICK.register(this::onClientTick);
    }

    protected KeyMapping registerBinding(KeyMapping binding)
    {
        return KeyBindingHelper.registerKeyBinding(binding);
    }

    private void onClientTick(Minecraft mc)
    {
        if (this.capture == null || mc == null)
        {
            return;
        }

        while (this.capture.consumeClick())
        {
            this.handleCaptureKey(mc);
        }
    }

    void handleCaptureKey(Minecraft mc)
    {
        boolean recording = MinemaIntegration.isRecording();

        if (Screen.hasShiftDown() && !recording)
        {
            ScreenOpener.open(new GuiCaptureConfiguration(mc));

            return;
        }

        this.toggleRecording(mc);
    }

    public boolean toggleRecording(Minecraft mc)
    {
        boolean start = !MinemaIntegration.isRecording();

        try
        {
            MinemaIntegration.toggleRecording(start);
        }
        catch (Exception e)
        {
            LOGGER.error("Failed to {} video recording", start ? "start" : "stop", e);

            if (mc != null && mc.player != null)
            {
                mc.player.displayClientMessage(Component.literal(MinemaIntegration.getMessage(e)), false);
            }

            return MinemaIntegration.isRecording();
        }

        boolean active = MinemaIntegration.isRecording();

        /* Minema CaptureNotification: plop on enable (pitch 1) / disable (0.75). */
        if (mc != null)
        {
            float pitch = active ? 1.0F : 0.75F;

            mc.getSoundManager().play(SimpleSoundInstance.forUI(
                SoundEvents.CHICKEN_EGG, pitch));
        }

        return active;
    }
}
