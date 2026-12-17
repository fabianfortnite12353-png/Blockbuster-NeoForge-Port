package mchorse.chameleon.metamorph.editor.render;

import mchorse.chameleon.lib.data.model.ModelBone;
import mchorse.chameleon.lib.data.model.ModelCube;
import mchorse.chameleon.lib.data.model.ModelQuad;
import mchorse.chameleon.lib.data.model.ModelVertex;
import mchorse.chameleon.lib.render.IChameleonRenderProcessor;
import mchorse.chameleon.lib.utils.MatrixStack;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import javax.vecmath.Vector4f;

public class ChameleonStencilRenderer implements IChameleonRenderProcessor
{
    public interface StencilConsumers
    {
        VertexConsumer flushAndGet();
    }

    private List<String> bones;
    private StencilConsumers consumers;
    private com.mojang.blaze3d.vertex.PoseStack matrices;
    private int light;
    private int overlay;

    private Vector4f vertex = new Vector4f();
    private float r;
    private float g;
    private float b;
    private float a;

    public void setBones(List<String> bones)
    {
        this.bones = bones;
    }

    public void setup(StencilConsumers consumers, com.mojang.blaze3d.vertex.PoseStack matrices, int light, int overlay)
    {
        this.consumers = consumers;
        this.matrices = matrices;
        this.light = light;
        this.overlay = overlay;
    }

    @Override
    public boolean renderBone(VertexConsumer builder, MatrixStack stack, ModelBone bone)
    {
        if (this.consumers == null || this.bones == null)
        {
            return false;
        }

        this.r = bone.color.r;
        this.g = bone.color.g;
        this.b = bone.color.b;
        this.a = bone.color.a;

        VertexConsumer consumer = this.consumers.flushAndGet();

        this.stencilFunc(this.bones.indexOf(bone.id) + 1);

        for (ModelCube cube : bone.cubes)
        {
            this.renderCube(consumer, stack, cube);
        }

        return false;
    }

    private void stencilFunc(int index)
    {
        try
        {
            GL11.glStencilFunc(GL11.GL_ALWAYS, index, -1);
        }
        catch (Throwable t)
        {
            /* No GL context. */
        }
    }

    private void renderCube(VertexConsumer builder, MatrixStack stack, ModelCube cube)
    {
        com.mojang.blaze3d.vertex.PoseStack.Pose entry = this.matrices.last();
        Matrix4f pose = entry.pose();
        Matrix3f normalMatrix = entry.normal();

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

                builder.addVertex(pose, this.vertex.x, this.vertex.y, this.vertex.z)
                    .setColor(this.r, this.g, this.b, this.a)
                    .setUv(vertex.uv.x, vertex.uv.y)
                    .setOverlay(this.overlay)
                    .setLight(this.light)
                    .setNormal(entry, quad.normal.x, quad.normal.y, quad.normal.z);
            }
        }

        stack.pop();
    }
}
