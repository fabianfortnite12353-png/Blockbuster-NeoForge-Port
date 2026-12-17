package mchorse.blockbuster.client.gui;

import java.util.function.Consumer;
import java.util.function.Function;

import mchorse.blockbuster.common.entity.EntityActor;
import mchorse.blockbuster.recording.data.Frame;
import mchorse.blockbuster_pack.client.gui.GuiSequencerMorph.GuiSequencerMorphRenderer;
import mchorse.mclib.client.gui.framework.GuiBase;
import mchorse.mclib.client.gui.framework.elements.GuiModelRenderer;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiButtonElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.utils.keys.IKey;
import mchorse.metamorph.api.EntityUtils;
import mchorse.metamorph.api.MorphAPI;
import mchorse.metamorph.api.morphs.AbstractMorph;
import mchorse.metamorph.client.MorphRenderUtils;
import mchorse.metamorph.client.gui.creative.GuiCreativeMorphsMenu;
import mchorse.metamorph.client.gui.creative.GuiMorphRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public class GuiImmersiveMorphMenu extends GuiCreativeMorphsMenu implements ImmersiveMorphMenuLogic.Host
{
    public final ImmersiveMorphMenuLogic logic = new ImmersiveMorphMenuLogic();

    /** Edited entity whose morph is swapped for the {@link #preview} each frame. */
    public LivingEntity target;

    public Consumer<GuiImmersiveMorphMenu> updateCallback;

    public Function<Integer, Frame> frameProvider;

    /** Extra draw hooks run inside the model-render pass while in immersion mode. */
    public Consumer<GuiContext> beforeRender;
    public Consumer<GuiContext> afterRender;

    private final PreviewMorph preview = new PreviewMorph();

    public GuiImmersiveMorphMenu(Minecraft mc)
    {
        super(mc, true, null);

        this.logic.bind(this);

        GuiButtonElement close = new GuiButtonElement(mc, IKey.str("X"), (b) -> this.exit());
        close.flex().w(20);

        this.bar.add(close);

        this.keys()
            .register(IKey.lang(ImmersiveMorphMenuLogic.TOGGLE_GUI_MODEL_KEY), ImmersiveMorphMenuLogic.TOGGLE_GUI_MODEL_KEYCODE, () -> this.logic.toggleGuiModel())
            .category(IKey.lang(ImmersiveEditorLogic.CATEGORY_KEY))
            .active(() -> this.logic.guiModelToggleActive());
    }

    @Override
    public boolean hasTarget()
    {
        return this.target != null;
    }

    public boolean isImmersionMode()
    {
        return this.logic.isImmersionMode();
    }

    @Override
    public void nestEdit(AbstractMorph selected, boolean editing, boolean keepViewport, Consumer<AbstractMorph> callback)
    {
        this.logic.nestEdit(keepViewport);

        super.nestEdit(selected, editing, keepViewport, callback);
    }

    @Override
    public void restoreEdit()
    {
        super.restoreEdit();

        this.logic.restoreEdit();
    }

    @Override
    public void exit()
    {
        switch (this.logic.exit())
        {
            case RESET_FOV_AND_POP:
                this.editor.delegate.renderer.fov = ImmersiveMorphMenuLogic.DEFAULT_FOV;
                super.exit();
                break;

            case POP:
                super.exit();
                break;

            case CLOSE_SCREEN:
                if (this.mc.screen instanceof GuiImmersiveEditor editor)
                {
                    editor.closeThisScreen();
                }

                break;
        }
    }

    @Override
    public void finish()
    {
        super.finish();

        this.frameProvider = null;
        this.beforeRender = null;
        this.afterRender = null;

        this.pickMorph(this.getSelected());
    }

    @Override
    public void draw(GuiContext context)
    {
        if (this.logic.shouldDimBackground())
        {
            GuiDraw.drawRect(this.area.x, this.area.y, this.area.ex(), this.area.ey(), ImmersiveMorphMenuLogic.DIM_COLOR);
        }

        if (this.logic.shouldRefreshImmersive())
        {
            this.refreshImmersive();
        }

        super.draw(context);
    }

    @Override
    protected void beforeRenderModel(GuiContext context)
    {
        super.beforeRenderModel(context);

        if (this.logic.isImmersionMode() && this.beforeRender != null)
        {
            this.beforeRender.accept(context);
        }
    }

    @Override
    protected void afterRenderModel(GuiContext context)
    {
        super.afterRenderModel(context);

        if (this.logic.isImmersionMode() && this.afterRender != null)
        {
            this.afterRender.accept(context);
        }
    }

    public Frame getFrame(int tick)
    {
        return this.logic.getFrame(this.frameProvider, tick);
    }

    /* ------------------------------------------------------------------ */
    /* ------------------------------------------------------------------ */

    public void onRenderTickStart()
    {
        if (this.logic.isEditMode())
        {
            this.preview.renderComplete = false;

            if (this.updateCallback != null)
            {
                this.updateCallback.accept(this);
            }

            if (this.target != null)
            {
                this.logic.<AbstractMorph>beginFrame(() -> EntityUtils.getMorph(this.target), this::applyMorph, this.preview);
            }
        }

        if (this.logic.isImmersionMode())
        {
            GuiModelRenderer renderer = this.editor.delegate.renderer;

            ImmersiveOrbitCamera.place(renderer, this.target, this.mc.player);
        }
    }

    public void onRenderTickEnd()
    {
        this.logic.<AbstractMorph>endFrame(this::applyMorph);
    }

    private void applyMorph(AbstractMorph morph)
    {
        if (this.target instanceof EntityActor actor)
        {
            actor.morph.setDirect(morph);
        }
        else if (this.target instanceof Player player)
        {
            MorphAPI.morph(player, morph, true);
        }
    }

    /* ------------------------------------------------------------------ */
    /* ------------------------------------------------------------------ */

    public boolean shouldForceFov()
    {
        return this.logic.isImmersionMode();
    }

    /** The FOV the {@code GameRenderer#getFov} mixin should return (renderer FOV). */
    public float getForcedFov()
    {
        return this.editor.delegate.renderer.fov;
    }

    public boolean shouldZeroRoll()
    {
        return this.logic.isImmersionMode();
    }

    public boolean hudSuppressed()
    {
        return this.logic.hudSuppressed();
    }

    public void refreshImmersive()
    {
        GuiModelRenderer renderer = this.editor.delegate.renderer;

        this.logic.refreshImmersive(renderer, this.target, this.preview.renderComplete, this.doRenderOnionSkin, this.haveOnionSkin());
    }

    public class PreviewMorph extends AbstractMorph
    {
        public boolean renderComplete;

        @Override
        public void renderOnScreen(Player player, int x, int y, float scale, float alpha)
        {}

        @Override
        public void render(LivingEntity entity, double x, double y, double z, float entityYaw, float partialTicks)
        {
            this.renderComplete = true;

            GuiImmersiveMorphMenu menu = GuiImmersiveMorphMenu.this;
            AbstractMorph morph = menu.editor.delegate.morph;
            GuiModelRenderer renderer = menu.editor.delegate.renderer;

            if (renderer instanceof GuiSequencerMorphRenderer)
            {
                GuiContext context = GuiBase.getCurrent();

                if (context != null)
                {
                    context.partialTicks = menu.mc == null ? partialTicks : menu.mc.getTimer().getGameTimeDeltaPartialTick(false);

                    ((GuiSequencerMorphRenderer) renderer).doRender(context, entity, x, y, z);
                }

                morph = null;
            }
            else if (renderer instanceof GuiMorphRenderer)
            {
                morph = ((GuiMorphRenderer) renderer).morph;
            }

            if (morph != null)
            {
                MorphRenderUtils.render(morph, entity, x, y, z, entityYaw, partialTicks);
            }
        }

        @Override
        public AbstractMorph create()
        {
            return null;
        }

        @Override
        public float getWidth(LivingEntity target)
        {
            return 0;
        }

        @Override
        public float getHeight(LivingEntity target)
        {
            return 0;
        }
    }
}
