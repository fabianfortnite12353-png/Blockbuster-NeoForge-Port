package mchorse.metamorph.api.creative.sections;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import mchorse.mclib.utils.AtomicWrite;
import mchorse.mclib.utils.JsonUtils;
import mchorse.mclib.utils.PastCopies;
import mchorse.metamorph.Metamorph;
import mchorse.metamorph.api.MorphManager;
import mchorse.metamorph.api.creative.categories.AcquiredCategory;
import mchorse.metamorph.api.creative.categories.MorphCategory;
import mchorse.metamorph.api.creative.categories.RecentCategory;
import mchorse.metamorph.api.creative.categories.UserCategory;
import mchorse.metamorph.api.morphs.AbstractMorph;
import mchorse.blockbuster.fabric.FabricLoader;
import net.minecraft.nbt.TagParser;
import net.minecraft.world.level.Level;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

public class UserSection extends MorphSection
{
    public static Supplier<List<AbstractMorph>> acquiredMorphsSupplier = Collections::emptyList;

    public AcquiredCategory acquired;
    public RecentCategory recent;

    public boolean loaded = false;
    public List<UserCategory> global = new ArrayList<UserCategory>();

    /** {@code config/metamorph/list.json}; overridable for tests. */
    public File file;

    public UserSection(String title)
    {
        super(title);

        this.acquired = new AcquiredCategory(this, "acquired");
        this.recent = new RecentCategory(this, "recent");
        this.file = FabricLoader.getInstance().getConfigDir().resolve("metamorph").resolve("list.json").toFile();
    }

    @Override
    public void add(MorphCategory category)
    {
        super.add(category);

        if (category instanceof UserCategory)
        {
            this.global.add((UserCategory) category);
        }

        this.save();
    }

    @Override
    public void remove(MorphCategory category)
    {
        super.remove(category);

        if (category instanceof UserCategory)
        {
            this.global.remove(category);
        }

        this.save();
    }

    @Override
    public void update(Level world)
    {
        super.update(world);

        List<AbstractMorph> acquiredMorphs = acquiredMorphsSupplier.get();

        this.categories.clear();
        this.categories.add(this.acquired);
        this.categories.add(this.recent);
        this.acquired.setMorphs(acquiredMorphs == null ? Collections.emptyList() : acquiredMorphs);

        if (!this.loaded)
        {
            this.loaded = this.load();
        }

        this.categories.addAll(this.global);
    }

    @Override
    public void reset()
    {
        super.reset();

        if (this.loaded)
        {
            this.save();
            this.loaded = false;
        }

        this.categories.clear();
        this.acquired.setMorphs(Collections.emptyList());
        this.recent.clear();
        this.global.clear();
    }

    public boolean load()
    {
        File file = this.file;

        if (file == null || !file.exists())
        {
            return true;
        }

        try
        {
            List<UserCategory> categories = new ArrayList<UserCategory>();
            String content = new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
            JsonArray object = JsonParser.parseString(content).getAsJsonArray();
            int i = 0;

            for (JsonElement entry : object)
            {
                JsonObject cat = entry.getAsJsonObject();
                UserCategory category = new UserCategory(this, cat.get("title").getAsString());

                if (cat.has("hidden") && cat.get("hidden").isJsonPrimitive())
                {
                    category.hidden = cat.get("hidden").getAsBoolean();
                }

                if (cat.has("morphs"))
                {
                    for (JsonElement string : cat.get("morphs").getAsJsonArray())
                    {
                        try
                        {
                            AbstractMorph morph = MorphManager.INSTANCE.morphFromNBT(TagParser.parseTag(string.getAsString()));

                            if (morph != null)
                            {
                                category.add(morph);
                                i ++;
                            }
                        }
                        catch (Exception e)
                        {
                            e.printStackTrace();
                        }
                    }
                }

                categories.add(category);
            }

            System.out.println("Loading " + categories.size() + " categories with " + i + " morphs!");

            this.global = categories;

            return true;
        }
        catch (Exception e)
        {
            e.printStackTrace();

            Metamorph.LOGGER.error(
                "Could not read the morph library at '" + file + "'. Saving is disabled for this session so the "
                + "file is not replaced with an empty list - fix or move it and restart.", e);

            return false;
        }
    }

    public void save()
    {
        if (!this.loaded)
        {
            return;
        }

        JsonArray array = new JsonArray();
        int i = 0;

        for (UserCategory category : this.global)
        {
            JsonObject cat = new JsonObject();
            JsonArray morphs = new JsonArray();

            cat.addProperty("title", category.getTitle());
            cat.addProperty("hidden", category.hidden);
            cat.add("morphs", morphs);

            for (AbstractMorph morph : category.getMorphs())
            {
                if (morph != null)
                {
                    morphs.add(morph.toNBT().toString());

                    i ++;
                }
            }

            array.add(cat);
        }

        System.out.println("Saving " + array.size() + " categories with " + i + " morphs to list.json!");

        try
        {
            if (this.file != null)
            {
                File parent = this.file.getParentFile();

                if (parent != null)
                {
                    parent.mkdirs();
                }

                PastCopies.rotate(this.file, ".json");
                AtomicWrite.writeString(this.file, JsonUtils.jsonToPretty(array));
            }
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
    }
}
