package mchorse.blockbuster.client.model.parsing;

import mchorse.blockbuster.api.Model;
import mchorse.blockbuster.api.ModelLimb;
import mchorse.blockbuster.api.ModelTransform;
import mchorse.blockbuster.api.formats.IMeshes;
import mchorse.blockbuster.api.formats.obj.MeshesOBJ;
import mchorse.blockbuster.api.formats.vox.MeshesVOX;
import mchorse.blockbuster.client.model.ModelCustom;
import mchorse.blockbuster.client.model.ModelCustomRenderer;
import mchorse.blockbuster.client.model.ModelOBJRenderer;
import mchorse.blockbuster.client.model.ModelVoxRenderer;

public final class MeshRendererFactory
{
    private MeshRendererFactory()
    {
    }

    public static ModelCustomRenderer create(IMeshes meshes, Model data, ModelCustom model, ModelLimb limb, ModelTransform transform)
    {
        if (meshes instanceof MeshesOBJ)
        {
            if (!data.providesObj)
            {
                return null;
            }

            return new ModelOBJRenderer(model, limb, transform, (MeshesOBJ) meshes);
        }

        if (meshes instanceof MeshesVOX)
        {
            MeshesVOX vox = (MeshesVOX) meshes;

            vox.build();

            return new ModelVoxRenderer(model, limb, transform, vox);
        }

        return null;
    }
}
