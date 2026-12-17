package mchorse.blockbuster.client.gui.dashboard.panels.model_editor.utils;

import java.util.List;

import mchorse.blockbuster.api.Model;
import mchorse.blockbuster.api.ModelPose;
import mchorse.blockbuster.api.ModelTransform;
import mchorse.mclib.utils.NBTUtils;
import net.minecraft.nbt.CompoundTag;

public final class PoseEditorOps
{
    private PoseEditorOps()
    {}

    public static String serializePose(ModelPose pose)
    {
        return pose.toNBT(new CompoundTag()).toString();
    }

    public static ModelPose parseClipboardPose(String clipboard)
    {
        CompoundTag tag = NBTUtils.parseSnbtCompound(clipboard);

        if (tag == null)
        {
            return null;
        }

        try
        {
            ModelPose loaded = new ModelPose();

            loaded.fromNBT(tag);

            return loaded;
        }
        catch (Exception e)
        {
            return null;
        }
    }

    public static String uniquePasteName(Model model)
    {
        String base = "pasted_pose";
        String name = base;
        int index = 1;

        while (model.poses.containsKey(name))
        {
            name = base + "_" + (index++);
        }

        return name;
    }

    public static boolean copyPoseInto(Model model, String sourcePose, String limbName, ModelTransform into)
    {
        ModelPose pose = model.poses.get(sourcePose);

        if (pose == null)
        {
            return false;
        }

        into.copy(pose.limbs.get(limbName));

        return true;
    }

    public static boolean applyLimbToPoses(Model model, String sourcePose, String limbName, List<String> targetPoses)
    {
        ModelPose pose = model.poses.get(sourcePose);

        if (pose == null)
        {
            return false;
        }

        ModelTransform current = pose.limbs.get(limbName);

        if (current == null || targetPoses.isEmpty())
        {
            return false;
        }

        for (String name : targetPoses)
        {
            ModelPose target = model.poses.get(name);

            if (target != null)
            {
                ModelTransform transform = target.limbs.get(limbName);

                if (transform != null)
                {
                    transform.copy(current);
                }
            }
        }

        return true;
    }
}
