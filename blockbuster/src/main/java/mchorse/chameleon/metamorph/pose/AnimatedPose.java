package mchorse.chameleon.metamorph.pose;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.nbt.CompoundTag;

public class AnimatedPose
{
    public final Map<String, AnimatedPoseTransform> bones = new HashMap<String, AnimatedPoseTransform>();
    public float animated = AnimatedPoseTransform.ANIMATED;

    public void copy(AnimatedPose pose)
    {
        for (Map.Entry<String, AnimatedPoseTransform> entry : this.bones.entrySet())
        {
            AnimatedPoseTransform transform = pose.bones.get(entry.getKey());

            if (transform != null)
            {
                entry.getValue().copy(transform);
            }
        }
    }

    @Override
    public boolean equals(Object obj)
    {
        if (obj instanceof AnimatedPose)
        {
            AnimatedPose pose = (AnimatedPose) obj;

            return this.bones.equals(pose.bones)
                && this.animated == pose.animated;
        }

        return super.equals(obj);
    }

    public AnimatedPose clone()
    {
        AnimatedPose pose = new AnimatedPose();

        for (Map.Entry<String, AnimatedPoseTransform> entry : this.bones.entrySet())
        {
            pose.bones.put(entry.getKey(), entry.getValue().clone());
        }

        pose.animated = this.animated;

        return pose;
    }

    public void fromNBT(CompoundTag tag)
    {
        if (tag.contains("Pose"))
        {
            CompoundTag pose = tag.getCompound("Pose");

            for (String key : pose.getAllKeys())
            {
                AnimatedPoseTransform config = new AnimatedPoseTransform(key);

                config.fromNBT(pose.getCompound(key));
                this.bones.put(key, config);
            }
        }

        if (tag.contains("Animated"))
        {
            this.animated = tag.getBoolean("Animated") ? AnimatedPoseTransform.ANIMATED : AnimatedPoseTransform.FIXED;
        }
    }

    public CompoundTag toNBT()
    {
        CompoundTag tag = new CompoundTag();
        CompoundTag pose = new CompoundTag();

        for (Map.Entry<String, AnimatedPoseTransform> entry : this.bones.entrySet())
        {
            pose.put(entry.getKey(), entry.getValue().toNBT(null));
        }

        tag.put("Pose", pose);

        if (this.animated != AnimatedPoseTransform.ANIMATED)
        {
            tag.putBoolean("Animated", false);
        }

        return tag;
    }
}
