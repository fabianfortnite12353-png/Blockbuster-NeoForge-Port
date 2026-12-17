package mchorse.vanilla_pack;

import mchorse.metamorph.Metamorph;
import mchorse.metamorph.api.EntityUtils;
import mchorse.metamorph.api.MorphManager;
import mchorse.metamorph.api.creative.categories.MorphCategory;
import mchorse.metamorph.api.creative.sections.MorphSection;
import mchorse.metamorph.api.morphs.EntityMorph;
import mchorse.vanilla_pack.morphs.BlockMorph;
import mchorse.vanilla_pack.morphs.ItemMorph;
import mchorse.vanilla_pack.morphs.LabelMorph;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public class MetamorphSection extends MorphSection
{
    public static final String PLAYER_ENTITY_ID = "minecraft:player";

    public static class EntitySnapshot
    {
        public final Class<?> type;
        public final CompoundTag data;

        public EntitySnapshot(Class<?> type, CompoundTag data)
        {
            this.type = type;
            this.data = data;
        }
    }

    private final MetamorphFactory factory;

    private final Map<String, MorphCategory> categoryMap = new HashMap<String, MorphCategory>();

    public MetamorphSection(MetamorphFactory factory, String title)
    {
        super(title);

        this.factory = factory;
    }

    @Override
    public void update(Level world)
    {
        boolean full = !this.categories.isEmpty();
        boolean loading = Metamorph.loadEntityMorphs.get();

        if (full || !loading)
        {
            if (full && !loading)
            {
                this.reset();
            }

            return;
        }

        if (!this.canBuild(world))
        {
            return;
        }

        for (ResourceLocation rl : this.entityIds())
        {
            String id = rl.toString();

            if (PLAYER_ENTITY_ID.equals(id))
            {
                continue;
            }

            String name = MorphManager.INSTANCE.remap(id);

            if (this.factory.hasMorph(name))
            {
                this.addMorph(world, name);
            }
        }

        EntityMorph notch = new EntityMorph();
        CompoundTag tag = new CompoundTag();

        tag.putString("Name", "player");
        tag.putString("Username", "Notch");
        notch.fromNBT(tag);

        this.get("generic").add(new BlockMorph());
        this.get("generic").add(new ItemMorph());
        this.get("generic").add(new LabelMorph());
        this.get("generic").add(notch);

        /* Add categories to the main list */
        Iterator<MorphCategory> it = this.categoryMap.values().iterator();

        while (it.hasNext())
        {
            if (it.next().getMorphs().isEmpty())
            {
                it.remove();
            }
        }

        this.categories.addAll(this.categoryMap.values());
        this.categoryMap.clear();

        for (MorphCategory category : this.categories)
        {
            category.sort();
        }
    }

    protected boolean canBuild(Level world)
    {
        return world != null;
    }

    protected Iterable<ResourceLocation> entityIds()
    {
        return new ArrayList<ResourceLocation>(BuiltInRegistries.ENTITY_TYPE.keySet());
    }

    protected EntitySnapshot snapshot(Level world, String name)
    {
        ResourceLocation key = ResourceLocation.tryParse(name);

        if (key == null || !BuiltInRegistries.ENTITY_TYPE.containsKey(key))
        {
            return null;
        }

        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.get(key);
        Entity created = EntityUtils.createEntity(world, type);

        if (!(created instanceof LivingEntity living))
        {
            return null;
        }

        CompoundTag data = new CompoundTag();

        living.saveWithoutId(data);

        return new EntitySnapshot(living.getClass(), data);
    }

    /**
     * Add an entity morph to the morph list
     */
    protected void addMorph(Level world, String name)
    {
        try
        {
            EntityMorph morph = this.factory.morphFromName(name);
            EntitySnapshot entity = this.snapshot(world, name);

            if (entity == null)
            {
                Metamorph.LOGGER.warn("Couldn't add morph {}, because it's null!", name);

                return;
            }

            morph.name = name;

            String category = MetamorphCategories.getCategory(name, entity.type);

            EntityUtils.stripEntityNBT(entity.data);
            morph.setEntityData(entity.data);

            this.get(category).add(morph);
        }
        catch (Exception e)
        {
            Metamorph.LOGGER.warn("An error occured during insertion of " + name + " morph!", e);
        }
    }

    /**
     * Get a temporary category
     */
    private MorphCategory get(String name)
    {
        MorphCategory cat = this.categoryMap.get(name);

        if (cat == null)
        {
            this.categoryMap.put(name, cat = new MorphCategory(this, name));
        }

        return cat;
    }

    public List<String> getCategoryTitles()
    {
        List<String> titles = new ArrayList<String>();

        for (MorphCategory category : this.categories)
        {
            titles.add(category.title);
        }

        return titles;
    }

    @Override
    public void reset()
    {
        this.categories.clear();
    }
}
