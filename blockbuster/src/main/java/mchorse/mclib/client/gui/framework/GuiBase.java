package mchorse.mclib.client.gui.framework;

import mchorse.mclib.client.gui.framework.elements.IViewport;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.framework.elements.utils.IViewportStack;
import mchorse.mclib.client.gui.utils.Area;
import mchorse.mclib.client.gui.utils.LegacyKeyCodes;
import mchorse.mclib.client.gui.utils.keys.CompoundKey;
import mchorse.mclib.client.gui.utils.keys.IKey;
import mchorse.mclib.client.gui.utils.keys.LangKey;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.List;

public class GuiBase extends Screen
{
    public static final int SCROLL_STEP = 120;

    private static GuiContext current;

    public GuiElement root;
    public GuiContext context = new GuiContext(this);
    public Area viewport = new Area();

    private final boolean[] pressedKeys = new boolean[512];

    private boolean droppedRepeat;

    public static GuiContext getCurrent()
    {
        return current;
    }

    public GuiBase()
    {
        super(Component.literal(""));

        current = this.context;

        this.context.mc = Minecraft.getInstance();
        this.context.font = this.context.mc == null ? null : this.context.mc.font;

        this.root = new GuiRootElement(this.context.mc);
        this.root.markContainer().flex().relative(this.viewport).wh(1F, 1F);
        this.root.keys().register(IKey.lang("mclib.gui.keys.list"), LegacyKeyCodes.KEY_F9, () -> this.context.keybinds.toggleVisible());

        this.context.keybinds.flex().relative(this.viewport).wh(0.5F, 1F);

        this.context.repeatEvents = false;
    }

    public static <T> List<T> getCurrentChildren(Class<T> clazz)
    {
        if (GuiBase.getCurrent() != null && GuiBase.getCurrent().screen != null && GuiBase.getCurrent().screen.root != null)
        {
            List<T> childList = GuiBase.getCurrent().screen.root.getChildren(clazz);

            return (childList.isEmpty()) ? null : childList;
        }

        return null;
    }

    @Override
    public void tick()
    {
        this.context.tick += 1;
    }

    @Override
    protected void init()
    {
        current = this.context;

        if (!this.context.keybinds.hasParent())
        {
            this.root.add(this.context.keybinds);
        }

        this.viewport.set(0, 0, this.width, this.height);
        this.viewportSet();

        this.context.pushViewport(this.viewport);
        this.root.resize();
        this.context.popViewport();
    }

    protected void viewportSet()
    {}

    @Override
    public void removed()
    {
        current = null;
    }

    @Override
    public boolean isPauseScreen()
    {
        return false;
    }

    @Override
    public boolean shouldCloseOnEsc()
    {
        return false;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int mouseButton)
    {
        this.context.setMouse((int) mouseX, (int) mouseY, mouseButton);

        if (this.root.isEnabled())
        {
            this.context.pushViewport(this.viewport);
            boolean result = this.root.mouseClicked(this.context);
            this.context.popViewport();

            return result;
        }

        return false;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount)
    {
        int scroll = (int) (-verticalAmount * SCROLL_STEP);

        if (scroll == 0)
        {
            return false;
        }

        this.mouseScrolled((int) mouseX, (int) mouseY, scroll);

        return true;
    }

    protected void mouseScrolled(int x, int y, int scroll)
    {
        this.context.setMouseWheel(x, y, scroll);

        if (this.root.isEnabled())
        {
            this.context.pushViewport(this.viewport);
            this.root.mouseScrolled(this.context);
            this.context.popViewport();
        }
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int state)
    {
        this.context.setMouse((int) mouseX, (int) mouseY, state);

        if (this.root.isEnabled())
        {
            this.context.pushViewport(this.viewport);
            this.root.mouseReleased(this.context);
            this.context.popViewport();
        }

        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers)
    {
        boolean repeat = keyCode >= 0 && keyCode < this.pressedKeys.length && this.pressedKeys[keyCode];

        if (keyCode >= 0 && keyCode < this.pressedKeys.length)
        {
            this.pressedKeys[keyCode] = true;
        }

        if (repeat && !this.context.repeatEvents)
        {
            this.droppedRepeat = true;

            return false;
        }

        this.droppedRepeat = false;

        this.handleKeyTyped((char) 0, LegacyKeyCodes.glfwToLegacy(keyCode));

        return true;
    }

    @Override
    public boolean keyReleased(int keyCode, int scanCode, int modifiers)
    {
        if (keyCode >= 0 && keyCode < this.pressedKeys.length)
        {
            this.pressedKeys[keyCode] = false;
        }

        return super.keyReleased(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char typedChar, int modifiers)
    {
        if (this.droppedRepeat)
        {
            /* The char belongs to a dropped key repeat */
            return false;
        }

        /* keyCode 0 on the char leg so keybinds don't double-fire */
        this.handleKeyTyped(typedChar, 0);

        return true;
    }

    protected void handleKeyTyped(char typedChar, int keyCode)
    {
        this.context.setKey(typedChar, keyCode);

        if (this.root.isEnabled() && this.root.keyTyped(this.context))
        {
            return;
        }

        this.context.pushViewport(this.viewport);
        this.keyPressed(typedChar, keyCode);
        this.context.popViewport();

        if (keyCode == LegacyKeyCodes.KEY_ESCAPE)
        {
            this.closeScreen();
        }
    }

    public void keyPressed(char typedChar, int keyCode)
    {}

    /**
     * This method is called when this screen is about to get closed
     */
    protected void closeScreen()
    {
        Minecraft mc = this.context.mc;

        if (mc == null)
        {
            return;
        }

        mc.setScreen(null);

        if (mc.screen == null && mc.mouseHandler != null)
        {
            mc.mouseHandler.grabMouse();
        }

        this.context.repeatEvents = false;
    }

    public void closeThisScreen()
    {
        this.closeScreen();
    }

    @Override
    public void render(GuiGraphics drawContext, int mouseX, int mouseY, float partialTicks)
    {
        LangKey.lastTime += 1;
        CompoundKey.lastTime += 1;

        this.context.drawContext = drawContext;
        GuiDraw.bindDrawContext(drawContext);

        GuiDraw.flush();

        GuiDraw.clearDepth();

        this.context.setMouse(mouseX, mouseY);
        this.context.partialTicks = partialTicks;

        if (this.root.isVisible())
        {
            this.context.reset();
            this.context.pushViewport(this.viewport);

            this.root.draw(this.context);

            this.context.popViewport();
            this.context.drawTooltip();
            this.context.postRenderCallbacks.forEach((element) ->
            {
                element.accept(this.context);
            });
        }
    }

    public static class GuiRootElement extends GuiElement implements IViewport
    {
        public GuiRootElement(Minecraft mc)
        {
            super(mc);
        }

        @Override
        public void apply(IViewportStack stack)
        {
            stack.pushViewport(this.area);
        }

        @Override
        public void unapply(IViewportStack stack)
        {
            stack.popViewport();
        }
    }
}
