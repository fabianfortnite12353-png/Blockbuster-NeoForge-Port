package mchorse.chameleon.client.gui;

import mchorse.chameleon.metamorph.editor.GuiChameleonMorph;
import mchorse.metamorph.client.gui.editor.GuiAbstractMorph;
import mchorse.metamorph.client.gui.editor.IMorphEditorFactory;
import mchorse.metamorph.client.gui.editor.MorphEditorRegistry;
import net.minecraft.client.Minecraft;
import java.util.List;

public class ChameleonMorphEditors implements IMorphEditorFactory
{
    /** Shared instance registered at client init (registry dedupes by identity). */
    public static final ChameleonMorphEditors INSTANCE = new ChameleonMorphEditors();

    public static void register()
    {
        MorphEditorRegistry.INSTANCE.register(INSTANCE);
    }

    @Override
    public void registerMorphEditors(Minecraft mc, List<GuiAbstractMorph> editors)
    {
        editors.add(new GuiChameleonMorph(mc));
    }
}
