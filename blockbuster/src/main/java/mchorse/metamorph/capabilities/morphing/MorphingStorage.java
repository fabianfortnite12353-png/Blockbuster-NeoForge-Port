package mchorse.metamorph.capabilities.morphing;

import java.util.ArrayList;
import java.util.List;

import mchorse.metamorph.api.MorphManager;
import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

public class MorphingStorage
{
    public static final String MORPHING_KEY = "metamorph:morphing_capability";

    public static void writeNBT(IMorphing instance, CompoundTag tag)
    {
        ListTag acquired = new ListTag();

        tag.putFloat("lastHealthRatio", instance.getLastHealthRatio());
        tag.putBoolean("HasSquidAir", instance.getHasSquidAir());
        tag.putInt("SquidAir", instance.getSquidAir());
        tag.putFloat("lastHealth", instance.getLastHealth());

        if (instance.getCurrentMorph() != null)
        {
            CompoundTag morph = new CompoundTag();
            instance.getCurrentMorph().toNBT(morph);

            tag.put("Morph", morph);
        }

        /* The acquired list is written even when empty. */
        tag.put("Morphs", acquired);

        for (AbstractMorph acquiredMorph : instance.getAcquiredMorphs())
        {
            CompoundTag acquiredTag = new CompoundTag();

            acquiredMorph.toNBT(acquiredTag);
            acquired.add(acquiredTag);
        }
    }

    public static void readNBT(IMorphing instance, CompoundTag tag)
    {
        if (tag == null)
        {
            return;
        }

        ListTag acquired = tag.getList("Morphs", Tag.TAG_COMPOUND);
        CompoundTag morphTag = tag.getCompound("Morph");

        instance.setLastHealthRatio(tag.getFloat("LastHealthRatio"));
        instance.setHasSquidAir(tag.getBoolean("HasSquidAir"));
        instance.setSquidAir(tag.getInt("SquidAir"));
        instance.setLastHealth(tag.getFloat("lastHealth"));

        if (!tag.isEmpty())
        {
            instance.setCurrentMorph(MorphManager.INSTANCE.morphFromNBT(morphTag), null, true);
        }

        List<AbstractMorph> acquiredMorphs = new ArrayList<AbstractMorph>();

        if (!acquired.isEmpty())
        {
            for (int i = 0; i < acquired.size(); i++)
            {
                CompoundTag acquiredTag = acquired.getCompound(i);
                AbstractMorph morph = MorphManager.INSTANCE.morphFromNBT(acquiredTag);

                if (morph != null)
                {
                    acquiredMorphs.add(morph);
                }
            }

            instance.setAcquiredMorphs(acquiredMorphs);
        }
    }
}
