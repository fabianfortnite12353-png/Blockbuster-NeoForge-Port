package mchorse.mclib.client.gui.framework.elements;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexSorting;
import com.mojang.math.Axis;
import mchorse.mclib.McLib;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.utils.GuiUtils;
import mchorse.mclib.client.gui.utils.LegacyKeyCodes;
import mchorse.mclib.client.gui.utils.StencilPickFramebuffer;
import mchorse.mclib.client.render.RenderingUtilsClient;
import mchorse.mclib.utils.MathUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.lwjgl.opengl.GL11;

import java.nio.ByteBuffer;
import java.util.function.Consumer;
import java.util.function.Function;
import javax.vecmath.Matrix3d;
import javax.vecmath.Matrix4d;
import javax.vecmath.Vector3d;
import javax.vecmath.Vector3f;

public abstract class GuiModelRenderer extends GuiElement
{
    private static boolean rendering;

    private static final StencilPickFramebuffer stencilBuffer = new StencilPickFramebuffer();

    private static final org.joml.Vector3f LIGHT_0 = new org.joml.Vector3f(0F, 0.85F, -1F).normalize();
    private static final org.joml.Vector3f LIGHT_1 = new org.joml.Vector3f(0F, 0.85F, 1F).normalize();

    private static Vector3d vec = new Vector3d();
    private static Matrix3d mat = new Matrix3d();
    protected Matrix4d cameraMatrix = new Matrix4d();

    public static Function<Minecraft, LivingEntity> dummyEntityFactory;

    protected LivingEntity entity;
    protected BlockState block = Blocks.GRASS_BLOCK.defaultBlockState();

    protected int timer;
    protected boolean dragging;
    protected boolean position;
    protected Vector3f temp = new Vector3f();

    public float fov = 70.0F;
    public float scale;
    public float yaw;
    public float pitch;
    public Vector3f pos = new Vector3f();
    public boolean flight;

    public boolean hideModel;
    public boolean fullScreen;

    public Consumer<GuiContext> beforeRender;
    public Consumer<GuiContext> afterRender;

    public boolean customEntity;
    public float entityPitch;
    public float entityYawHead;
    public float entityYawBody;
    public int entityTicksExisted;

    protected float lastX;
    protected float lastY;

    /* --------------------------------------------------------------------- */
    /* Panning                                                               */
    /* --------------------------------------------------------------------- */

    protected final Matrix4f view = new Matrix4f();

    protected final Matrix4f projection = new Matrix4f();

    private final Matrix4f cachedView = new Matrix4f();
    private final Matrix4f cachedProjection = new Matrix4f();
    private Vector3f cachedPos = new Vector3f();

    /** Camera position at drag start, relative to the orbit pivot ({@code temp - pos}). */
    private Vector3d cachedEye = new Vector3d();

    /** Drag plane normal: the camera's forward axis, through the orbit pivot. */
    private Vector3d plane = new Vector3d();

    /** Where the cursor first pierced {@link #plane}, and whether it did at all. */
    private Vector3d grab = new Vector3d();
    private boolean grabbed;

    /* Picking */
    protected boolean tryPicking;
    protected Consumer<String> callback;

    private long tick;

    public static boolean isRendering()
    {
        return rendering;
    }

    public static void disableRenderingFlag()
    {
        rendering = false;
    }

    public GuiModelRenderer(Minecraft mc)
    {
        super(mc);

        this.entity = dummyEntityFactory == null ? null : dummyEntityFactory.apply(mc);

        if (this.entity != null)
        {
            this.entity.setYRot(0F);
            this.entity.yRotO = 0F;
            this.entity.setXRot(0F);
            this.entity.xRotO = 0F;
            this.entity.yHeadRot = this.entity.yHeadRotO = 0F;
            this.entity.yBodyRot = this.entity.yBodyRotO = 0F;
            this.entity.setOnGround(true);
        }

        this.reset();

        /* Seeded so a drag started before the first draw unprojects through a
         * real perspective rather than inverting an identity. setupViewport
         * overwrites it with the true aspect every frame. */
        this.updateProjection(1F);
    }

    public Matrix4d getCameraMatrix()
    {
        return new Matrix4d(this.cameraMatrix);
    }

    public GuiModelRenderer picker(Consumer<String> callback)
    {
        this.callback = callback;

        return this;
    }

    public void setRotation(float yaw, float pitch)
    {
        this.yaw = yaw;
        this.pitch = pitch;
    }

    public void setPosition(float x, float y, float z)
    {
        this.pos.set(x, y, z);
    }

    public void setScale(float scale)
    {
        this.scale = scale;
    }

    public LivingEntity getEntity()
    {
        return this.entity;
    }

    public void reset()
    {
        this.yaw = 0;
        this.pitch = 0;
        this.scale = 2;
        this.pos = new Vector3f(0, 1, 0);

        this.hideModel = false;
        this.fullScreen = false;

        this.beforeRender = null;
        this.afterRender = null;

        this.customEntity = false;
        this.entityPitch = 0F;
        this.entityYawHead = 0F;
        this.entityYawBody = 0F;
        this.entityTicksExisted = 0;
    }

    @Override
    public boolean mouseClicked(GuiContext context)
    {
        if (super.mouseClicked(context))
        {
            return true;
        }

        if (this.area.isInside(context) && (context.mouseButton == 0 || context.mouseButton == 2))
        {
            this.dragging = true;
            this.flight = false;
            this.position = GuiUtils.isShiftKeyDown() || context.mouseButton == 2;
            this.lastX = context.mouseX;
            this.lastY = context.mouseY;

            if (GuiUtils.isCtrlKeyDown())
            {
                this.tryPicking = true;
                this.dragging = false;
            }

            if (this.dragging && this.position)
            {
                this.startPositionDrag(context);
            }
        }

        return this.area.isInside(context);
    }

    @Override
    public boolean mouseScrolled(GuiContext context)
    {
        if (super.mouseScrolled(context))
        {
            return true;
        }

        if (this.area.isInside(context))
        {
            this.scale += Math.copySign(this.getZoomFactor(), context.mouseWheel);
            this.scale = MathUtils.clamp(this.scale, 0, 100);
        }

        return this.area.isInside(context);
    }

    protected float getZoomFactor()
    {
        if (this.scale < 1) return 0.05F;
        if (this.scale > 30) return 5F;
        if (this.scale > 10) return 1F;
        if (this.scale > 3) return 0.5F;

        return 0.1F;
    }

    @Override
    public void mouseReleased(GuiContext context)
    {
        this.dragging = false;
        this.tryPicking = false;

        if (this.flight)
        {
            this.flight = false;

            vec.set(0, 0, -this.scale);
            this.rotateVector(vec);

            this.pos.x -= vec.x;
            this.pos.y -= vec.y;
            this.pos.z -= vec.z;
        }

        super.mouseReleased(context);
    }

    @Override
    public boolean keyTyped(GuiContext context)
    {
        if (this.dragging && !this.position)
        {
            if (context.keyCode == LegacyKeyCodes.KEY_W || context.keyCode == LegacyKeyCodes.KEY_S || context.keyCode == LegacyKeyCodes.KEY_A ||
                    context.keyCode == LegacyKeyCodes.KEY_D || context.keyCode == LegacyKeyCodes.KEY_LSHIFT || context.keyCode == LegacyKeyCodes.KEY_SPACE)
            {
                if (!this.flight)
                {
                    this.flight = true;

                    vec.set(0, 0, -this.scale);
                    this.rotateVector(vec);

                    this.pos.x += vec.x;
                    this.pos.y += vec.y;
                    this.pos.z += vec.z;
                }

                return true;
            }
        }

        return super.keyTyped(context);
    }

    @Override
    public void draw(GuiContext context)
    {
        this.updateLogic(context);

        rendering = true;

        GuiDraw.scissor(this.area.x, this.area.y, this.area.w, this.area.h, context);
        this.drawModel(context);
        GuiDraw.unscissor(context);

        rendering = false;

        super.draw(context);

        this.updatePosition(context);
    }

    private void updateLogic(GuiContext context)
    {
        long i = context.tick - this.tick;

        if (i > 10)
        {
            i = 10;
        }

        while (i > 0)
        {
            this.update();
            i--;
        }

        this.tick = context.tick;
    }

    /**
     * Update logic
     */
    protected void update()
    {
        this.timer = this.mc != null && this.mc.player != null ? this.mc.player.tickCount : this.timer + 1;

        if (this.entity != null)
        {
            this.entity.tickCount = this.timer;
        }
    }

    /**
     * Draw currently edited model
     */
    private void drawModel(GuiContext context)
    {
        this.setupPosition(context);
        this.cameraMatrix = this.computeCameraMatrix();
        this.setupEntity();

        /* GL part */
        if (GuiDraw.getDrawContext() == null || this.mc == null || this.mc.getWindow() == null)
        {
            return;
        }

        /* Flush batched GUI geometry before switching projections */
        context.drawContext.flush();

        this.setupViewport(context);

        Matrix4fStack modelView = RenderSystem.getModelViewStack();

        modelView.pushMatrix();

        try
        {
            modelView.identity();
            modelView.rotate(Axis.XP.rotationDegrees(this.pitch));
            modelView.rotate(Axis.YP.rotationDegrees(this.yaw));
            modelView.translate((float) -this.temp.x, (float) -this.temp.y, (float) -this.temp.z);
            RenderSystem.applyModelViewMatrix();

            RenderSystem.enableDepthTest();
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableCull();
            GuiDraw.resetColor();

            RenderSystem.setShaderLights(LIGHT_0, LIGHT_1);

            if (!this.hideModel)
            {
                this.drawGround();
            }

            if (this.beforeRender != null)
            {
                this.beforeRender.accept(context);
            }

            if (!this.hideModel)
            {
                this.drawUserModel(context);
            }

            if (this.afterRender != null)
            {
                this.afterRender.accept(context);
            }
        }
        finally
        {
            /* Disable rendering states */
            RenderSystem.enableCull();
            RenderSystem.disableDepthTest();
            Lighting.setupFor3DItems();

            GuiDraw.clearDepth();

            modelView.popMatrix();
            RenderSystem.applyModelViewMatrix();

            /* Return back to the GUI (orthographic) projection */
            Window window = this.mc.getWindow();

            RenderSystem.viewport(0, 0, window.getWidth(), window.getHeight());
            RenderSystem.restoreProjectionMatrix();
        }
    }

    protected void updatePosition(GuiContext context)
    {
        int mouseX = context.mouseX;
        int mouseY = context.mouseY;

        if (this.dragging)
        {
            if (this.position)
            {
                this.dragPosition(context);
            }
            else
            {
                this.yaw -= this.lastX - mouseX;
                this.pitch -= this.lastY - mouseY;
            }

            this.lastX = mouseX;
            this.lastY = mouseY;
        }

        if (this.dragging && !this.position)
        {
            float fps = this.mc != null ? Math.max(this.mc.getFps(), 1) : 60;
            float multiplier = 4F / fps;

            if (GuiUtils.isKeyDown(LegacyKeyCodes.KEY_LCONTROL))
            {
                multiplier *= 5;
            }
            else if (GuiUtils.isKeyDown(LegacyKeyCodes.KEY_LMENU))
            {
                multiplier *= 0.2F;
            }

            vec.set(0, 0, 0);

            if (GuiUtils.isKeyDown(LegacyKeyCodes.KEY_W))
            {
                vec.z++;
            }

            if (GuiUtils.isKeyDown(LegacyKeyCodes.KEY_S))
            {
                vec.z--;
            }

            if (GuiUtils.isKeyDown(LegacyKeyCodes.KEY_A))
            {
                vec.x++;
            }

            if (GuiUtils.isKeyDown(LegacyKeyCodes.KEY_D))
            {
                vec.x--;
            }

            mat.rotY((180 - this.yaw) / 180 * (float) Math.PI);
            mat.transform(vec);

            if (GuiUtils.isKeyDown(LegacyKeyCodes.KEY_SPACE))
            {
                vec.y++;
            }

            if (GuiUtils.isKeyDown(LegacyKeyCodes.KEY_LSHIFT))
            {
                vec.y--;
            }

            if (vec.length() > 0)
            {
                vec.normalize();
            }

            this.pos.x += vec.x * multiplier;
            this.pos.y += vec.y * multiplier;
            this.pos.z += vec.z * multiplier;
        }
    }

    protected void startPositionDrag(GuiContext context)
    {
        this.cachedPos.set(this.pos);
        this.cachedView.set(this.view);
        this.cachedProjection.set(this.projection);
        this.cachedEye.set(this.temp.x - this.pos.x, this.temp.y - this.pos.y, this.temp.z - this.pos.z);

        this.plane.set(0, 0, 1);
        this.rotateVector(this.plane);

        this.grabbed = this.calculateOnPlane(context, this.grab);
    }

    protected void dragPosition(GuiContext context)
    {
        if (!this.grabbed)
        {
            return;
        }

        Vector3d point = new Vector3d();

        if (this.calculateOnPlane(context, point))
        {
            this.pos.set(
                (float) (this.cachedPos.x - point.x + this.grab.x),
                (float) (this.cachedPos.y - point.y + this.grab.y),
                (float) (this.cachedPos.z - point.z + this.grab.z)
            );
        }
    }

    protected boolean calculateOnPlane(GuiContext context, Vector3d result)
    {
        Vector3d direction = new Vector3d();

        this.getMouseDirection(context, direction);

        /* Segment long enough to always straddle the plane: the ray's forward
         * component is 1 by construction and the plane sits `scale` away. */
        direction.scale(this.scale * 2D);

        double denominator = this.plane.dot(direction);

        if (Math.abs(denominator) < 1.0E-9D)
        {
            return false;
        }

        double t = -this.plane.dot(this.cachedEye) / denominator;

        if (t < 0D || t > 1D)
        {
            return false;
        }

        result.scaleAdd(t, direction, this.cachedEye);

        return true;
    }

    protected void getMouseDirection(GuiContext context, Vector3d result)
    {
        int vx = this.fullScreen ? 0 : this.area.x;
        int vy = this.fullScreen ? 0 : this.area.y;
        int vw = this.fullScreen ? context.screen.width : this.area.w;
        int vh = this.fullScreen ? context.screen.height : this.area.h;

        if (vw <= 0 || vh <= 0)
        {
            result.set(0, 0, 0);

            return;
        }

        float w2 = vw / 2F;
        float h2 = vh / 2F;
        float x = (context.mouseX - vx - w2) / w2;
        float y = (-(context.mouseY - vy) + h2) / h2;

        org.joml.Vector4f forward = new org.joml.Vector4f(x, y, 0F, 1F);

        new Matrix4f(this.cachedProjection).mul(this.cachedView).invert().transform(forward);

        result.set(forward.x, forward.y, forward.z);
    }

    protected void setupPosition(GuiContext context)
    {
        this.temp = new Vector3f(this.pos);

        this.view.identity()
            .rotateX((float) Math.toRadians(this.pitch))
            .rotateY((float) Math.toRadians(this.yaw));

        if (this.flight)
        {
            return;
        }

        vec.set(0, 0, -this.scale);
        this.rotateVector(vec);

        this.temp.x += vec.x;
        this.temp.y += vec.y;
        this.temp.z += vec.z;
    }

    private void rotateVector(Vector3d vec)
    {
        mat.rotX(this.pitch / 180 * (float) Math.PI);
        mat.transform(vec);
        mat.rotY((180 - this.yaw) / 180 * (float) Math.PI);
        mat.transform(vec);
    }

    protected Matrix4d computeCameraMatrix()
    {
        Matrix4d result = new Matrix4d();
        Matrix4d op = new Matrix4d();

        result.setIdentity();
        op.rotX(Math.toRadians(this.pitch));
        result.mul(op);
        op.rotY(Math.toRadians(this.yaw));
        result.mul(op);
        op.setIdentity();
        op.setTranslation(new Vector3d(-this.temp.x, -this.temp.y, -this.temp.z));
        result.mul(op);

        return result;
    }

    protected void setupViewport(GuiContext context)
    {
        /* Changing projection mode to perspective. In order for this to
         * work, depth buffer must also be cleared. Thanks to Gegy for
         * pointing this out (depth buffer)! */
        RenderSystem.clear(GL11.GL_DEPTH_BUFFER_BIT, Minecraft.ON_OSX);

        Window window = this.mc.getWindow();
        int displayWidth = window.getWidth();
        int displayHeight = window.getHeight();

        float rx = (float) Math.ceil(displayWidth / (double) context.screen.width);
        float ry = (float) Math.ceil(displayHeight / (double) context.screen.height);

        int vx = this.fullScreen ? 0 : (int) (this.area.x * rx);
        int vy = this.fullScreen ? 0 : (int) (displayHeight - (this.area.y + this.area.h) * ry);
        int vw = this.fullScreen ? displayWidth : (int) (this.area.w * rx);
        int vh = this.fullScreen ? displayHeight : (int) (this.area.h * ry);

        RenderSystem.viewport(vx, vy, vw, vh);
        RenderSystem.backupProjectionMatrix();

        /* Kept in the field so startPositionDrag can unproject through the very
         * matrix this frame rendered with. setProjectionMatrix copies. */
        this.updateProjection((float) vw / (float) vh);

        RenderSystem.setProjectionMatrix(this.projection, VertexSorting.DISTANCE_TO_ORIGIN);
    }

    protected void updateProjection(float aspect)
    {
        this.projection.setPerspective((float) Math.toRadians(this.fov), aspect, 0.05F, 1000F);
    }

    protected void setupEntity()
    {
        if (this.entity == null)
        {
            return;
        }

        if (this.customEntity)
        {
            this.entity.xRotO = this.entityPitch;
            this.entity.setXRot(this.entityPitch);
            this.entity.yHeadRotO = this.entity.yHeadRot = this.entityYawHead;
            this.entity.yBodyRotO = this.entity.yBodyRot = this.entityYawBody;
            this.entity.tickCount = this.entityTicksExisted;
        }
        else
        {
            this.entity.xRotO = 0;
            this.entity.setXRot(0);
            this.entity.yHeadRotO = this.entity.yHeadRot = 0;
            this.entity.yBodyRotO = this.entity.yBodyRot = 0;
        }
    }

    /**
     * Draw your model here
     */
    protected abstract void drawUserModel(GuiContext context);

    protected void tryPicking(GuiContext context)
    {
        if (!this.tryPicking)
        {
            return;
        }

        if (GuiDraw.getDrawContext() == null || this.mc == null || this.mc.getWindow() == null)
        {
            this.tryPicking = false;

            return;
        }

        Window window = this.mc.getWindow();
        int displayWidth = window.getWidth();
        int displayHeight = window.getHeight();

        float rx = (float) Math.ceil(displayWidth / (double) context.screen.width);
        float ry = (float) Math.ceil(displayHeight / (double) context.screen.height);

        int x = (int) (context.mouseX * rx);
        int y = (int) (displayHeight - (context.mouseY) * ry);

        int previous = -1;
        boolean offscreen = stencilBuffer.setup(displayWidth, displayHeight);

        if (offscreen)
        {
            previous = stencilBuffer.bindAndClear();
            offscreen = previous >= 0;
        }

        if (!offscreen)
        {
            GL11.glClearStencil(0);
            GL11.glClear(GL11.GL_STENCIL_BUFFER_BIT);
        }

        int value = -1;

        try
        {
            GL11.glEnable(GL11.GL_STENCIL_TEST);
            GL11.glStencilOp(GL11.GL_KEEP, GL11.GL_KEEP, GL11.GL_REPLACE);

            GL11.glColorMask(false, false, false, false);

            try
            {
                this.drawForStencil(context);
            }
            finally
            {
                GL11.glColorMask(true, true, true, true);
            }

            if (offscreen)
            {
                value = stencilBuffer.readStencil(x, y);
            }
            else
            {
                ByteBuffer buffer = ByteBuffer.allocateDirect(1);

                GL11.glReadPixels(x, y, 1, 1, GL11.GL_STENCIL_INDEX, GL11.GL_UNSIGNED_BYTE, buffer);
                buffer.rewind();

                /* Unsigned: McLib read a signed byte, so models with 128+ limbs
                 * reported a negative value and their picks were dropped. */
                value = buffer.get() & 0xFF;
            }
        }
        finally
        {
            GL11.glDisable(GL11.GL_STENCIL_TEST);

            if (offscreen)
            {
                stencilBuffer.unbind(previous);
            }

            this.tryPicking = false;
        }

        if (this.callback != null && value > 0)
        {
            this.callback.accept(this.getStencilValue(value));
        }
    }

    /**
     * Here you should draw your own things into stencil
     */
    protected void drawForStencil(GuiContext context)
    {}

    protected String getStencilValue(int value)
    {
        return null;
    }

    protected void drawGround()
    {
        if (McLib.enableGridRendering.get())
        {
            Tesselator tessellator = Tesselator.getInstance();
            boolean drawn = false;

            RenderSystem.setShader(GameRenderer::getPositionColorShader);
            RenderSystem.lineWidth(3);

            try
            {
                BufferBuilder buffer = tessellator.begin(VertexFormat.Mode.DEBUG_LINES, DefaultVertexFormat.POSITION_COLOR);

                for (int x = 0; x <= 10; x++)
                {
                    if (x == 0)
                    {
                        buffer.addVertex(x - 5, 0, -5).setColor(0F, 0F, 1F, 0.75F);
                        buffer.addVertex(x - 5, 0, 5).setColor(0F, 0F, 1F, 0.75F);
                    }
                    else
                    {
                        buffer.addVertex(x - 5, 0, -5).setColor(0.25F, 0.25F, 0.25F, 0.75F);
                        buffer.addVertex(x - 5, 0, 5).setColor(0.25F, 0.25F, 0.25F, 0.75F);
                    }
                }

                for (int x = 0; x <= 10; x++)
                {
                    if (x == 10)
                    {
                        buffer.addVertex(-5, 0, x - 5).setColor(1F, 0F, 0F, 0.75F);
                        buffer.addVertex(5, 0, x - 5).setColor(1F, 0F, 0F, 0.75F);
                    }
                    else
                    {
                        buffer.addVertex(-5, 0, x - 5).setColor(0.25F, 0.25F, 0.25F, 0.75F);
                        buffer.addVertex(5, 0, x - 5).setColor(0.25F, 0.25F, 0.25F, 0.75F);
                    }
                }

                GuiDraw.drawBuffer(buffer);
                drawn = true;
            }
            finally
            {
                if (!drawn)
                {
                    tessellator.clear();
                }

                RenderSystem.lineWidth(1);
            }
        }
        else
        {
            try
            {
                PoseStack stack = new PoseStack();

                applyGroundBlockTransform(stack);

                MultiBufferSource.BufferSource immediate = this.mc.renderBuffers().bufferSource();

                this.mc.getBlockRenderer().renderSingleBlock(this.block, stack, immediate, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
                immediate.endBatch();
            }
            catch (Exception e)
            {
            }
        }
    }

    public static void applyGroundBlockTransform(PoseStack stack)
    {
        stack.translate(0, -0.5F, 0);
        stack.mulPose(Axis.YP.rotationDegrees(-90F));
        stack.translate(-0.5F, -0.5F, 0.5F);
        RenderingUtilsClient.blockBrightnessQuarterTurn(stack);
    }
}
