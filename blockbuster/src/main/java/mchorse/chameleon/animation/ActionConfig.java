package mchorse.chameleon.animation;

import java.util.Objects;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;

public class ActionConfig
{
    public String name = "";
    public boolean clamp = true;
    public boolean reset = true;
    public float speed = 1;
    public float fade = 5;
    public int tick = 0;

    public ActionConfig()
    {}

    public ActionConfig(String name)
    {
        this.name = name;
    }

    @Override
    public boolean equals(Object obj)
    {
        if (obj instanceof ActionConfig)
        {
            ActionConfig config = (ActionConfig) obj;

            return Objects.equals(this.name, config.name)
                && this.clamp == config.clamp
                && this.reset == config.reset
                && this.speed == config.speed
                && this.fade == config.fade
                && this.tick == config.tick;
        }

        return super.equals(obj);
    }

    @Override
    public ActionConfig clone()
    {
        ActionConfig config = new ActionConfig(this.name);

        config.clamp = this.clamp;
        config.reset = this.reset;
        config.speed = this.speed;
        config.fade = this.fade;
        config.tick = this.tick;

        return config;
    }

    public void fromNBT(Tag base)
    {
        if (base instanceof CompoundTag)
        {
            CompoundTag tag = (CompoundTag) base;

            if (tag.contains("Name", Tag.TAG_STRING)) this.name = tag.getString("Name");
            if (tag.contains("Clamp", Tag.TAG_ANY_NUMERIC)) this.clamp = tag.getBoolean("Clamp");
            if (tag.contains("Reset", Tag.TAG_ANY_NUMERIC)) this.reset = tag.getBoolean("Reset");
            if (tag.contains("Speed", Tag.TAG_ANY_NUMERIC)) this.speed = tag.getFloat("Speed");
            if (tag.contains("Fade", Tag.TAG_ANY_NUMERIC)) this.fade = tag.getInt("Fade");
            if (tag.contains("Tick", Tag.TAG_ANY_NUMERIC)) this.tick = tag.getInt("Tick");
        }
        else if (base instanceof StringTag)
        {
            this.name = ((StringTag) base).getAsString();
        }
    }

    public Tag toNBT()
    {
        if (!this.name.isEmpty() && this.isDefault())
        {
            return StringTag.valueOf(this.name);
        }

        CompoundTag tag = new CompoundTag();

        if (!this.name.isEmpty()) tag.putString("Name", this.name);
        if (this.clamp != true) tag.putBoolean("Clamp", this.clamp);
        if (this.reset != true) tag.putBoolean("Reset", this.reset);
        if (this.speed != 1) tag.putFloat("Speed", this.speed);
        if (this.fade != 5) tag.putInt("Fade", (int) this.fade);
        if (this.tick != 0) tag.putInt("Tick", this.tick);

        return tag;
    }

    public boolean isDefault()
    {
        return this.clamp && this.reset && this.speed == 1 && this.fade == 5 && this.tick == 0;
    }
}
