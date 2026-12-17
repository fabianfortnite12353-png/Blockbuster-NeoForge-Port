package mchorse.blockbuster_pack.client.gui;

import java.util.List;
import java.util.function.Consumer;

import mchorse.blockbuster.api.formats.obj.ShapeKey;
import mchorse.mclib.client.gui.framework.elements.list.GuiListElement;
import net.minecraft.client.Minecraft;

public class GuiShapeKeyListElement extends GuiListElement<ShapeKey>
{
    public GuiShapeKeyListElement(Minecraft mc, Consumer<List<ShapeKey>> callback)
    {
        super(mc, callback);

        this.scroll.scrollItemSize = 16;
    }

    @Override
    protected String elementToString(ShapeKey element)
    {
        return element.name;
    }
}
