package mchorse.vanilla_pack.editors;

import mchorse.metamorph.client.gui.editor.GuiAbstractMorph;
import mchorse.metamorph.client.gui.editor.IMorphEditorFactory;
import mchorse.metamorph.client.gui.editor.MorphEditorRegistry;
import net.minecraft.client.Minecraft;
import java.util.List;

public class MetamorphMorphEditors implements IMorphEditorFactory
{
    /** Shared instance registered at client init (registry dedupes by identity). */
    public static final MetamorphMorphEditors INSTANCE = new MetamorphMorphEditors();

    public static void register()
    {
        MorphEditorRegistry.INSTANCE.register(INSTANCE);
    }

    @Override
    public void registerMorphEditors(Minecraft mc, List<GuiAbstractMorph> editors)
    {
        editors.add(new GuiLabelMorph(mc));
        editors.add(new GuiItemMorph(mc));
        editors.add(new GuiBlockMorph(mc));
        editors.add(new GuiPlayerMorph(mc));
        editors.add(new GuiEntityMorph(mc));
        editors.add(new GuiAbstractMorph(mc));
    }
}
