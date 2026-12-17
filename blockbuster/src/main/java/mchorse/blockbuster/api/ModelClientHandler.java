package mchorse.blockbuster.api;

import java.util.concurrent.Executor;

import mchorse.blockbuster.api.loaders.lazy.IModelLazyLoader;
import mchorse.blockbuster.client.model.ModelCustom;
import mchorse.blockbuster.client.model.parsing.ModelExtrudedLayer;
import net.minecraft.client.Minecraft;

public class ModelClientHandler extends ModelHandler
{
    private Executor renderThread = defaultRenderThread();

    public void setRenderThread(Executor executor)
    {
        this.renderThread = executor == null ? defaultRenderThread() : executor;
    }

    @Override
    public void addModel(String key, IModelLazyLoader loader) throws Exception
    {
        super.addModel(key, loader);

        ModelCustom.MODELS.put(key, ModelClientLoader.loadClientModel(loader, key, this.models.get(key)));
    }

    @Override
    protected void addMorph(String key, Model model)
    {
        if (morphSection != null)
        {
            morphSection.add(key, model, true);
        }
    }

    @Override
    public void removeModel(String key)
    {
        super.removeModel(key);

        final ModelCustom model = ModelCustom.MODELS.remove(key);

        if (model == null)
        {
            return;
        }

        this.renderThread.execute(() ->
        {
            model.delete();
            ModelExtrudedLayer.clearByModel(model);
        });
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
