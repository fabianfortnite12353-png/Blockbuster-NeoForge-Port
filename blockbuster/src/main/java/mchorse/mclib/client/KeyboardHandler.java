package mchorse.mclib.client;

import com.mojang.blaze3d.platform.InputConstants;
import mchorse.mclib.McLib;
import mchorse.mclib.client.gui.framework.GuiBase;
import mchorse.mclib.client.gui.framework.elements.utils.GuiInventoryElement;
import mchorse.mclib.client.gui.mclib.GuiDashboard;
import mchorse.mclib.config.gui.ConfigGuiProviders;
import mchorse.mclib.events.RemoveDashboardPanels;
import mchorse.blockbuster.fabric.ClientTickEvents;
import mchorse.blockbuster.fabric.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.lwjgl.glfw.GLFW;

public class KeyboardHandler
{
    public KeyMapping dashboard;

    private int lastGuiScale = -1;

    public void register()
    {
        if (this.dashboard != null)
        {
            return;
        }

        this.dashboard = this.registerBinding(new KeyMapping(
            "key.mclib.dashboard",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_0,
            "key.mclib.category"));

        ClientTickEvents.END_CLIENT_TICK.register(this::clientTick);
    }

    protected KeyMapping registerBinding(KeyMapping binding)
    {
        return KeyBindingHelper.registerKeyBinding(binding);
    }

    private void clientTick(Minecraft client)
    {
        while (this.dashboard.consumeClick())
        {
            GuiDashboard dashboard = GuiDashboard.get();

            client.setScreen(dashboard);

            if (Screen.hasControlDown())
            {
                dashboard.panels.setPanel(dashboard.config);
            }
        }
    }

    public void onScreenChange(Screen screen)
    {
        if (screen instanceof GuiBase)
        {
            if (this.lastGuiScale == -1)
            {
                this.lastGuiScale = this.getGuiScale();

                int scale = McLib.userIntefaceScale.get();

                if (scale > 0)
                {
                    this.setGuiScale(scale);
                }
            }
        }
        else
        {
            if (this.lastGuiScale != -1)
            {
                this.setGuiScale(this.lastGuiScale);
                this.lastGuiScale = -1;
            }

            if (this.isWorldNull())
            {
                GuiDashboard.dashboard = null;
                ConfigGuiProviders.picker = null;
                GuiInventoryElement.container = null;

                McLib.proxy.configs.resetServerValues();
                RemoveDashboardPanels.post(new RemoveDashboardPanels());
            }
        }
    }

    public int getSavedGuiScale()
    {
        return this.lastGuiScale;
    }

    protected boolean isWorldNull()
    {
        Minecraft mc = Minecraft.getInstance();

        return mc == null || mc.level == null;
    }

    protected int getGuiScale()
    {
        Minecraft mc = Minecraft.getInstance();

        if (mc == null || mc.options == null)
        {
            return 0;
        }

        return mc.options.guiScale().get();
    }

    protected void setGuiScale(int scale)
    {
        Minecraft mc = Minecraft.getInstance();

        if (mc == null || mc.options == null)
        {
            return;
        }

        mc.options.guiScale().set(scale);
        mc.resizeDisplay();
    }
}
