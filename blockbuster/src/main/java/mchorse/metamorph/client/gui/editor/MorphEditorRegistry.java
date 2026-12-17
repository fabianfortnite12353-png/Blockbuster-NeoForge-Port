package mchorse.metamorph.client.gui.editor;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;

public class MorphEditorRegistry
{
    /** Shared production registry (client-init populates it). */
    public static final MorphEditorRegistry INSTANCE = new MorphEditorRegistry();

    public final List<IMorphEditorFactory> factories = new ArrayList<IMorphEditorFactory>();

    public void register(IMorphEditorFactory factory)
    {
        if (factory != null && !this.factories.contains(factory))
        {
            this.factories.add(factory);
        }
    }

    public List<GuiAbstractMorph> getMorphEditors(Minecraft mc)
    {
        List<GuiAbstractMorph> editors = new ArrayList<GuiAbstractMorph>();

        for (int i = this.factories.size() - 1; i >= 0; i--)
        {
            this.factories.get(i).registerMorphEditors(mc, editors);
        }

        return editors;
    }
}
