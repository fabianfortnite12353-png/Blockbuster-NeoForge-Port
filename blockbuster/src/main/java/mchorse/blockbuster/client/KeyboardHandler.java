package mchorse.blockbuster.client;

import com.mojang.blaze3d.platform.InputConstants;
import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.BlockbusterClient;
import mchorse.blockbuster.ClientProxy;
import mchorse.blockbuster.client.gui.GuiGun;
import mchorse.mclib.utils.OpHelper;
import mchorse.blockbuster.fabric.ClientTickEvents;
import mchorse.blockbuster.fabric.KeyBindingHelper;
import mchorse.blockbuster.fabric.ClientPlayConnectionEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

public class KeyboardHandler
{
    private static final int NONE = GLFW.GLFW_KEY_UNKNOWN;

    /* Misc. */
    private KeyMapping plause;
    private KeyMapping record;
    private KeyMapping pause;
    private KeyMapping openGun;

    public static KeyMapping zoom;
    public static KeyMapping gunReload;
    public static KeyMapping gunShoot;

    private boolean registered;

    public void register()
    {
        if (this.registered)
        {
            return;
        }

        this.registered = true;

        this.createBindings();

        ClientTickEvents.END_CLIENT_TICK.register(this::onClientTick);
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> this.onLogout());
    }

    protected void createBindings()
    {
        /* Key categories */
        String category = "key.blockbuster.category";

        /* Misc */
        this.plause = this.create("key.blockbuster.plause_director", GLFW.GLFW_KEY_RIGHT_CONTROL, category);
        this.record = this.create("key.blockbuster.record_director", GLFW.GLFW_KEY_RIGHT_ALT, category);
        this.pause = this.create("key.blockbuster.pause_director", GLFW.GLFW_KEY_RIGHT_SHIFT, category);
        this.openGun = this.create("key.blockbuster.open_gun", GLFW.GLFW_KEY_END, category);
        zoom = this.create("key.blockbuster.zoom", NONE, category);
        gunReload = this.create("key.blockbuster.gun_reload", GLFW.GLFW_KEY_R, category);
        gunShoot = this.createMouse("key.blockbuster.gun_shoot", 0, category);
    }

    private KeyMapping create(String translation, int code, String category)
    {
        return this.registerBinding(new KeyMapping(translation, InputConstants.Type.KEYSYM, code, category));
    }

    private KeyMapping createMouse(String translation, int button, String category)
    {
        return this.registerBinding(new KeyMapping(translation, InputConstants.Type.MOUSE, button, category));
    }

    protected KeyMapping registerBinding(KeyMapping binding)
    {
        return KeyBindingHelper.registerKeyBinding(binding);
    }

    private void onClientTick(Minecraft mc)
    {
        LocalPlayer player = mc.player;

        if (player == null)
        {
            /* Drain the queues so a later join doesn't replay stale presses. */
            this.drain();

            return;
        }

        while (this.plause.consumeClick())
        {
            if (BlockbusterClient.panels.scenePanel != null)
            {
                BlockbusterClient.panels.scenePanel.plause();
            }
        }

        while (this.record.consumeClick())
        {
            if (BlockbusterClient.panels.scenePanel != null)
            {
                BlockbusterClient.panels.scenePanel.record();
            }
        }

        while (this.pause.consumeClick())
        {
            if (BlockbusterClient.panels.scenePanel != null)
            {
                BlockbusterClient.panels.scenePanel.pause();
            }
        }

        while (this.openGun.consumeClick())
        {
            this.tryOpenGun(mc, player);
        }
    }

    /** Discards any queued presses of this handler's four polled bindings. */
    private void drain()
    {
        while (this.plause.consumeClick()) {}
        while (this.record.consumeClick()) {}
        while (this.pause.consumeClick()) {}
        while (this.openGun.consumeClick()) {}
    }

    private void tryOpenGun(Minecraft mc, LocalPlayer player)
    {
        if (!player.getAbilities().instabuild || !OpHelper.isPlayerOp())
        {
            return;
        }

        ItemStack stack = player.getMainHandItem();

        if (canOpenGun(true, true, stack.getItem() == Blockbuster.GUN))
        {
            mc.setScreen(new GuiGun(stack));
        }
    }

    public static boolean canOpenGun(boolean creative, boolean op, boolean holdingGun)
    {
        return creative && op && holdingGun;
    }

    public void onLogout()
    {
        ClientProxy.manager.reset();
        ClientProxy.recordingOverlay.setVisible(false);
        RenderingHandler.resetEmitters();
    }
}
