package mchorse.metamorph.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.reflect.TypeToken;
import com.mojang.blaze3d.vertex.PoseStack;
import mchorse.mclib.utils.AtomicWrite;
import mchorse.mclib.utils.JsonUtils;
import mchorse.mclib.utils.PastCopies;
import mchorse.metamorph.Metamorph;
import mchorse.metamorph.capabilities.render.EntitySelector;
import mchorse.metamorph.capabilities.render.EntitySelectorAdapter;
import mchorse.metamorph.capabilities.render.ModelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import java.io.File;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

public class EntityModelHandler
{
    /** Shared list of entity selectors (loaded from selectors.json). */
    public static final List<EntitySelector> selectors = new ArrayList<EntitySelector>();

    public static EntityModelHandler INSTANCE;

    /** Pretty-printing Gson with the selector adapter. */
    public final Gson entitySelector;

    /** Per-entity model-renderer attachment (client-only). */
    private final Map<LivingEntity, ModelRenderer> renderers = new WeakHashMap<LivingEntity, ModelRenderer>();

    /** Re-entrancy guard for {@link #renderEntity}. */
    public Entity currentRendering;

    private static final Type SELECTOR_LIST = new TypeToken<List<EntitySelector>>() {}.getType();

    public EntityModelHandler()
    {
        GsonBuilder gson = new GsonBuilder();

        gson.registerTypeAdapter(EntitySelector.class, new EntitySelectorAdapter());
        gson.setPrettyPrinting();

        this.entitySelector = gson.create();
    }

    public ModelRenderer get(LivingEntity entity)
    {
        return this.renderers.get(entity);
    }

    public ModelRenderer getOrCreate(LivingEntity entity)
    {
        return this.renderers.computeIfAbsent(entity, (e) -> new ModelRenderer());
    }

    public void updateEntities(Iterable<? extends Entity> entities)
    {
        if (entities == null || !Metamorph.opEntitySelector.get())
        {
            return;
        }

        for (Entity entity : entities)
        {
            if (entity instanceof LivingEntity)
            {
                this.getOrCreate((LivingEntity) entity).update((LivingEntity) entity);
            }
        }
    }

    public boolean renderEntity(LivingEntity entity, double x, double y, double z,
        PoseStack matrices, MultiBufferSource consumers, int light, float partialTicks)
    {
        if (!Metamorph.opEntitySelector.get() || this.currentRendering != null)
        {
            return false;
        }

        ModelRenderer cap = this.getOrCreate(entity);

        if (!cap.canRender())
        {
            return false;
        }

        this.currentRendering = entity;

        boolean cancel = cap.render(entity, x, y, z, matrices, consumers, light, partialTicks);

        this.currentRendering = null;

        return cancel;
    }

    public void loadSelectors(File selectorsFile)
    {
        if (selectorsFile == null || !selectorsFile.exists())
        {
            this.selectorsUnreadable = false;

            return;
        }

        try
        {
            String json = new String(Files.readAllBytes(selectorsFile.toPath()), StandardCharsets.UTF_8);
            List<EntitySelector> loaded = this.entitySelector.fromJson(json, SELECTOR_LIST);

            selectors.clear();

            if (loaded != null)
            {
                for (EntitySelector selector : loaded)
                {
                    if (selector != null)
                    {
                        selectors.add(selector);
                    }
                }
            }

            ModelRenderer.selectorsUpdate = System.currentTimeMillis();
            this.selectorsUnreadable = false;
        }
        catch (Exception e)
        {
            this.selectorsUnreadable = true;

            Metamorph.LOGGER.error("Could not read entity selectors from " + selectorsFile
                + " - saving is disabled for this session so the file is not replaced with an empty list.", e);
        }
    }

    public boolean selectorsUnreadable;

    public void saveSelectors(File selectorsFile)
    {
        if (this.selectorsUnreadable && selectorsFile != null && selectorsFile.exists())
        {
            return;
        }

        try
        {
            selectorsFile.getParentFile().mkdirs();

            JsonElement element = this.entitySelector.toJsonTree(selectors, SELECTOR_LIST);

            PastCopies.rotate(selectorsFile, ".json");
            AtomicWrite.writeString(selectorsFile, JsonUtils.jsonToPretty(element));
        }
        catch (Exception e)
        {
            Metamorph.LOGGER.warn("Failed to save entity selectors to " + selectorsFile, e);
        }
    }

    /** Serialize the current selector list to a pretty JSON string. */
    public String toJson()
    {
        return JsonUtils.jsonToPretty(this.entitySelector.toJsonTree(selectors, SELECTOR_LIST));
    }

    public List<EntitySelector> fromJson(String json)
    {
        List<EntitySelector> loaded = this.entitySelector.fromJson(json, SELECTOR_LIST);

        return loaded == null ? new ArrayList<EntitySelector>() : loaded;
    }
}
