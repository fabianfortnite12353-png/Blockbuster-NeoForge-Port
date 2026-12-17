package mchorse.metamorph.client.gui.survival;

import mchorse.mclib.client.gui.utils.LegacyKeyCodes;
import mchorse.metamorph.api.creative.ICreativeMorphNetwork;
import mchorse.metamorph.api.creative.categories.MorphCategory;
import mchorse.metamorph.api.morphs.AbstractMorph;

public final class SurvivalScreenLogic
{
    private SurvivalScreenLogic()
    {}

    /* ------------------------------------------------------------------ *
     * Visibility / rebuild                                               *
     * ------------------------------------------------------------------ */

    public static boolean showWholeUserSection(boolean creative, boolean allowConfig)
    {
        return creative || allowConfig;
    }

    public static boolean shouldRebuild(boolean prevCreative, boolean prevAllowed,
        boolean creative, boolean allowed, boolean sectionsEmpty)
    {
        return prevCreative != creative || prevAllowed != allowed || creative || sectionsEmpty;
    }

    public static AbstractMorph remapToAcquired(AbstractMorph selected, MorphCategory acquired)
    {
        if (selected == null || acquired == null)
        {
            return selected;
        }

        AbstractMorph found = acquired.getEqual(selected);

        return found != null ? found : selected;
    }

    /* ------------------------------------------------------------------ *
     * Morph / remove routing                                             *
     * ------------------------------------------------------------------ */

    public static boolean morph(ICreativeMorphNetwork net, boolean acquired, int index, AbstractMorph morph)
    {
        if (morph == null)
        {
            return false;
        }

        if (acquired)
        {
            net.selectMorph(index);
        }
        else
        {
            net.morph(morph);
        }

        return true;
    }

    public static boolean remove(ICreativeMorphNetwork net, boolean acquired, int index, AbstractMorph morph)
    {
        if (morph == null)
        {
            return false;
        }

        if (acquired)
        {
            net.removeMorph(index);

            return true;
        }

        return false;
    }

    /* ------------------------------------------------------------------ *
     * Keybind capture                                                    *
     * ------------------------------------------------------------------ */

    public static KeybindResult resolveKeybind(int raw, int demorphKeycode, int currentKeybind)
    {
        if (raw == demorphKeycode)
        {
            return KeybindResult.rejected(currentKeybind);
        }

        int keybind = raw == LegacyKeyCodes.KEY_ESCAPE ? -1 : raw;

        return KeybindResult.accepted(keybind);
    }

    public static boolean applyKeybind(ICreativeMorphNetwork net, boolean acquired, int index, int keybind)
    {
        if (acquired)
        {
            net.keybind(index, keybind);

            return true;
        }

        return false;
    }

    /* ------------------------------------------------------------------ *
     * Favorite                                                           *
     * ------------------------------------------------------------------ */

    public static boolean favorite(ICreativeMorphNetwork net, boolean acquired, int index)
    {
        if (acquired)
        {
            net.favorite(index);

            return true;
        }

        return false;
    }

    /* ------------------------------------------------------------------ *
     * Screen-level key handling                                          *
     * ------------------------------------------------------------------ */

    public static boolean isDemorphKey(int keyCode, int demorphKeycode)
    {
        return keyCode == demorphKeycode;
    }

    /** The demorph index sent when the demorph key is pressed while open. */
    public static final int DEMORPH_INDEX = -1;

    public static final class KeybindResult
    {
        public final boolean accepted;
        public final int keybind;

        private KeybindResult(boolean accepted, int keybind)
        {
            this.accepted = accepted;
            this.keybind = keybind;
        }

        public static KeybindResult accepted(int keybind)
        {
            return new KeybindResult(true, keybind);
        }

        public static KeybindResult rejected(int revertTo)
        {
            return new KeybindResult(false, revertTo);
        }
    }
}
