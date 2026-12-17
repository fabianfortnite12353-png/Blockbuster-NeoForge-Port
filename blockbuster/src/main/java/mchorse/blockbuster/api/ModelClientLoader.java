package mchorse.blockbuster.api;

import java.util.Map;
import java.util.concurrent.Executor;

import mchorse.blockbuster.api.formats.IMeshes;
import mchorse.blockbuster.api.loaders.lazy.IModelLazyLoader;
import mchorse.blockbuster.api.loaders.lazy.ModelLazyLoaderVOX;
import mchorse.blockbuster.client.model.ModelCustom;
import mchorse.blockbuster.client.model.parsing.ModelExtrudedLayer;
import mchorse.blockbuster.client.model.parsing.ModelParser;
import net.minecraft.client.Minecraft;

public final class ModelClientLoader
{
    private static Executor renderThread = defaultRenderThread();

    private ModelClientLoader()
    {}

    public static void setRenderThread(Executor executor)
    {
        renderThread = executor == null ? defaultRenderThread() : executor;
    }

    public static ModelCustom loadClientModel(IModelLazyLoader loader, String key, Model model) throws Exception
    {
        /* GC the old model */
        final ModelCustom previous = ModelCustom.MODELS.get(key);

        renderThread.execute(() -> ModelExtrudedLayer.clearByModel(previous));

        Map<String, IMeshes> meshes = loader == null ? null : loader.getMeshes(key, model);

        if (meshes != null)
        {
            for (String limb : meshes.keySet())
            {
                if (!model.limbs.containsKey(limb))
                {
                    model.addLimb(limb);
                }
            }
        }

        try
        {
            if (!model.model.isEmpty())
            {
                return ModelParser.parse(key, model, model.model, meshes);
            }

            return ModelParser.parse(key, model, ModelCustom.class, meshes);
        }
        finally
        {
            if (loader instanceof ModelLazyLoaderVOX)
            {
                ((ModelLazyLoaderVOX) loader).clearCachedDocument();
            }
        }
    }

    private static Executor defaultRenderThread()
    {
        return task ->
        {
            Minecraft mc = Minecraft.getInstance();

            if (mc != null)
            {
                mc.execute(task);
            }
            else
            {
                task.run();
            }
        };
    }
}
