package mchorse.metamorph.api.creative.sections;

import mchorse.metamorph.api.creative.categories.MorphCategory;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import java.util.ArrayList;
import java.util.List;

public class MorphSection
{
    public String title;
    public List<MorphCategory> categories = new ArrayList<MorphCategory>();
    public boolean hidden;

    public MorphSection(String title)
    {
        this.title = title;
    }

    public String getTitle()
    {
        return Component.translatable("morph.section." + this.title).getString();
    }

    public void add(MorphCategory category)
    {
        this.categories.add(category);
    }

    public void remove(MorphCategory category)
    {
        this.categories.remove(category);
    }

    /**
     * This method gets called when a new morph picker appears
     */
    public void update(Level world)
    {}

    /**
     * This method gets called when player exits to the main menu
     */
    public void reset()
    {}

    public boolean keyTyped(Player player, int keycode)
    {
        for (MorphCategory category : this.categories)
        {
            if (category.keyTyped(player, keycode))
            {
                return true;
            }
        }

        return false;
    }
}
