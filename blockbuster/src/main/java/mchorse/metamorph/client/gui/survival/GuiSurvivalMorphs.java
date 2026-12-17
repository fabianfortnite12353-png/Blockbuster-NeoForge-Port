package mchorse.metamorph.client.gui.survival;

import mchorse.metamorph.Metamorph;
import mchorse.metamorph.api.MorphManager;
import mchorse.metamorph.api.creative.MorphList;
import mchorse.metamorph.api.creative.categories.AcquiredCategory;
import mchorse.metamorph.api.creative.sections.MorphSection;
import mchorse.metamorph.api.creative.sections.UserSection;
import mchorse.metamorph.api.morphs.AbstractMorph;
import mchorse.metamorph.capabilities.morphing.IMorphing;
import mchorse.metamorph.capabilities.morphing.Morphing;
import mchorse.metamorph.client.gui.GuiMorphs;
import mchorse.metamorph.client.gui.creative.GuiMorphSection;
import mchorse.metamorph.client.gui.creative.GuiUserSection;
import mchorse.metamorph.client.gui.creative.MorphGridNavigator;
import net.minecraft.client.Minecraft;
import java.util.Collections;
import java.util.function.Consumer;

public class GuiSurvivalMorphs extends GuiMorphs
{
    public AcquiredCategory acquired;

    public GuiSurvivalMorphs(Minecraft mc)
    {
        super(mc);
    }

    public void setupSections(boolean creative, Consumer<GuiMorphSection> callback)
    {
        MorphList list = MorphManager.INSTANCE.list;
        IMorphing cap = this.mc == null || this.mc.player == null ? null : Morphing.get(this.mc.player);

        MorphSection section;
        AcquiredCategory category;
        UserSection user = SurvivalScreenLogic.showWholeUserSection(creative, Metamorph.allowMorphingIntoCategoryMorphs.get())
            ? userSection(list)
            : null;

        if (user != null)
        {
            section = user;
            section.update(this.mc == null ? null : this.mc.level);
            category = user.acquired;
        }
        else
        {
            section = new MorphSection("user");
            category = new AcquiredCategory(section, "acquired");

            category.setMorphs(cap == null ? Collections.emptyList() : cap.getAcquiredMorphs());
            section.add(category);
        }

        GuiMorphSection element = section instanceof UserSection
            ? new GuiUserSection(this.mc, null, section, callback)
            : new GuiMorphSection(this.mc, null, section, callback);

        element.filter = this.sharedFilter;
        element.flex();

        this.removeAll();
        this.add(element);
        this.selected = element;
        this.acquired = category;

        this.sections.clear();
        this.sections.add(this.selected);

        this.navigator = new MorphGridNavigator(Collections.singletonList(section), this.sharedFilter);
    }

    private static UserSection userSection(MorphList list)
    {
        if (list == null)
        {
            return null;
        }

        for (MorphSection section : list.sections)
        {
            if (section instanceof UserSection)
            {
                return (UserSection) section;
            }
        }

        return null;
    }

    @Override
    public void setSelected(AbstractMorph morph)
    {
        super.setSelected(morph);

        if (morph != null && this.selected != null)
        {
            AbstractMorph found = this.acquired == null ? null : this.acquired.getEqual(morph);

            if (found != null)
            {
                this.selected.category = this.acquired;
                this.selected.morph = found;
            }
        }
    }

    public boolean isAcquiredSelected()
    {
        return this.selected != null && this.selected.category == this.acquired;
    }
}
