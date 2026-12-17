package mchorse.mclib.config.values;

import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.config.gui.GuiConfigPanel;
import net.minecraft.client.Minecraft;
import java.util.List;

public interface IConfigGuiProvider
{
    public List<GuiElement> getFields(Minecraft mc, GuiConfigPanel gui);
}
