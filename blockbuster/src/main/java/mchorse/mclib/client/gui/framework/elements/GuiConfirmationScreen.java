package mchorse.mclib.client.gui.framework.elements;

import mchorse.mclib.client.gui.framework.GuiBase;
import mchorse.mclib.client.gui.framework.elements.modals.GuiConfirmModal;
import mchorse.mclib.client.gui.utils.keys.IKey;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import java.util.function.Consumer;

public class GuiConfirmationScreen extends GuiBase
{
    private Consumer<Boolean> callback;
    private boolean value;

    public GuiConfirmationScreen(IKey label, Consumer<Boolean> callback)
    {
        super();

        this.callback = callback;

        this.root.add(GuiConfirmModal.createTemplate(Minecraft.getInstance(), this.viewport, label, (value) ->
        {
            this.value = value;
            this.closeScreen();
        }));
    }

    @Override
    public boolean isPauseScreen()
    {
        return false;
    }

    @Override
    protected void closeScreen()
    {
        this.callback.accept(this.value);
        super.closeScreen();
    }

    @Override
    public void render(GuiGraphics drawContext, int mouseX, int mouseY, float partialTicks)
    {
        this.renderBackground(drawContext, mouseX, mouseY, partialTicks);

        super.render(drawContext, mouseX, mouseY, partialTicks);
    }
}
