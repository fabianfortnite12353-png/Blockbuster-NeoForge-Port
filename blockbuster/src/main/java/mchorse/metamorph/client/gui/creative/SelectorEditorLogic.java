package mchorse.metamorph.client.gui.creative;

import mchorse.metamorph.capabilities.render.EntitySelector;
import mchorse.metamorph.capabilities.render.ModelRenderer;

public final class SelectorEditorLogic
{
    public static final long DEBOUNCE_MS = 200L;

    private SelectorEditorLogic()
    {}

    public static String formatRow(EntitySelector selector, String morphName)
    {
        String name = selector == null || selector.name == null ? "" : selector.name;
        String type = selector == null || selector.type == null ? "" : selector.type;
        String morph = morphName == null ? "" : morphName;

        return name + " (" + type + ") - " + morph;
    }

    public static boolean debounceElapsed(long lastEditMs, long nowMs)
    {
        return nowMs - lastEditMs >= DEBOUNCE_MS;
    }

    public static long bumpSelectors()
    {
        return ModelRenderer.selectorsUpdate = System.currentTimeMillis();
    }

    public static int indexAfterRemoval(int removedIndex, int sizeBeforeRemoval)
    {
        int newSize = sizeBeforeRemoval - 1;

        if (newSize <= 0)
        {
            return -1;
        }

        int index = removedIndex - 1;

        if (index < 0)
        {
            index = 0;
        }
        else if (index >= newSize)
        {
            index = newSize - 1;
        }

        return index;
    }
}
