package mchorse.metamorph.api;

import mchorse.metamorph.api.abilities.IAbility;
import mchorse.metamorph.api.abilities.IAction;
import mchorse.metamorph.api.abilities.IAttackAbility;
import mchorse.metamorph.api.creative.MorphList;
import mchorse.metamorph.api.creative.sections.UserSection;
import mchorse.metamorph.Metamorph;
import mchorse.metamorph.api.morphs.AbstractMorph;
import mchorse.metamorph.api.morphs.ForeignMorph;
import mchorse.vanilla_pack.MetamorphSection;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

public class MorphManager
{
    /**
     * Default morph manager
     */
    public static final MorphManager INSTANCE = new MorphManager();

    /**
     * Registered abilities
     */
    public Map<String, IAbility> abilities = new HashMap<String, IAbility>();

    /**
     * Registered actions
     */
    public Map<String, IAction> actions = new HashMap<String, IAction>();

    /**
     * Registered attacks
     */
    public Map<String, IAttackAbility> attacks = new HashMap<String, IAttackAbility>();

    /**
     * Registered morph factories
     */
    public List<IMorphFactory> factories = new ArrayList<IMorphFactory>();

    /**
     * Active morph settings from JSON config
     */
    public Map<String, MorphSettings> activeSettings = new HashMap<String, MorphSettings>();

    public Set<String> activeBlacklist = new TreeSet<String>();

    /**
     * Active morph ID remapper
     */
    public Map<String, String> activeMap = new HashMap<String, String>();

    public final Set<String> reportedForeign = new HashSet<String>();

    public final MorphList list = new MorphList();

    /**
     * Check whether morph by the given name is blacklisted
     */
    public static boolean isBlacklisted(String name)
    {
        return INSTANCE.activeBlacklist.contains(name);
    }

    /**
     * Set currently used morph ID blacklist
     */
    public void setActiveBlacklist(Level world, Set<String> blacklist)
    {
        this.activeBlacklist.clear();
        this.activeBlacklist.addAll(blacklist);

        MetamorphSection section = this.list.getSection(MetamorphSection.class);

        if (section != null && world != null)
        {
            section.reset();
            section.update(world);
        }
    }

    /**
     * Set currently used morph settings
     */
    public void setActiveSettings(Map<String, MorphSettings> settings)
    {
        Map<String, MorphSettings> newSettings = new HashMap<String, MorphSettings>();

        for (Map.Entry<String, MorphSettings> entry : settings.entrySet())
        {
            String key = entry.getKey();
            MorphSettings setting = this.activeSettings.get(key);

            if (setting == null)
            {
                setting = entry.getValue();
            }
            else
            {
                setting.copy(entry.getValue());
            }

            newSettings.put(key, setting);
        }

        this.activeSettings = newSettings;
    }

    /**
     * Set current morph ID remapper
     */
    public void setActiveMap(Map<String, String> map)
    {
        this.activeMap.clear();
        this.activeMap.putAll(map);
    }

    /**
     * That's a singleton, boy!
     */
    private MorphManager()
    {}

    /**
     * Register all morph factories (in reverse registration order)
     */
    public void register()
    {
        this.list.register(new UserSection("user"));

        for (int i = this.factories.size() - 1; i >= 0; i--)
        {
            this.factories.get(i).register(this);
        }
    }

    /**
     * Checks if manager has given morph by ID.
     */
    public boolean hasMorph(String name)
    {
        name = this.remap(name);

        if (isBlacklisted(name))
        {
            return false;
        }

        for (int i = this.factories.size() - 1; i >= 0; i--)
        {
            if (this.factories.get(i).hasMorph(name))
            {
                return true;
            }
        }

        return false;
    }

    public AbstractMorph morphFromNBT(CompoundTag tag)
    {
        if (tag == null)
        {
            return null;
        }

        if (tag.contains("Name"))
        {
            tag.putString("Name", this.remap(tag.getString("Name")));
        }

        String name = tag.getString("Name");

        if (isBlacklisted(name))
        {
            return null;
        }

        for (int i = this.factories.size() - 1; i >= 0; i--)
        {
            if (this.factories.get(i).hasMorph(name))
            {
                AbstractMorph morph = this.factories.get(i).getMorphFromNBT(tag);

                if (morph != null)
                {
                    this.applySettings(morph);

                    return morph;
                }
            }
        }

        return this.foreignMorph(tag, name);
    }

    protected AbstractMorph foreignMorph(CompoundTag tag, String name)
    {
        if (name == null || name.isEmpty())
        {
            return null;
        }

        if (this.factories.isEmpty())
        {
            return null;
        }

        if (this.reportedForeign.add(name))
        {
            Metamorph.LOGGER.warn("Unknown morph type \"{}\" - no registered factory claims it (is the mod that provides it installed?). Keeping its NBT verbatim so it survives a load/save cycle.", name);
        }

        ForeignMorph morph = new ForeignMorph();

        morph.fromNBT(tag);

        return morph;
    }

    /**
     * Apply morph settings on a given morph
     */
    public void applySettings(AbstractMorph morph)
    {
        morph.setActiveSettings(this.activeSettings.get(morph.name));
    }

    /**
     * Get morph name from the entity
     */
    public String morphNameFromEntity(Entity entity)
    {
        return BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString();
    }

    /**
     * Remap morph name
     */
    public String remap(String name)
    {
        String remapped = this.activeMap.get(name);

        return remapped == null ? name : remapped;
    }
}
