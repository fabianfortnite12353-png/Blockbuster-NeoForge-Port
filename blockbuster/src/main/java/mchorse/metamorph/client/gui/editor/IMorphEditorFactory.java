package mchorse.metamorph.client.gui.editor;

import java.util.List;
import net.minecraft.client.Minecraft;

@FunctionalInterface
public interface IMorphEditorFactory
{
    void registerMorphEditors(Minecraft mc, List<GuiAbstractMorph> editors);
}
