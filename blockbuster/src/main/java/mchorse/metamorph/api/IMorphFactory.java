package mchorse.metamorph.api;

import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.nbt.CompoundTag;

public interface IMorphFactory
{
    /**
     * Register here everything that is required by morph manager system
     */
    public void register(MorphManager manager);

    /**
     * Does this factory have a morph by given name?
     */
    public boolean hasMorph(String name);

    /**
     * Get a morph from NBT
     */
    public AbstractMorph getMorphFromNBT(CompoundTag tag);
}
