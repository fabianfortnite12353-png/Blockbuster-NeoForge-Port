package mchorse.blockbuster.client.gui.dashboard.panels.model_editor.utils;

import mchorse.blockbuster.api.Model;
import mchorse.blockbuster.api.ModelLimb;
import mchorse.blockbuster.client.gui.dashboard.panels.model_editor.utils.ModelEditorMath.LimbKind;

public final class LimbEditorOps
{
    private LimbEditorOps()
    {}

    public enum Guard
    {
        OK, OBJ_LIMB, LAST_LIMB
    }

    /** Dupe/rename are refused only for non-vanilla (OBJ/VOX) limbs. */
    public static Guard canDupe(LimbKind kind)
    {
        return kind == LimbKind.VANILLA ? Guard.OK : Guard.OBJ_LIMB;
    }

    /** Rename shares the dupe guard (OBJ/VOX refused). */
    public static Guard canRename(LimbKind kind)
    {
        return kind == LimbKind.VANILLA ? Guard.OK : Guard.OBJ_LIMB;
    }

    public static Guard canRemove(LimbKind kind, Model model, ModelLimb limb)
    {
        if (kind != LimbKind.VANILLA)
        {
            return Guard.OBJ_LIMB;
        }

        if (model.limbs.size() == model.getLimbCount(limb))
        {
            return Guard.LAST_LIMB;
        }

        return Guard.OK;
    }

    public static String uniqueDupeName(Model model, String baseName)
    {
        String name = baseName;

        while (model.limbs.containsKey(name))
        {
            name += "_copy";
        }

        return name;
    }
}
