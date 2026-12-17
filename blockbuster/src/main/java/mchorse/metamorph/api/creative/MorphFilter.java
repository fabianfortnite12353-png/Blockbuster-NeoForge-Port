package mchorse.metamorph.api.creative;

import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.nbt.CompoundTag;

public class MorphFilter
{
    public boolean favorite;

    private String filter = "";

    public static String getMorphCommand(AbstractMorph morph)
    {
        if (morph != null)
        {
            CompoundTag nbt = morph.toNBT();

            nbt.remove("Name");

            return "/morph @p " + morph.name + " " + nbt.toString();
        }

        return "";
    }

    public String getFilter()
    {
        return this.filter;
    }

    public void setFilter(String filter)
    {
        this.filter = filter == null ? "" : filter.toLowerCase().trim();
    }

    public boolean noFilter()
    {
        return this.filter.isEmpty() && !this.favorite;
    }

    public boolean isMatching(AbstractMorph morph)
    {
        if (this.favorite)
        {
            return morph.favorite;
        }

        if (this.filter.isEmpty())
        {
            return true;
        }

        return morph.name.toLowerCase().contains(this.filter)
            || morph.getDisplayName().toLowerCase().contains(this.filter);
    }
}
