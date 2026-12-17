package mchorse.chameleon.lib.render;

import com.mojang.blaze3d.vertex.VertexConsumer;
import mchorse.chameleon.lib.data.model.Model;
import mchorse.chameleon.lib.data.model.ModelBone;
import mchorse.chameleon.lib.utils.MatrixStack;

public class ChameleonRenderer
{
    private static final MatrixStack MATRIX_STACK = new MatrixStack();
    private static final ChameleonCubeRenderer CUBE_RENDERER = new ChameleonCubeRenderer();
    private static final ChameleonPostRenderer POST_RENDERER = new ChameleonPostRenderer();
    private static final ChameleonAxisRenderer AXIS_RENDERER = new ChameleonAxisRenderer();

    /* Specific utility methods */

    public static void render(Model model, com.mojang.blaze3d.vertex.PoseStack matrices, VertexConsumer builder, int light, int overlay)
    {
        CUBE_RENDERER.setup(matrices, light, overlay);

        processRenderModel(CUBE_RENDERER, builder, MATRIX_STACK, model);
    }

    public static boolean postRender(Model model, String boneName, com.mojang.blaze3d.vertex.PoseStack matrices)
    {
        POST_RENDERER.setBoneName(boneName);
        POST_RENDERER.setMatrices(matrices);

        /* Vertex consumer isn't used in this render processor, but just in case */
        return processRenderModel(POST_RENDERER, null, MATRIX_STACK, model);
    }

    /* Generic render methods */

    public static boolean processRenderModel(IChameleonRenderProcessor renderProcessor, VertexConsumer builder, MatrixStack stack, Model model)
    {
        for (ModelBone bone : model.bones)
        {
            if (processRenderRecursively(renderProcessor, builder, stack, bone))
            {
                return true;
            }
        }

        return false;
    }

    /**
     * Apply the render processor, recursively
     */
    private static boolean processRenderRecursively(IChameleonRenderProcessor renderProcessor, VertexConsumer builder, MatrixStack stack, ModelBone bone)
    {
        stack.push();
        stack.translateBone(bone);
        stack.moveToBonePivot(bone);
        stack.rotateBone(bone);
        stack.scaleBone(bone);
        stack.moveBackFromBonePivot(bone);

        if (bone.visible)
        {
            if (renderProcessor.renderBone(builder, stack, bone))
            {
                stack.pop();

                return true;
            }

            for (ModelBone childBone : bone.children)
            {
                if (processRenderRecursively(renderProcessor, builder, stack, childBone))
                {
                    stack.pop();

                    return true;
                }
            }
        }

        stack.pop();

        return false;
    }
}
