package mchorse.blockbuster.client.gui;

import mchorse.blockbuster.common.entity.EntityActor;
import mchorse.blockbuster.network.Dispatcher;
import mchorse.blockbuster.network.common.PacketModifyActor;
import mchorse.mclib.client.gui.framework.GuiBase;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiButtonElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.utils.ScreenOpener;
import mchorse.mclib.client.gui.utils.keys.IKey;
import mchorse.metamorph.client.gui.creative.GuiCreativeMorphsMenu;
import mchorse.metamorph.client.gui.creative.GuiMorphRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public class GuiActor extends GuiBase
{
    public GuiMorphRenderer renderer;
    public GuiButtonElement pick;
    public GuiCreativeMorphsMenu morphs;

    private final EntityActor actor;

    public GuiActor(Minecraft mc, EntityActor actor)
    {
        this.actor = actor;

        this.renderer = new GuiMorphRenderer(mc);
        this.renderer.morph = actor.morph.get();
        this.renderer.flex().reset().relative(this.viewport).wh(1F, 1F);

        this.pick = new GuiButtonElement(mc, IKey.lang("blockbuster.gui.pick"), (button) ->
        {
            this.morphs.resize();
            this.morphs.setSelected(this.renderer.morph);
            this.root.add(this.morphs);
        });
        this.pick.flex().relative(this.viewport).x(0.5F).y(1F, -10).w(100).anchor(0.5F, 1F);

        this.morphs = new GuiCreativeMorphsMenu(mc, (morph) -> this.renderer.morph = morph);
        this.morphs.flex().reset().relative(this.viewport).wh(1F, 1F);

        this.root.add(this.renderer, this.pick);
    }

    public static void open(Minecraft mc, EntityActor actor)
    {
        ScreenOpener.open(new GuiActor(mc, actor));
    }

    @Override
    public boolean isPauseScreen()
    {
        return false;
    }

    @Override
    protected void closeScreen()
    {
        this.actor.morph.setDirect(this.renderer.morph);
        this.sync(new PacketModifyActor(this.actor));

        super.closeScreen();
    }

    protected void sync(PacketModifyActor packet)
    {
        Dispatcher.sendToServer(packet);
    }

    @Override
    public void render(GuiGraphics drawContext, int mouseX, int mouseY, float partialTicks)
    {
        this.context.drawContext = drawContext;
        GuiDraw.bindDrawContext(drawContext);

        this.renderBackground(drawContext, mouseX, mouseY, partialTicks);

        GuiDraw.drawCenteredString(this.context.font, IKey.lang("blockbuster.gui.actor.title").get(), this.width / 2, 16, 0xffffff);

        super.render(drawContext, mouseX, mouseY, partialTicks);
    }
}
