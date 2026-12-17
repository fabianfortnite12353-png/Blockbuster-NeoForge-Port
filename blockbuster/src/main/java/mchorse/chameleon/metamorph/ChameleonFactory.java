package mchorse.chameleon.metamorph;

import mchorse.metamorph.api.IMorphFactory;
import mchorse.metamorph.api.MorphManager;
import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.nbt.CompoundTag;

public class ChameleonFactory implements IMorphFactory
{
    public ChameleonSection section;

    @Override
    public void register(MorphManager manager)
    {
        manager.list.register(this.section = new ChameleonSection("chameleon"));
    }

    @Override
    public AbstractMorph getMorphFromNBT(CompoundTag tag)
    {
        ChameleonMorph morph = new ChameleonMorph();

        morph.fromNBT(tag);

        return morph;
    }

    @Override
    public boolean hasMorph(String morph)
    {
        return morph.startsWith("chameleon.");
    }
}
