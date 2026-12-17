package mchorse.mclib.client.gui.framework.elements.context;

import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import net.minecraft.client.Minecraft;
import mchorse.mclib.client.gui.framework.elements.GuiElement;

public abstract class GuiContextMenu extends GuiElement
{
    public GuiContextMenu(Minecraft mc)
    {
        super(mc);

        this.hideTooltip();
    }

    public abstract void setMouse(GuiContext context);

    @Override
    public boolean mouseClicked(GuiContext context)
    {
        if (super.mouseClicked(context))
        {
            return true;
        }

        if (!this.area.isInside(context))
        {
            this.removeFromParent();
        }

        return false;
    }

    @Override
    public void draw(GuiContext context)
    {
        this.area.draw(0xff000000);

        super.draw(context);
    }
}
