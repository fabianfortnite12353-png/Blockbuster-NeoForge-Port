package mchorse.blockbuster.commands.model;

import mchorse.blockbuster.api.ModelPack;
import mchorse.blockbuster.api.loaders.lazy.IModelLazyLoader;
import mchorse.blockbuster.api.loaders.lazy.ModelLazyLoaderJSON;
import mchorse.blockbuster.api.loaders.lazy.ModelLazyLoaderOBJ;
import mchorse.blockbuster.api.loaders.lazy.ModelLazyLoaderVOX;
import mchorse.mclib.utils.resources.RLUtils;
import mchorse.mclib.utils.resources.ResourceLocation;

import java.io.File;

public final class ModelReportBuilder
{
    private ModelReportBuilder()
    {}

    public static String buildReport(File models, ModelPack pack, ITextureRegistryOps ops)
    {
        StringBuilder output = new StringBuilder();

        output.append("Models folder skins report:\n\n");

        processRecursively(output, models, "", "", false, pack, ops);

        return output.toString().trim();
    }

    private static void processRecursively(StringBuilder output, File models, String prefix, String indent, boolean isModel, ModelPack pack, ITextureRegistryOps ops)
    {
        if (!models.isDirectory())
        {
            return;
        }

        File[] files = models.listFiles();

        if (files == null)
        {
            return;
        }

        for (File file : files)
        {
            if (!file.isFile())
            {
                continue;
            }

            String name = file.getName();
            String aux = "";
            boolean obj = name.endsWith(".obj");
            boolean vox = name.endsWith(".vox");

            if (!isModel && (obj || name.equals("model.json") || vox))
            {
                IModelLazyLoader loader = pack == null ? null : pack.models.get(prefix);

                if (loader instanceof ModelLazyLoaderOBJ && obj)
                {
                    isModel = true;
                    aux += ", loaded OBJ";
                }
                else if (loader instanceof ModelLazyLoaderVOX && vox)
                {
                    isModel = true;
                    aux += ", loaded VOX";
                }
                else if (loader != null && loader.getClass() == ModelLazyLoaderJSON.class)
                {
                    isModel = true;
                    aux += ", loaded JSON";
                }
            }

            if (name.endsWith(".png") || name.endsWith(".jpg") || name.endsWith(".jpeg") || name.endsWith(".gif"))
            {
                ResourceLocation location = RLUtils.create("b.a:" + (prefix.isEmpty() ? "" : prefix + "/") + name);

                switch (ops.reportStatus(location))
                {
                    case MISSING:
                        aux += ", loaded but missing";
                        break;
                    case LOADED:
                        aux += ", loaded";
                        break;
                    default:
                        break;
                }
            }

            output.append(indent);
            output.append(name);
            output.append(aux);
            output.append("\n");
        }

        for (File file : files)
        {
            if (!file.isDirectory())
            {
                continue;
            }

            output.append(indent);
            output.append(file.getName());
            output.append("/\n");
            processRecursively(output, file, prefix.isEmpty() ? file.getName() : prefix + "/" + file.getName(), indent + "    ", isModel, pack, ops);
        }
    }
}
