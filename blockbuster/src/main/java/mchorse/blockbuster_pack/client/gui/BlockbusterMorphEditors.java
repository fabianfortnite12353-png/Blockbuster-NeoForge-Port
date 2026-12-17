package mchorse.blockbuster_pack.client.gui;

import mchorse.metamorph.client.gui.editor.GuiAbstractMorph;
import mchorse.metamorph.client.gui.editor.IMorphEditorFactory;
import mchorse.metamorph.client.gui.editor.MorphEditorRegistry;
import net.minecraft.client.Minecraft;
import java.util.List;

public class BlockbusterMorphEditors implements IMorphEditorFactory
{
    /** Shared instance registered at client init (registry dedupes by identity). */
    public static final BlockbusterMorphEditors INSTANCE = new BlockbusterMorphEditors();

    public static void register()
    {
        MorphEditorRegistry.INSTANCE.register(INSTANCE);
    }

    @Override
    public void registerMorphEditors(Minecraft mc, List<GuiAbstractMorph> editors)
    {
        editors.add(new GuiCustomMorph(mc));
        editors.add(new GuiImageMorph(mc));
        editors.add(new GuiSequencerMorph(mc));
        editors.add(new GuiRecordMorph(mc));
        editors.add(new GuiStructureMorph(mc));
        editors.add(new GuiParticleMorph(mc));
        editors.add(new GuiSnowstormMorph(mc));

        GuiTrackerMorph.registerClientTrackers(mc);
        editors.add(new GuiTrackerMorph(mc));
    }
}
