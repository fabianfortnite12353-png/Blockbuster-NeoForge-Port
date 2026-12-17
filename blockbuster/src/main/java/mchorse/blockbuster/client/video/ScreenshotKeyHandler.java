package mchorse.blockbuster.client.video;

import com.mojang.blaze3d.platform.InputConstants;
import mchorse.blockbuster.fabric.ClientTickEvents;
import mchorse.blockbuster.fabric.KeyBindingHelper;
import mchorse.blockbuster.fabric.WorldRenderEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

public class ScreenshotKeyHandler
{
    private KeyMapping screenshot;
    private boolean registered;

    /** Register the binding + tick / render hooks (idempotent). */
    public void register()
    {
        if (this.registered)
        {
            return;
        }

        this.registered = true;

        this.screenshot = this.registerBinding(new KeyMapping(
            "key.blockbuster.screenshot_transparent",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_UNKNOWN,
            "key.blockbuster.category"));

        ClientTickEvents.END_CLIENT_TICK.register(this::onClientTick);

        WorldRenderEvents.LAST.register(context ->
        {
            ScreenshotCapture.captureWorldFrameAt(ShaderPackVideoCompat.Readback.WORLD_RENDER_LAST);
        });
    }

    protected KeyMapping registerBinding(KeyMapping binding)
    {
        return KeyBindingHelper.registerKeyBinding(binding);
    }

    private void onClientTick(Minecraft mc)
    {
        if (this.screenshot == null)
        {
            return;
        }

        while (this.screenshot.consumeClick())
        {
            ScreenshotCapture.requestWorldCapture();
        }
    }
}
