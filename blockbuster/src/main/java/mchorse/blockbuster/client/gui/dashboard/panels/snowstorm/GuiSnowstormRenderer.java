package mchorse.blockbuster.client.gui.dashboard.panels.snowstorm;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import mchorse.blockbuster.client.particles.BedrockScheme;
import mchorse.blockbuster.client.particles.components.expiration.BedrockComponentKillPlane;
import mchorse.blockbuster.client.particles.emitter.BedrockEmitter;
import mchorse.mclib.client.gui.framework.elements.GuiModelRenderer;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import javax.vecmath.Vector3f;

public class GuiSnowstormRenderer extends GuiModelRenderer
{
    public BedrockEmitter emitter;

    public boolean playing = true;

    private Vector3f vector = new Vector3f(0, 0, 0);

    public GuiSnowstormRenderer(Minecraft mc)
    {
        super(mc);

        this.emitter = new BedrockEmitter();
    }

    public void setScheme(BedrockScheme scheme)
    {
        this.emitter = new BedrockEmitter();
        this.emitter.setScheme(scheme);
        this.playing = true;
    }

    @Override
    protected void update()
    {
        super.update();

        if (this.playing && this.emitter != null)
        {
            this.emitter.rotation.setIdentity();
            this.emitter.update();
        }
    }

    @Override
    protected void drawUserModel(GuiContext context)
    {
        if (this.emitter == null || this.emitter.scheme == null)
        {
            return;
        }

        this.emitter.cYaw = this.yaw;
        this.emitter.cPitch = this.pitch;
        this.emitter.cX = this.temp.x;
        this.emitter.cY = this.temp.y;
        this.emitter.cZ = this.temp.z;
        this.emitter.perspective = 100;
        this.emitter.rotation.setIdentity();

        RenderSystem.disableDepthTest();
        this.drawAxis();
        RenderSystem.enableDepthTest();

        this.emitter.render(this.playing ? context.partialTicks : 1);

        BedrockComponentKillPlane plane = this.emitter.scheme.get(BedrockComponentKillPlane.class);

        if (plane != null && (plane.a != 0 || plane.b != 0 || plane.c != 0))
        {
            this.drawKillPlane(plane.a, plane.b, plane.c, plane.d);
        }
    }

    private void drawAxis()
    {
        Tesselator tessellator = Tesselator.getInstance();

        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.lineWidth(3);
        BufferBuilder buffer = tessellator.begin(VertexFormat.Mode.DEBUG_LINES, DefaultVertexFormat.POSITION_COLOR);

        buffer.addVertex(0, 0, 0).setColor(1F, 0F, 0F, 1F);
        buffer.addVertex(1, 0, 0).setColor(1F, 0F, 0F, 1F);
        buffer.addVertex(0, 0, 0).setColor(0F, 1F, 0F, 1F);
        buffer.addVertex(0, 1, 0).setColor(0F, 1F, 0F, 1F);
        buffer.addVertex(0, 0, 0).setColor(0F, 0F, 1F, 1F);
        buffer.addVertex(0, 0, 1).setColor(0F, 0F, 1F, 1F);

        BufferUploader.drawWithShader(buffer.buildOrThrow());
        RenderSystem.lineWidth(1);
    }

    private void drawKillPlane(float a, float b, float c, float d)
    {
        Tesselator tessellator = Tesselator.getInstance();

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);

        BufferBuilder buffer = tessellator.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);

        this.calculate(0, 0, a, b, c, d);
        buffer.addVertex(this.vector.x, this.vector.y, this.vector.z).setColor(0F, 1F, 0F, 0.5F);
        this.calculate(1, 0, a, b, c, d);
        buffer.addVertex(this.vector.x, this.vector.y, this.vector.z).setColor(0F, 1F, 0F, 0.5F);
        this.calculate(1, 1, a, b, c, d);
        buffer.addVertex(this.vector.x, this.vector.y, this.vector.z).setColor(0F, 1F, 0F, 0.5F);
        this.calculate(0, 1, a, b, c, d);
        buffer.addVertex(this.vector.x, this.vector.y, this.vector.z).setColor(0F, 1F, 0F, 0.5F);

        BufferUploader.drawWithShader(buffer.buildOrThrow());
    }

    private void calculate(float i, float j, float a, float b, float c, float d)
    {
        final float radius = 5;

        if (b != 0)
        {
            this.vector.x = -radius + radius * 2 * i;
            this.vector.z = -radius + radius * 2 * j;
            this.vector.y = (a * this.vector.x + c * this.vector.z + d) / -b;
        }
        else if (a != 0)
        {
            this.vector.y = -radius + radius * 2 * i;
            this.vector.z = -radius + radius * 2 * j;
            this.vector.x = (b * this.vector.y + c * this.vector.z + d) / -a;
        }
        else if (c != 0)
        {
            this.vector.x = -radius + radius * 2 * i;
            this.vector.y = -radius + radius * 2 * j;
            this.vector.z = (b * this.vector.y + a * this.vector.x + d) / -c;
        }
    }
}
