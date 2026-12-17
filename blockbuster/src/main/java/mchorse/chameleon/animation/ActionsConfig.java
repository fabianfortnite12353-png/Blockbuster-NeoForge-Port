package mchorse.chameleon.animation;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;

public class ActionsConfig
{
    public Map<String, ActionConfig> actions = new HashMap<String, ActionConfig>();

    @Override
    public boolean equals(Object obj)
    {
        if (obj instanceof ActionsConfig)
        {
            ActionsConfig config = (ActionsConfig) obj;

            return Objects.equals(this.actions, config.actions);
        }

        return super.equals(obj);
    }

    public void copy(ActionsConfig config)
    {
        this.actions.clear();
        this.actions.putAll(config.actions);
    }

    public void fromNBT(CompoundTag tag)
    {
        this.actions.clear();

        for (String key : tag.getAllKeys())
        {
            Tag base = tag.get(key);
            String newKey = this.toKey(key);
            ActionConfig config = new ActionConfig(newKey);

            config.fromNBT(base);
            this.actions.put(newKey, config);
        }
    }

    public CompoundTag toNBT()
    {
        return this.toNBT(new CompoundTag());
    }

    public CompoundTag toNBT(CompoundTag tag)
    {
        if (this.actions.isEmpty())
        {
            return null;
        }

        if (tag == null)
        {
            tag = new CompoundTag();
        }

        for (Map.Entry<String, ActionConfig> entry : this.actions.entrySet())
        {
            ActionConfig action = entry.getValue();
            String key = entry.getKey();

            if (!(key.equals(action.name) && action.isDefault()))
            {
                tag.put(key, action.toNBT());
            }
        }

        return tag;
    }

    /**
     * Get key for the action
     */
    public ActionConfig getConfig(String key)
    {
        ActionConfig output = this.actions.get(key);

        return output == null ? new ActionConfig(key) : output;
    }

    public String toKey(String key)
    {
        return key.replaceAll("([a-z])([A-Z])", "$1_$2").toLowerCase();
    }
}
