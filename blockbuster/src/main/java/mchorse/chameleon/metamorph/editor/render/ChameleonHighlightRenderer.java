package mchorse.chameleon.metamorph.editor.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import mchorse.chameleon.lib.data.model.ModelBone;
import mchorse.chameleon.lib.data.model.ModelCube;
import mchorse.chameleon.lib.data.model.ModelQuad;
import mchorse.chameleon.lib.data.model.ModelVertex;
import mchorse.chameleon.lib.render.ChameleonPostRenderer;
import mchorse.chameleon.lib.render.IChameleonRenderProcessor;
import mchorse.chameleon.lib.utils.MatrixStack;
import mchorse.mclib.client.Draw;
import mchorse.mclib.client.gui.framework.elements.input.GuiTransformations;
import mchorse.mclib.client.render.RenderingUtilsClient;
import mchorse.mclib.utils.MatrixUtils;
import mchorse.mclib.utils.RenderingUtils;
import net.minecraft.client.renderer.GameRenderer;
import org.joml.Matrix4f;

import javax.vecmath.Matrix4d;
import javax.vecmath.Vector3d;
import javax.vecmath.Vector4f;

public class ChameleonHighlightRenderer implements IChameleonRenderProcessor
{
    private static final float[] COLOR = {0F, 0.5F, 1F, 0.33F};

    private String boneName;
    private Vector4f vertex = new Vector4f();

    private com.mojang.blaze3d.vertex.PoseStack matrices;

    public void setBoneName(String boneName)
    {
        this.boneName = boneName;
    }

    public void setMatrices(com.mojang.blaze3d.vertex.PoseStack matrices)
    {
        this.matrices = matrices;
    }

    @Override
    public boolean renderBone(VertexConsumer builder, MatrixStack stack, ModelBone bone)
    {
        if (this.matrices == null || !bone.id.equals(this.boneName))
        {
            return false;
        }

        try
        {
            Tesselator tessellator = Tesselator.getInstance();
            RenderSystem.setShader(GameRenderer::getPositionColorShader);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();

            BufferBuilder buffer = tessellator.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);

            for (ModelCube cube : bone.cubes)
            {
                this.renderCubeForHighlight(buffer, stack, cube);
            }

            com.mojang.blaze3d.vertex.MeshData mesh = buffer.build();

            if (mesh != null)
            {
                com.mojang.blaze3d.vertex.BufferUploader.drawWithShader(mesh);
            }
        }
        catch (Exception e)
        {
        }

        this.matrices.pushPose();

        try
        {
            ChameleonPostRenderer.multiplyMatrix(stack, bone, this.matrices);

            if (GuiTransformations.GuiStaticTransformOrientation.getOrientation() == GuiTransformations.TransformOrientation.GLOBAL)
            {
                Vector3d rotation = new Vector3d(bone.current.rotation);
                rotation.x = Math.toRadians(rotation.x);
                rotation.y = Math.toRadians(rotation.y);
                rotation.z = Math.toRadians(rotation.z);

                this.revertRotationScale(rotation, new Vector3d(bone.current.scale));
            }

            Draw.axis(this.matrices, 0.25F * 1.5F);
        }
        finally
        {
            this.matrices.popPose();
        }

        return true;
    }

    private void revertRotationScale(Vector3d rotation, Vector3d scale)
    {
        javax.vecmath.Matrix4f transform = MatrixUtils.getRotationMatrix(
            (float) rotation.x, (float) rotation.y, (float) rotation.z, MatrixUtils.RotationOrder.XYZ);

        transform.m00 *= scale.x;
        transform.m10 *= scale.x;
        transform.m20 *= scale.x;
        transform.m01 *= scale.y;
        transform.m11 *= scale.y;
        transform.m21 *= scale.y;
        transform.m02 *= scale.z;
        transform.m12 *= scale.z;
        transform.m22 *= scale.z;

        RenderingUtilsClient.multiply(this.matrices,
            RenderingUtils.revertRotationScale(new Matrix4d(transform)));
    }

    private void renderCubeForHighlight(BufferBuilder builder, MatrixStack stack, ModelCube cube)
    {
        Matrix4f pose = this.matrices.last().pose();

        stack.push();
        stack.moveToCubePivot(cube);
        stack.rotateCube(cube);
        stack.moveBackFromCubePivot(cube);

        for (ModelQuad quad : cube.quads)
        {
            for (ModelVertex vertex : quad.vertices)
            {
                this.vertex.set(vertex.position);
                this.vertex.w = 1;
                stack.getModelMatrix().transform(this.vertex);

                builder.addVertex(pose, this.vertex.getX(), this.vertex.getY(), this.vertex.getZ())
                    .setColor(COLOR[0], COLOR[1], COLOR[2], COLOR[3]);
            }
        }

        stack.pop();
    }
}
