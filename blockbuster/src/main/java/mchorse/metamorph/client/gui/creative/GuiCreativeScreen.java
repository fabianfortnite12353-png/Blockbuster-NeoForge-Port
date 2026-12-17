package mchorse.metamorph.client.gui.creative;

import mchorse.mclib.client.gui.framework.GuiBase;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiButtonElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiIconElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.framework.tooltips.LabelTooltip;
import mchorse.mclib.client.gui.utils.Icons;
import mchorse.mclib.client.gui.utils.LegacyKeyCodes;
import mchorse.mclib.client.gui.utils.keys.IKey;
import mchorse.mclib.network.IMessage;
import mchorse.metamorph.Metamorph;
import mchorse.metamorph.api.morphs.AbstractMorph;
import mchorse.metamorph.capabilities.morphing.IMorphing;
import mchorse.metamorph.capabilities.morphing.Morphing;
import mchorse.metamorph.client.MetamorphClient;
import mchorse.metamorph.network.Dispatcher;
import mchorse.metamorph.network.common.creative.PacketAcquireMorph;
import mchorse.metamorph.network.common.creative.PacketMorph;
import mchorse.metamorph.util.MMIcons;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public class GuiCreativeScreen extends GuiBase
{
    public GuiSelectorEditor selectors;
    public GuiIconElement icon;
    public GuiIconElement copy;
    public GuiButtonElement morph;
    public GuiButtonElement acquire;
    public GuiButtonElement close;
    public GuiCreativeMorphsList pane;

    public GuiCreativeScreen(Minecraft mc)
    {
        this.selectors = new GuiSelectorEditor(mc);
        this.selectors.setVisible(false);

        this.icon = new GuiIconElement(mc, MMIcons.PROPERTIES, this::toggleEntitySelector);
        this.icon.tooltip(IKey.lang("metamorph.gui.selectors.title"));
        this.icon.setVisible(MetamorphClient.canEditSelectors());
        this.copy = new GuiIconElement(mc, Icons.COPY, this::copyMorphCommand);
        this.copy.tooltip(IKey.lang("metamorph.gui.creative.command"));
        this.morph = new GuiButtonElement(mc, IKey.lang("metamorph.gui.morph"), (b) ->
        {
            this.pane.finish();

            AbstractMorph morph = this.pane.getSelected();

            if (morph != null)
            {
                this.send(new PacketMorph(morph));
                this.closeScreen();
            }
        });
        this.acquire = new GuiButtonElement(mc, IKey.lang("metamorph.gui.acquire"), (b) ->
        {
            this.pane.finish();

            AbstractMorph morph = this.pane.getSelected();

            if (morph != null)
            {
                this.send(new PacketAcquireMorph(morph));
            }
        });
        this.close = new GuiButtonElement(mc, IKey.lang("metamorph.gui.close"), (b) -> this.closeScreen());
        this.pane = new GuiCreativeMorphsList(mc, this::setMorph);
        this.pane.setSelected(currentMorph(mc));

        this.morph.flex().relative(this.viewport).set(0, 10, 60, 20).x(1F, -200);
        this.acquire.flex().relative(this.morph).set(65, 0, 60, 20);
        this.close.flex().relative(this.acquire).set(65, 0, 60, 20);
        this.icon.flex().relative(this.morph).set(-18, 2, 16, 16);
        this.copy.flex().relative(this.icon).set(-20, 0, 16, 16);
        this.pane.flex().relative(this.viewport).set(0, 40, 0, 0).w(1F, 0).h(1F, -40);
        this.selectors.flex().relative(this.viewport).wTo(this.pane.flex()).h(1F);

        this.root.add(this.pane, this.morph, this.acquire, this.close, this.selectors, this.icon, this.copy);

        this.root.keys().register(((LabelTooltip) this.icon.tooltip).label, LegacyKeyCodes.KEY_S, () -> this.icon.clickItself(this.context))
            .active(MetamorphClient.canEditSelectors()).category(this.pane.exitKey.category);
        this.root.keys().register(IKey.lang("metamorph.gui.creative.keys.acquire"), LegacyKeyCodes.KEY_A, () -> this.acquire.clickItself(this.context))
            .category(this.pane.exitKey.category).active(() -> !this.pane.isEditMode());
        this.root.keys().register(IKey.lang("metamorph.gui.creative.keys.morph"), LegacyKeyCodes.KEY_RETURN, () -> this.morph.clickItself(this.context))
            .category(this.pane.exitKey.category).active(() -> !this.pane.isEditMode());
    }

    protected void send(IMessage packet)
    {
        Dispatcher.sendToServer(packet);
    }

    private static AbstractMorph currentMorph(Minecraft mc)
    {
        if (mc == null || mc.player == null)
        {
            return null;
        }

        IMorphing morphing = Morphing.get(mc.player);

        return morphing == null ? null : morphing.getCurrentMorph();
    }

    @Override
    public boolean isPauseScreen()
    {
        return Metamorph.pauseGUIInSP.get();
    }

    private void copyMorphCommand(GuiIconElement button)
    {
        Minecraft mc = Minecraft.getInstance();

        if (mc != null && mc.keyboardHandler != null)
        {
            mc.keyboardHandler.setClipboard(GuiMorphSection.getMorphCommand(this.pane.getSelected()));
        }
    }

    protected void toggleEntitySelector(GuiIconElement button)
    {
        this.selectors.toggleVisible();

        if (this.selectors.isVisible())
        {
            this.pane.flex().x(140).wTo(this.root.flex(), 1F);
        }
        else
        {
            this.pane.flex().x(0).w(1F);
        }

        this.pane.resize();
        this.selectors.resize();
    }

    protected void setMorph(AbstractMorph morph)
    {
        this.selectors.setMorph(morph);
        this.copy.setVisible(morph != null);
    }

    @Override
    protected void closeScreen()
    {
        this.pane.finish();

        super.closeScreen();
    }

    @Override
    public void render(GuiGraphics drawContext, int mouseX, int mouseY, float partialTicks)
    {
        this.context.drawContext = drawContext;
        GuiDraw.bindDrawContext(drawContext);

        /* Draw panel backgrounds */
        GuiDraw.drawCustomBackground(0, 0, this.width, this.height);
        GuiDraw.drawRect(this.pane.area.x, 0, this.width, 40, 0xaa000000);

        super.render(drawContext, mouseX, mouseY, partialTicks);
    }
}
