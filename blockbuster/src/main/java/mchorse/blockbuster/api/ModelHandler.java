package mchorse.blockbuster.api;

import mchorse.blockbuster.api.loaders.lazy.IModelLazyLoader;

import java.util.HashMap;
import java.util.Map;

public class ModelHandler
{
    public static long lastUpdate;

    public static IModelMorphSection morphSection;

    /**
     * Cached models, loaded from the pack's lazy loaders.
     */
    public Map<String, Model> models = new HashMap<String, Model>();

    /**
     * Actors pack from which ModelHandler loads its models.
     */
    public ModelPack pack;

    /**
     * Load user and default provided models into the model map.
     */
    public void loadModels(ModelPack pack, boolean force)
    {
        pack.reload();

        /* Load user provided models */
        for (Map.Entry<String, IModelLazyLoader> entry : (force ? pack.models : pack.changed).entrySet())
        {
            IModelLazyLoader loader = entry.getValue();

            try
            {
                if (force)
                {
                    this.removeModel(entry.getKey());
                }

                this.addModel(entry.getKey(), loader);
            }
            catch (Exception e)
            {
                e.printStackTrace();
                System.out.println("Error happened with " + entry.getKey());
            }
        }

        /* Remove unloaded models */
        for (String key : pack.removed)
        {
            this.removeModel(key);
        }

        lastUpdate = System.currentTimeMillis();
    }

    /**
     * Add model to the model handler
     */
    public void addModel(String key, IModelLazyLoader loader) throws Exception
    {
        Model model = loader.loadModel(key);

        this.models.put(key, model);
        this.addMorph(key, model);
    }

    protected void addMorph(String key, Model model)
    {
        if (morphSection != null)
        {
            morphSection.add(key, model, false);
        }
    }

    /**
     * Remove model from the model handler
     */
    public void removeModel(String key)
    {
        Model model = this.models.remove(key);

        if (model != null && morphSection != null)
        {
            morphSection.remove(key);
        }
    }
}
