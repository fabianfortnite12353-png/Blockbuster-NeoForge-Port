package mchorse.blockbuster_pack;

import mchorse.blockbuster.api.ModelHandler;
import mchorse.blockbuster_pack.morphs.CustomMorph;
import mchorse.blockbuster_pack.morphs.ImageMorph;
import mchorse.blockbuster_pack.morphs.ParticleMorph;
import mchorse.blockbuster_pack.morphs.RecordMorph;
import mchorse.blockbuster_pack.morphs.SequencerMorph;
import mchorse.blockbuster_pack.morphs.SnowstormMorph;
import mchorse.blockbuster_pack.morphs.StructureMorph;
import mchorse.blockbuster_pack.morphs.TrackerMorph;
import mchorse.metamorph.api.IMorphFactory;
import mchorse.metamorph.api.MorphManager;
import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.nbt.CompoundTag;

public class BlockbusterFactory implements IMorphFactory
{
    public static BlockbusterFactory INSTANCE;

    public ModelHandler models;

    /** The creative picker section this factory owns. */
    public BlockbusterSection section;

    public static BlockbusterSection section()
    {
        return INSTANCE == null ? null : INSTANCE.section;
    }

    @Override
    public void register(MorphManager manager)
    {
        INSTANCE = this;

        manager.list.register(this.section = new BlockbusterSection("blockbuster"));

        ModelHandler.morphSection = this.section;
    }

    @Override
    public AbstractMorph getMorphFromNBT(CompoundTag tag)
    {
        String name = tag.getString("Name");
        AbstractMorph morph;
        name = name.substring(name.indexOf(".") + 1);

        /* Utility */
        if (name.equals("image"))
        {
            morph = new ImageMorph();
        }
        else if (name.equals("sequencer"))
        {
            morph = new SequencerMorph();
        }
        else if (name.equals("record"))
        {
            morph = new RecordMorph();
        }
        else if (name.equals("structure"))
        {
            morph = new StructureMorph();
        }
        else if (name.equals("particle"))
        {
            morph = new ParticleMorph();
        }
        else if (name.equals("snowstorm"))
        {
            morph = new SnowstormMorph();
        }
        else if (name.equals("tracker"))
        {
            morph = new TrackerMorph();
        }
        else
        {
            /* Custom model morphs */
            CustomMorph custom = new CustomMorph();

            custom.model = this.models == null ? null : this.models.models.get(name);
            morph = custom;
        }

        morph.fromNBT(tag);

        return morph;
    }

    @Override
    public boolean hasMorph(String morph)
    {
        return morph.startsWith("blockbuster.") || morph.equals("sequencer") || morph.equals("structure") || morph.equals("particle") || morph.equals("snowstorm") || morph.equals("tracker");
    }
}
