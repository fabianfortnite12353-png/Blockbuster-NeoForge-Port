package mchorse.blockbuster.client.gui;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

import mchorse.mclib.client.gui.framework.elements.GuiModelRenderer;
import net.minecraft.world.entity.LivingEntity;

public class ImmersiveMorphMenuLogic
{
    public interface Host
    {
        boolean isEditMode();

        boolean isNested();

        boolean hasTarget();
    }

    public static final float DEFAULT_FOV = 70F;

    public static final int DIM_COLOR = 0x33000000;

    public static final String TOGGLE_GUI_MODEL_KEY = "blockbuster.gui.morphs.keys.toggle_gui_model";

    public static final int TOGGLE_GUI_MODEL_KEYCODE = 61;

    public boolean immersionMode = true;

    public boolean hideGuiModel = true;

    public boolean editMode;

    /** Fallback mirror of {@code target != null} (see {@link #editMode}). */
    public boolean targetPresent;

    /** Fallback mirror of {@code isNested()} (see {@link #editMode}). */
    public boolean nested;

    private Host host;

    private final Deque<Boolean> stack = new ArrayDeque<>();

    private Object lastMorph;
    private boolean previewInstalled;

    public ImmersiveMorphMenuLogic bind(Host host)
    {
        this.host = host;

        return this;
    }

    public Host getHost()
    {
        return this.host;
    }

    public boolean isEditMode()
    {
        return this.host == null ? this.editMode : this.host.isEditMode();
    }

    public boolean isNested()
    {
        return this.host == null ? this.nested : this.host.isNested();
    }

    public boolean hasTarget()
    {
        return this.host == null ? this.targetPresent : this.host.hasTarget();
    }

    public void nestEdit(boolean keepViewport)
    {
        this.stack.push(this.immersionMode);
        this.immersionMode &= keepViewport;
    }

    public void restoreEdit()
    {
        Boolean value = this.stack.poll();

        if (value != null)
        {
            this.immersionMode = value;
        }
    }

    /** Current nesting depth of the immersion stack (test aid). */
    public int stackDepth()
    {
        return this.stack.size();
    }

    public boolean isImmersionMode()
    {
        return this.isEditMode() && this.immersionMode && this.hasTarget();
    }

    public boolean isEditImmersion()
    {
        return this.isEditMode() && this.immersionMode;
    }

    public boolean hudSuppressed()
    {
        return true;
    }

    public boolean shouldDimBackground()
    {
        return !this.isImmersionMode();
    }

    public boolean shouldRefreshImmersive()
    {
        return this.isEditMode();
    }

    public boolean toggleGuiModel()
    {
        return this.hideGuiModel = !this.hideGuiModel;
    }

    /** Whether the F3 hide-GUI-model keybind is active (immersion mode only). */
    public boolean guiModelToggleActive()
    {
        return this.isImmersionMode();
    }

    public enum Exit
    {
        /** In edit mode: reset renderer FOV to {@link #DEFAULT_FOV}, then {@code super.exit()}. */
        RESET_FOV_AND_POP,
        /** Nested (not edit): {@code super.exit()} without FOV reset. */
        POP,
        /** Top-level: close the whole immersive editor screen. */
        CLOSE_SCREEN
    }

    public Exit exit()
    {
        if (this.isEditMode())
        {
            return Exit.RESET_FOV_AND_POP;
        }

        if (this.isNested())
        {
            return Exit.POP;
        }

        return Exit.CLOSE_SCREEN;
    }

    public boolean shouldProvideFrame()
    {
        return !this.isNested();
    }

    public <F> F getFrame(Function<Integer, F> frameProvider, int tick)
    {
        if (frameProvider != null && this.shouldProvideFrame())
        {
            return frameProvider.apply(tick);
        }

        return null;
    }

    public boolean computeHideModel(boolean renderComplete, boolean doRenderOnionSkin, boolean haveOnionSkin)
    {
        return this.isEditMode()
            && this.hasTarget()
            && renderComplete
            && this.hideGuiModel
            && (!doRenderOnionSkin || !haveOnionSkin);
    }

    public static final class RendererSync
    {
        public final boolean hideModel;
        public final boolean customEntity;
        public final boolean fullScreen;

        public final float entityPitch;
        public final float entityYawHead;
        public final float entityYawBody;
        public final int entityTicksExisted;

        private RendererSync(boolean hideModel, boolean customEntity, boolean fullScreen,
            float entityPitch, float entityYawHead, float entityYawBody, int entityTicksExisted)
        {
            this.hideModel = hideModel;
            this.customEntity = customEntity;
            this.fullScreen = fullScreen;
            this.entityPitch = entityPitch;
            this.entityYawHead = entityYawHead;
            this.entityYawBody = entityYawBody;
            this.entityTicksExisted = entityTicksExisted;
        }

        public void applyTo(GuiModelRenderer renderer)
        {
            if (renderer == null)
            {
                return;
            }

            renderer.hideModel = this.hideModel;
            renderer.customEntity = this.customEntity;
            renderer.fullScreen = this.fullScreen;

            if (renderer.customEntity)
            {
                renderer.entityPitch = this.entityPitch;
                renderer.entityYawHead = this.entityYawHead;
                renderer.entityYawBody = this.entityYawBody;
                renderer.entityTicksExisted = this.entityTicksExisted;
            }
        }
    }

    public RendererSync refreshImmersive(boolean renderComplete, boolean doRenderOnionSkin, boolean haveOnionSkin,
        float targetPitch, float targetYawHead, float targetBodyYaw, float targetYaw, int targetTicksExisted)
    {
        boolean immersion = this.isImmersionMode();

        return new RendererSync(
            this.computeHideModel(renderComplete, doRenderOnionSkin, haveOnionSkin),
            immersion,
            immersion,
            targetPitch,
            targetYawHead - targetYaw,
            targetBodyYaw - targetYaw,
            targetTicksExisted);
    }

    public RendererSync refreshImmersive(GuiModelRenderer renderer, LivingEntity target,
        boolean renderComplete, boolean doRenderOnionSkin, boolean haveOnionSkin)
    {
        RendererSync sync = target == null
            ? this.refreshImmersive(renderComplete, doRenderOnionSkin, haveOnionSkin, 0F, 0F, 0F, 0F, 0)
            : this.refreshImmersive(renderComplete, doRenderOnionSkin, haveOnionSkin,
                target.getXRot(), target.yHeadRot, target.yBodyRot, target.getYRot(), target.tickCount);

        sync.applyTo(renderer);

        return sync;
    }

    /* ------------------------------------------------------------------ */
    /* Per-frame preview morph swap (render-tick START / END)              */
    /* ------------------------------------------------------------------ */

    public <M> void beginFrame(Supplier<M> capture, Consumer<M> apply, M preview)
    {
        this.lastMorph = capture.get();
        this.previewInstalled = true;

        apply.accept(preview);
    }

    @SuppressWarnings("unchecked")
    public <M> void endFrame(Consumer<M> apply)
    {
        if (!this.previewInstalled)
        {
            return;
        }

        M original = (M) this.lastMorph;

        this.lastMorph = null;
        this.previewInstalled = false;

        apply.accept(original);
    }

    /** Whether a preview morph is currently installed on the target. */
    public boolean isPreviewInstalled()
    {
        return this.previewInstalled;
    }

    public Object discardFrame()
    {
        Object morph = this.lastMorph;

        this.lastMorph = null;
        this.previewInstalled = false;

        return morph;
    }

    public static <M> void swapRestore(Supplier<M> capture, Consumer<M> apply, M preview, Runnable render)
    {
        M original = capture.get();

        apply.accept(preview);

        try
        {
            render.run();
        }
        finally
        {
            apply.accept(original);
        }
    }
}
