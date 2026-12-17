package mchorse.metamorph.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import mchorse.metamorph.Metamorph;
import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;

public final class MorphRenderer
{
    /** Idle sentinel for {@link MorphState#animation}. */
    public static final int IDLE = -1;

    public static MorphProvider provider;

    public static MorphDrawer drawer;

    private MorphRenderer()
    {}

    public interface MorphProvider
    {
        /** Morph state for the player, or null when there is no component. */
        MorphState get(Player player);
    }

    public interface MorphDrawer
    {
        boolean draw(AbstractMorph morph, Player player, PoseStack matrices, MultiBufferSource vertexConsumers, int light, float tickDelta);
    }

    /**
     * Immutable snapshot of the player's morphing state used by the renderer.
     */
    public static final class MorphState
    {
        public final AbstractMorph morph;
        public final AbstractMorph previousMorph;
        public final int animation;

        public MorphState(AbstractMorph morph, AbstractMorph previousMorph, int animation)
        {
            this.morph = morph;
            this.previousMorph = previousMorph;
            this.animation = animation;
        }
    }

    public static final class Transform
    {
        public final float offsetY;
        /** Rotation about the X axis, in degrees. */
        public final float rotationDegX;
        public final float scale;
        public final boolean applyRotationScale;

        public Transform(float offsetY, float rotationDegX, float scale, boolean applyRotationScale)
        {
            this.offsetY = offsetY;
            this.rotationDegX = rotationDegX;
            this.scale = scale;
            this.applyRotationScale = applyRotationScale;
        }
    }

    public static boolean isAnimating(MorphState state)
    {
        if (state == null || Metamorph.disableMorphAnimation.get())
        {
            return false;
        }

        return state.animation != IDLE;
    }

    public static boolean shouldReplace(Player player, MorphState state)
    {
        return shouldReplace(player != null && player.isSpectator(), state);
    }

    public static boolean shouldReplace(boolean spectator, MorphState state)
    {
        if (state == null || spectator)
        {
            return false;
        }

        boolean animating = isAnimating(state);
        boolean morphEmpty = state.morph == null;

        if (morphEmpty && !animating)
        {
            return false;
        }

        if ((morphEmpty && state.animation <= 10) || (state.previousMorph == null && state.animation > 10))
        {
            return false;
        }

        return true;
    }

    public static Transform newMorphTransform(int animation, float partialTick)
    {
        float anim = (animation - partialTick) / 10.0F;
        boolean apply = anim >= 0;
        float offset = apply ? -anim * anim * 2F : 0F;
        float rotation = apply ? anim * -90.0F : 0F;
        float scale = apply ? 1F - anim : 1F;

        return new Transform(offset, rotation, scale, apply);
    }

    public static Transform previousMorphTransform(int animation, float partialTick)
    {
        float anim = (animation - 10 - partialTick) / 10.0F;
        boolean apply = anim >= 0;
        float offset = apply ? (1F - anim) : 0F;
        float rotation = apply ? (1F - anim) * 90.0F : 0F;
        float scale = apply ? anim : 1F;

        return new Transform(offset, rotation, scale, apply);
    }

    /* --------------------------------------------------------------------- */
    /* `else if (capability.isAnimating())` branch)                            */
    /* --------------------------------------------------------------------- */

    public static final float NO_FADE = Float.NaN;

    private static float vanillaFade = NO_FADE;

    public static float vanillaFadeAlpha(MorphState state, float partialTick)
    {
        if (!isAnimating(state))
        {
            return NO_FADE;
        }

        float anim = 0;

        if (state.morph == null && state.animation <= 10)
        {
            anim = 1 - (state.animation - partialTick) / 10.0F;
        }
        else if (state.previousMorph == null && state.animation > 10)
        {
            anim = (state.animation - 10 - partialTick) / 10.0F;
        }

        return anim;
    }

    public static float vanillaFade(Player player, float tickDelta)
    {
        if (provider == null)
        {
            return NO_FADE;
        }

        MorphState state = provider.get(player);

        if (shouldReplace(player, state))
        {
            return NO_FADE;
        }

        return vanillaFadeAlpha(state, tickDelta);
    }

    /** Arm the fade for the frame the player-render mixin is about to run. */
    public static void beginVanillaFade(float alpha)
    {
        vanillaFade = alpha;
    }

    /** Disarm it. Called from the mixin's RETURN hook. */
    public static void endVanillaFade()
    {
        vanillaFade = NO_FADE;
    }

    /** The armed fade alpha, or {@link #NO_FADE}. */
    public static float currentVanillaFade()
    {
        return vanillaFade;
    }

    /** Whether a fade is armed (the render-layer swap needs to know). */
    public static boolean isVanillaFading()
    {
        return !Float.isNaN(vanillaFade);
    }

    public static float fadeAlphaOver(float vanillaAlpha)
    {
        if (!isVanillaFading() || vanillaAlpha != 1.0F)
        {
            return vanillaAlpha;
        }

        return vanillaFade;
    }

    public static boolean renderPlayer(Player player, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int light)
    {
        if (provider == null)
        {
            return false;
        }

        MorphState state = provider.get(player);

        if (!shouldReplace(player, state))
        {
            return false;
        }

        if (drawer == null)
        {
            return false;
        }

        boolean animating = isAnimating(state);
        boolean drawn = false;

        matrices.pushPose();

        try
        {
            undoVanillaSneakOffset(matrices, player);

            if (!animating)
            {
                return drawer.draw(state.morph, player, matrices, vertexConsumers, light, tickDelta);
            }

            if (state.animation <= 10)
            {
                applyTransform(matrices, newMorphTransform(state.animation, tickDelta));
                drawn = drawer.draw(state.morph, player, matrices, vertexConsumers, light, tickDelta);
            }
            else if (state.previousMorph != null)
            {
                applyTransform(matrices, previousMorphTransform(state.animation, tickDelta));
                drawn = drawer.draw(state.previousMorph, player, matrices, vertexConsumers, light, tickDelta);
            }
        }
        finally
        {
            matrices.popPose();
        }

        return drawn;
    }

    private static final double VANILLA_SNEAK_OFFSET = -0.125D;

    private static void undoVanillaSneakOffset(PoseStack matrices, Player player)
    {
        if (player != null && player.isCrouching())
        {
            matrices.translate(0.0D, -VANILLA_SNEAK_OFFSET, 0.0D);
        }
    }

    public static boolean shouldSuppressVanillaHand(Player player, MorphState state, InteractionHand hand)
    {
        if (Metamorph.disableFirstPersonHand.get())
        {
            return false;
        }

        if (state == null || state.morph == null)
        {
            return false;
        }

        AbstractMorph morph = state.morph;

        try
        {
            if (!morph.errorRendering && morph.renderHand(player, hand))
            {
                return true;
            }
        }
        catch (Exception e)
        {
            morph.errorRendering = true;
        }

        return false;
    }

    public static boolean suppressVanillaHand(Player player, InteractionHand hand,
        PoseStack matrices, MultiBufferSource consumers, int light, float tickDelta)
    {
        if (provider == null || drawer == null)
        {
            return false;
        }

        MorphRenderContext.push(matrices, consumers, light, OverlayTexture.NO_OVERLAY, tickDelta);

        try
        {
            return shouldSuppressVanillaHand(player, provider.get(player), hand);
        }
        finally
        {
            MorphRenderContext.pop();
        }
    }

    private static void applyTransform(PoseStack matrices, Transform transform)
    {
        matrices.translate(0.0D, transform.offsetY, 0.0D);

        if (transform.applyRotationScale)
        {
            matrices.mulPose(Axis.XP.rotationDegrees(transform.rotationDegX));
            matrices.scale(transform.scale, transform.scale, transform.scale);
        }
    }
}
