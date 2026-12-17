package mchorse.chameleon.metamorph;

import mchorse.chameleon.Chameleon;
import mchorse.mclib.utils.files.entries.AbstractEntry;
import mchorse.mclib.utils.files.entries.FileEntry;
import mchorse.mclib.utils.files.entries.FolderEntry;
import mchorse.metamorph.api.creative.categories.MorphCategory;
import mchorse.metamorph.api.creative.sections.MorphSection;
import net.minecraft.world.level.Level;
import java.util.HashMap;
import java.util.Map;

public class ChameleonSection extends MorphSection
{
    public ChameleonSection(String title)
    {
        super(title);
    }

    @Override
    public void update(Level world)
    {
        /* Reload models */
        Chameleon.reloadModels();

        this.categories.clear();

        Map<String, ChameleonCategory> categories = new HashMap<String, ChameleonCategory>();

        for (String key : Chameleon.getModelKeys())
        {
            ChameleonMorph morph = new ChameleonMorph();
            FolderEntry skins = Chameleon.tree == null ? null : Chameleon.tree.getByPath(key + "/skins/", null);

            if (skins != null)
            {
                for (AbstractEntry entry : skins.getEntries())
                {
                    if (entry instanceof FileEntry)
                    {
                        morph.skin = ((FileEntry) entry).resource;

                        break;
                    }
                }
            }

            morph.name = Chameleon.MORPH_PREFIX + key;

            String categoryKey = key.contains("/") ? key.substring(0, key.lastIndexOf("/")) : "";
            ChameleonCategory category = categories.get(categoryKey);

            if (category == null)
            {
                category = new ChameleonCategory(this, "chameleon", categoryKey);
                categories.put(categoryKey, category);
            }

            category.add(morph);
        }

        for (ChameleonCategory category : categories.values())
        {
            category.sort();
            this.categories.add(category);
        }

        this.categories.sort((a, b) -> a.getTitle().compareTo(b.getTitle()));
    }

    public static class ChameleonCategory extends MorphCategory
    {
        private String subtitle;

        public ChameleonCategory(MorphSection parent, String title, String subtitle)
        {
            super(parent, title);

            this.subtitle = subtitle;
        }

        @Override
        public String getTitle()
        {
            return super.getTitle() + (this.subtitle == null || this.subtitle.isEmpty() ? "" : " (" + this.subtitle + ")");
        }
    }
}
