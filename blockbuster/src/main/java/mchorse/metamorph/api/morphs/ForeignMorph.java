package mchorse.metamorph.api.morphs;

import mchorse.mclib.utils.NBTUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.LivingEntity;
import java.util.Objects;

public class ForeignMorph extends AbstractMorph
{
    protected CompoundTag data = new CompoundTag();

    public CompoundTag getData()
    {
        return NBTUtils.legacyCopy(this.data);
    }

    @Override
    public AbstractMorph create()
    {
        return new ForeignMorph();
    }

    @Override
    public void copy(AbstractMorph from)
    {
        super.copy(from);

        if (from instanceof ForeignMorph)
        {
            this.data = NBTUtils.legacyCopy(((ForeignMorph) from).data);
        }
    }

    @Override
    public float getWidth(LivingEntity target)
    {
        return 0.6F;
    }

    @Override
    public float getHeight(LivingEntity target)
    {
        return 1.8F;
    }

    @Override
    public boolean canMerge(AbstractMorph morph)
    {
        return false;
    }

    @Override
    public boolean equals(Object obj)
    {
        if (obj instanceof ForeignMorph)
        {
            return super.equals(obj) && Objects.equals(this.data, ((ForeignMorph) obj).data);
        }

        return false;
    }

    @Override
    public void toNBT(CompoundTag tag)
    {
        for (String key : this.data.getAllKeys())
        {
            Tag element = this.data.get(key);

            if (element != null)
            {
                tag.put(key, NBTUtils.legacyCopy(element));
            }
        }
    }

    @Override
    public void fromNBT(CompoundTag tag)
    {
        super.fromNBT(tag);

        this.data = tag == null ? new CompoundTag() : NBTUtils.legacyCopy(tag);
    }
}
