package mchorse.metamorph.client.gui.creative;

import mchorse.metamorph.api.creative.MorphFilter;
import mchorse.metamorph.api.morphs.AbstractMorph;

public final class MorphContextActions
{
    private MorphContextActions()
    {}

    /** Sink for clipboard writes (real screen: keyboard::setClipboard). */
    public interface Clipboard
    {
        void set(String text);
    }

    public static void copyCommand(AbstractMorph morph, Clipboard clipboard)
    {
        clipboard.set(MorphFilter.getMorphCommand(morph));
    }

    public static void copyNbt(AbstractMorph morph, Clipboard clipboard)
    {
        clipboard.set(morph == null ? "" : morph.toNBT().toString());
    }
}
