package mchorse.metamorph.client.gui.editor;

import java.util.List;
import java.util.function.Consumer;

import mchorse.metamorph.api.morphs.AbstractMorph;
import mchorse.metamorph.client.gui.creative.GuiCreativeMorphsList.OnionSkin;

public interface IMorphEditorHost
{
    /**
     * Close/exit the morph selector (the editor's bottom-left close icon).
     */
    void exit();

    /**
     * The currently selected morph in the selector.
     */
    AbstractMorph getSelected();

    /**
     * Flag the current selection as changed so the host re-saves it.
     */
    void markDirty();

    void nestEdit(AbstractMorph selected, boolean editing, boolean keepViewport, Consumer<AbstractMorph> callback);

    default void nestEdit(AbstractMorph selected, boolean editing, Consumer<AbstractMorph> callback)
    {
        this.nestEdit(selected, editing, false, callback);
    }

    List<OnionSkin> getOnionSkins();

    List<OnionSkin> getLastOnionSkins();

    /**
     * @see #getLastOnionSkins()
     */
    void setLastOnionSkins(List<OnionSkin> skins);
}
