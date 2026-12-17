package mchorse.blockbuster.client.gui;

import com.mojang.blaze3d.platform.Window;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import mchorse.mclib.client.gui.framework.GuiBase;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.IGuiElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.utils.keys.IKey;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;

public class GuiImmersiveEditor extends GuiBase
{
    public static final IKey CATEGORY = IKey.lang(ImmersiveEditorLogic.CATEGORY_KEY);

    public static GuiImmersiveEditor current;

    /** The in-world morph menu (C2). Owns the actual synchronize-to-world work. */
    public GuiImmersiveMorphMenu morphs;

    /** The auxiliary F1-toggled docking layer for the editing panel. */
    public GuiOuterScreen outerPanel;

    public final ImmersiveEditorLogic<GuiImmersiveEditor> logic = new ImmersiveEditorLogic<GuiImmersiveEditor>(this);

    public Consumer<GuiImmersiveEditor> onClose;

    private ImmersiveEditorLogic.Restore lastRestore;

    public GuiImmersiveEditor(Minecraft mc)
    {
        this.morphs = new GuiImmersiveMorphMenu(mc);
        this.morphs.flex().relative(this.viewport).xy(0F, 0F).wh(1F, 1F);

        this.outerPanel = new GuiOuterScreen(mc);
        this.outerPanel.flex().relative(this.viewport).xy(0F, 0F).wh(1F, 1F);

        this.root.add(this.morphs, this.outerPanel);

        this.root.keys().register(IKey.lang(ImmersiveEditorLogic.TOGGLE_OUTER_PANEL_KEY), ImmersiveEditorLogic.TOGGLE_OUTER_PANEL_KEYCODE, () -> this.outerPanel.toggleVisible())
            .category(CATEGORY).active(() -> ImmersiveEditorLogic.outerPanelToggleActive(this.outerPanel));
    }

    public void show()
    {
        Minecraft mc = this.context.mc;

        Screen previous = mc == null ? null : mc.screen;

        this.logic.show(mc, previous);

        if (mc != null)
        {
            mc.screen = this;

            Window window = mc.getWindow();

            if (window != null)
            {
                this.init(mc, window.getGuiScaledWidth(), window.getGuiScaledHeight());
            }
        }

        this.morphs.reload();
        this.morphs.resize();
        this.morphs.setVisible(true);
        this.outerPanel.setVisible(false);

        if (mc != null && mc.options != null)
        {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
        }

        if (mc != null && mc.player != null)
        {
            mc.setCameraEntity(mc.player);
        }

        String enter = this.logic.enterCommand();

        if (enter != null && mc != null && mc.player != null)
        {
            mc.player.connection.sendCommand(enter);
        }

        current = this;
    }

    @Override
    public void removed()
    {
        boolean wasShowing = this.logic.isShowing();

        this.closeScreen();

        if (wasShowing && this.lastRestore != null && this.lastRestore.previousScreen != null)
        {
            this.lastRestore.previousScreen.removed();
        }

        super.removed();
    }

    @Override
    public boolean isPauseScreen()
    {
        return false;
    }

    @Override
    protected void closeScreen()
    {
        if (!this.logic.isShowing())
        {
            return;
        }

        this.morphs.finish();

        final Minecraft mc = this.context.mc;
        boolean playerPresent = mc != null && mc.player != null;

        this.logic.onClose = this.onClose;
        this.onClose = null;

        this.lastRestore = this.logic.closeScreen(playerPresent, (r) -> this.applyRestore(mc, r));

        this.morphs.setVisible(false);
    }

    private void applyRestore(Minecraft mc, ImmersiveEditorLogic.Restore r)
    {
        if (mc != null)
        {
            mc.screen = r.previousScreen;

            Window window = mc.getWindow();

            if (r.previousScreen != null && window != null)
            {
                r.previousScreen.init(mc, window.getGuiScaledWidth(), window.getGuiScaledHeight());
            }

            if (mc.options != null)
            {
                mc.options.setCameraType(r.perspective());
            }

            if (r.restoreCommand != null && mc.player != null)
            {
                mc.player.connection.sendCommand(r.restoreCommand);
                mc.player.absMoveTo(r.posX, r.posY, r.posZ, r.rotYaw, r.rotPitch);
            }
        }

        if (current == this)
        {
            current = null;
        }
    }

    @Override
    public void render(GuiGraphics drawContext, int mouseX, int mouseY, float partialTicks)
    {
        if (!this.morphs.isImmersionMode())
        {
            this.context.drawContext = drawContext;
            GuiDraw.bindDrawContext(drawContext);
            GuiDraw.drawCustomBackground(0, 0, this.width, this.height);
        }

        super.render(drawContext, mouseX, mouseY, partialTicks);
    }

    public static class GuiOuterScreen extends GuiElement
    {
        public GuiOuterScreen(Minecraft mc)
        {
            super(mc);
        }

        @Override
        public boolean mouseClicked(GuiContext context)
        {
            List<IGuiElement> list = new ArrayList<IGuiElement>(this.getChildren());

            for (int i = list.size() - 1; i >= 0; i--)
            {
                IGuiElement element = list.get(i);

                if (element.isEnabled() && element.mouseClicked(context))
                {
                    return true;
                }
            }

            return false;
        }

        @Override
        public boolean mouseScrolled(GuiContext context)
        {
            List<IGuiElement> list = new ArrayList<IGuiElement>(this.getChildren());

            for (int i = list.size() - 1; i >= 0; i--)
            {
                IGuiElement element = list.get(i);

                if (element.isEnabled() && element.mouseScrolled(context))
                {
                    return true;
                }
            }

            return false;
        }

        @Override
        public void mouseReleased(GuiContext context)
        {
            List<IGuiElement> list = new ArrayList<IGuiElement>(this.getChildren());

            for (int i = list.size() - 1; i >= 0; i--)
            {
                IGuiElement element = list.get(i);

                if (element.isEnabled())
                {
                    element.mouseReleased(context);
                }
            }
        }

        @Override
        public void draw(GuiContext context)
        {
            GuiDraw.drawCustomBackground(this.area.x, this.area.y, this.area.ex(), this.area.ey());

            super.draw(context);

            GuiDraw.drawTextBackground(this.font, IKey.lang(ImmersiveEditorLogic.HIDE_OUTER_PANEL_KEY).get(), this.area.x + 5, this.area.y + 5, 0xFFFFFF, 0);
        }
    }
}
