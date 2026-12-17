package mchorse.metamorph.util;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

import java.util.UUID;

public final class GameProfileNbt
{
    private GameProfileNbt()
    {}

    public static CompoundTag writeGameProfile(CompoundTag tag, GameProfile profile)
    {
        if (profile.getName() != null && !profile.getName().isEmpty())
        {
            tag.putString("Name", profile.getName());
        }

        if (profile.getId() != null)
        {
            tag.putUUID("Id", profile.getId());
        }

        if (!profile.getProperties().isEmpty())
        {
            CompoundTag properties = new CompoundTag();

            for (String key : profile.getProperties().keySet())
            {
                ListTag list = new ListTag();

                for (Property property : profile.getProperties().get(key))
                {
                    CompoundTag entry = new CompoundTag();

                    entry.putString("Value", property.value());

                    if (property.hasSignature())
                    {
                        entry.putString("Signature", property.signature());
                    }

                    list.add(entry);
                }

                properties.put(key, list);
            }

            tag.put("Properties", properties);
        }

        return tag;
    }

    public static GameProfile readGameProfile(CompoundTag tag)
    {
        String name = null;
        UUID uuid = null;

        if (tag.contains("Name", Tag.TAG_STRING))
        {
            name = tag.getString("Name");
        }

        if (tag.hasUUID("Id"))
        {
            uuid = tag.getUUID("Id");
        }

        try
        {
            GameProfile profile = new GameProfile(uuid, name);

            if (tag.contains("Properties", Tag.TAG_COMPOUND))
            {
                CompoundTag properties = tag.getCompound("Properties");

                for (String key : properties.getAllKeys())
                {
                    ListTag list = properties.getList(key, Tag.TAG_COMPOUND);

                    for (int i = 0; i < list.size(); i++)
                    {
                        CompoundTag entry = list.getCompound(i);
                        String value = entry.getString("Value");

                        if (entry.contains("Signature", Tag.TAG_STRING))
                        {
                            profile.getProperties().put(key, new Property(key, value, entry.getString("Signature")));
                        }
                        else
                        {
                            profile.getProperties().put(key, new Property(key, value));
                        }
                    }
                }
            }

            return profile;
        }
        catch (Throwable t)
        {
            return null;
        }
    }
}
