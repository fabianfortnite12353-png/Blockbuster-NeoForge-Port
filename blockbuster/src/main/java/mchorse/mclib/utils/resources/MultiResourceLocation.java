package mchorse.mclib.utils.resources;

import com.google.common.base.Objects;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

public class MultiResourceLocation extends ResourceLocation implements IWritableLocation<MultiResourceLocation>
{
    public List<FilteredResourceLocation> children = new ArrayList<FilteredResourceLocation>();

    private int id = -1;

    public MultiResourceLocation(String resourceName)
    {
        this();
        this.children.add(new FilteredResourceLocation(RLUtils.create(resourceName)));
    }

    public MultiResourceLocation(String resourceDomainIn, String resourcePathIn)
    {
        this();
        this.children.add(new FilteredResourceLocation(RLUtils.create(resourceDomainIn, resourcePathIn)));
    }

    public static MultiResourceLocation from(Tag nbt)
    {
        ListTag list = nbt instanceof ListTag ? (ListTag) nbt : null;

        if (list == null || list.isEmpty())
        {
            return null;
        }

        MultiResourceLocation multi = new MultiResourceLocation();

        try
        {
            multi.fromNbt(nbt);

            return multi;
        }
        catch (Exception e)
        {}

        return null;
    }

    public static MultiResourceLocation from(JsonElement element)
    {
        JsonArray list = element.isJsonArray() ? (JsonArray) element : null;

        if (list == null || list.size() == 0)
        {
            return null;
        }

        MultiResourceLocation multi = new MultiResourceLocation();

        try
        {
            multi.fromJson(element);

            return multi;
        }
        catch (Exception e)
        {}

        return null;
    }

    public static final String NAMESPACE = "mclib";

    /** Path prefix the composite is bound under (see {@link #toIdentifier()}). */
    public static final String PREFIX = "multiskin/";

    public MultiResourceLocation()
    {
        /* This needed so there would less chances to match with an
         * actual ResourceLocation */
        super("it_would_be_very_ironic", "if_this_would_match_with_regular_rls");
    }

    public void recalculateId()
    {
        this.id = MultiResourceLocationManager.getId(this);
    }

    /** The registration id, computed on first use. {@code -1} when empty. */
    public int getId()
    {
        if (this.id < 0)
        {
            this.recalculateId();
        }

        return this.id;
    }

    @Override
    public net.minecraft.resources.ResourceLocation toIdentifier()
    {
        return net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(NAMESPACE, PREFIX + this.getId());
    }

    @Override
    public String getResourceDomain()
    {
        return this.children.isEmpty() ? "" : this.children.get(0).path.getResourceDomain();
    }

    @Override
    public String getResourcePath()
    {
        return this.children.isEmpty() ? "" : this.children.get(0).path.getResourcePath();
    }

    @Override
    public String toString()
    {
        return this.getResourceDomain() + ":" + this.getResourcePath();
    }

    @Override
    public boolean equals(Object obj)
    {
        if (obj instanceof MultiResourceLocation)
        {
            MultiResourceLocation multi = (MultiResourceLocation) obj;

            return Objects.equal(this.children, multi.children);
        }

        return super.equals(obj);
    }

    @Override
    public int hashCode()
    {
        if (this.id < 0)
        {
            this.recalculateId();
        }

        return this.id;
    }

    @Override
    public void fromNbt(Tag nbt) throws Exception
    {
        ListTag list = (ListTag) nbt;

        for (int i = 0; i < list.size(); i++)
        {
            FilteredResourceLocation location = FilteredResourceLocation.from(list.get(i));

            if (location != null)
            {
                this.children.add(location);
            }
        }
    }

    @Override
    public void fromJson(JsonElement element) throws Exception
    {
        JsonArray array = (JsonArray) element;

        for (int i = 0; i < array.size(); i++)
        {
            FilteredResourceLocation location = FilteredResourceLocation.from(array.get(i));

            if (location != null)
            {
                this.children.add(location);
            }
        }
    }

    @Override
    public Tag writeNbt()
    {
        ListTag list = new ListTag();

        for (FilteredResourceLocation child : this.children)
        {
            Tag tag = child.writeNbtCompound();

            if (tag != null)
            {
                list.add(tag);
            }
        }

        return list;
    }

    @Override
    public JsonElement writeJson()
    {
        JsonArray array = new JsonArray();

        for (FilteredResourceLocation child : this.children)
        {
            JsonElement element = child.writeJson();

            if (element != null)
            {
                array.add(element);
            }
        }

        return array;
    }

    @Override
    public MultiResourceLocation copy()
    {
        MultiResourceLocation newMulti = new MultiResourceLocation();

        for (FilteredResourceLocation child : this.children)
        {
            newMulti.children.add(child.copy());
        }

        return newMulti;
    }
}
