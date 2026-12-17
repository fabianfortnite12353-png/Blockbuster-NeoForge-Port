package mchorse.metamorph.client;

import mchorse.metamorph.api.MorphManager;
import mchorse.metamorph.api.creative.CreativeMorphNetwork;
import mchorse.metamorph.api.morphs.AbstractMorph;
import mchorse.metamorph.network.Dispatcher;
import mchorse.metamorph.network.common.survival.PacketAction;
import mchorse.metamorph.capabilities.morphing.IMorphing;
import mchorse.metamorph.capabilities.morphing.Morphing;
import com.mojang.blaze3d.platform.InputConstants;
import mchorse.mclib.utils.KeyCodes;
import mchorse.mclib.utils.Keys;
import mchorse.metamorph.client.gui.creative.GuiCreativeScreen;
import mchorse.metamorph.client.gui.creative.GuiSelectorsScreen;
import mchorse.blockbuster.fabric.ClientTickEvents;
import mchorse.blockbuster.fabric.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import org.lwjgl.glfw.GLFW;

public class KeyboardHandler
{
    public static final KeyboardHandler HANDLER = new KeyboardHandler();

    /* Action + menu keys */
    private KeyMapping keyAction;
    private KeyMapping keyCreativeMenu;
    private KeyMapping keySelectorMenu;
    private KeyMapping keySurvivalMenu;

    /* Morph related keys */
    public KeyMapping keyDemorph;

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
    }

    protected void createBindings()
    {
        String category = "key.metamorph";

        this.keyAction = this.create("key.metamorph.action", GLFW.GLFW_KEY_V, category);
        this.keyCreativeMenu = this.create("key.metamorph.creative_menu", GLFW.GLFW_KEY_B, category);
        this.keySelectorMenu = this.create("key.metamorph.selector_menu", GLFW.GLFW_KEY_MINUS, category);
        this.keySurvivalMenu = this.create("key.metamorph.survival_menu", GLFW.GLFW_KEY_X, category);

        this.keyDemorph = this.create("key.metamorph.demorph", GLFW.GLFW_KEY_PERIOD, category);
    }

    private KeyMapping create(String translation, int code, String category)
    {
        return this.registerBinding(new KeyMapping(translation, InputConstants.Type.KEYSYM, code, category));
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
            return;
        }

        IMorphing morphing = Morphing.get(player);
        boolean spectator = player.isSpectator();

        /* Creative morphs menu (OP / creative gated) */
        while (this.keyCreativeMenu.consumeClick())
        {
            if (CreativeMorphNetwork.INSTANCE.canUse(player))
            {
                this.setScreen(mc, new GuiCreativeScreen(mc));
            }
        }

        /* Entity selector menu */
        while (this.keySelectorMenu.consumeClick())
        {
            if (canEditSelectors())
            {
                this.setScreen(mc, new GuiSelectorsScreen(mc));
            }
        }

        while (this.keyAction.consumeClick())
        {
            if (!spectator)
            {
                Dispatcher.sendToServer(new PacketAction());

                if (morphing != null && morphing.isMorphed())
                {
                    AbstractMorph morph = morphing.getCurrentMorph();

                    if (morph != null)
                    {
                        morph.action(player);
                    }
                }
            }
        }

        /* Survival morphs menu */
        while (this.keySurvivalMenu.consumeClick())
        {
            if (!spectator)
            {
                this.setScreen(mc, MetamorphClient.getSurvivalScreen(mc).open());
            }
        }

        while (this.keyDemorph.consumeClick())
        {
            if (!spectator && morphing != null && morphing.isMorphed())
            {
                CreativeMorphNetwork.INSTANCE.selectMorph(-1);
            }
        }
    }

    public int demorphLegacyKeyCode()
    {
        if (this.keyDemorph == null || this.keyDemorph.isUnbound())
        {
            return Keys.KEY_NONE;
        }

        InputConstants.Key bound = KeyBindingHelper.getBoundKeyOf(this.keyDemorph);

        if (bound == null || bound.getType() != InputConstants.Type.KEYSYM)
        {
            return Keys.KEY_NONE;
        }

        return KeyCodes.glfwToLwjgl2(bound.getValue());
    }

    public void onRawKey(int glfwKey, int scancode)
    {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;

        if (player == null || mc.screen != null)
        {
            return;
        }

        if (this.isBoundKey(glfwKey))
        {
            return;
        }

        dispatchGlobalKey(player, glfwKey, '\0');
    }

    private boolean isBoundKey(int glfwKey)
    {
        return matches(this.keyAction, glfwKey)
            || matches(this.keyCreativeMenu, glfwKey)
            || matches(this.keySelectorMenu, glfwKey)
            || matches(this.keySurvivalMenu, glfwKey)
            || matches(this.keyDemorph, glfwKey);
    }

    private static boolean matches(KeyMapping binding, int glfwKey)
    {
        return binding != null && !binding.isUnbound() && binding.matches(glfwKey, 0);
    }

    /* ------------------------------------------------------------------ */
    /* ------------------------------------------------------------------ */

    public static boolean dispatchGlobalKey(Player player, int glfwKey, char typedChar)
    {
        int key = legacyKeyCode(glfwKey, typedChar);

        if (key == Keys.KEY_NONE)
        {
            return false;
        }

        return MorphManager.INSTANCE.list.keyTyped(player, key);
    }

    public static int legacyKeyCode(int glfwKey, char typedChar)
    {
        int legacy = KeyCodes.glfwToLwjgl2(glfwKey);

        if (legacy != Keys.KEY_NONE)
        {
            return legacy;
        }

        if (typedChar != '\0')
        {
            return typedChar + 256;
        }

        return Keys.KEY_NONE;
    }

    protected void setScreen(Minecraft mc, Screen screen)
    {
        mc.setScreen(screen);
    }

    private static boolean canEditSelectors()
    {
        return MetamorphClient.canEditSelectors();
    }
}
