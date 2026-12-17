package mchorse.blockbuster.fabric;

import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

public interface ModelLoadingPlugin
{
    List<ModelLoadingPlugin> QUEUE = new ArrayList<>();

    static void register(ModelLoadingPlugin plugin)
    {
        QUEUE.add(plugin);
    }

    void onInitializeModelLoader(Context context);

    interface Context
    {
        void addModels(ResourceLocation... models);
    }
}
