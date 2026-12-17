package mchorse.metamorph.api.morphs;

import mchorse.metamorph.Metamorph;
import mchorse.metamorph.api.MorphSettings;
import mchorse.metamorph.api.abilities.IAbility;
import mchorse.metamorph.api.morphs.utils.Hitbox;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import javax.vecmath.Vector3f;

public abstract class AbstractMorph
{
    public interface ISizeHandler
    {
        void apply(LivingEntity target, float width, float height, float eyeHeight, boolean applyEye);

        void clear(LivingEntity target);
    }

    public static ISizeHandler sizeHandler;

    public Vector3f cachedTranslation = new Vector3f();

    public Vector3f angularVelocity = new Vector3f();

    public int age = 0;

    /* Meta information */

    /**
     * Morph's name
     */
    public String name = "";

    /**
     * Morph's display name
     */
    public String displayName = "";

    /* Survival morph properties */

    /**
     * Is this morph is favorite
     */
    public boolean favorite = false;

    /**
     * Keybind (int); -1 means unbound
     */
    public int keybind = -1;

    /* Morph Settings */

    /**
     * The authoritative settings for the morph.
     */
    @Deprecated
    public MorphSettings settings = MorphSettings.DEFAULT.copy();

    /**
     * If this is false, {@link #settings} will be initialized as needed.
     */
    protected boolean forcedSettings = false;

    protected boolean needSettingsUpdate = false;

    /**
     * The highest priority settings, defined through configuration.
     */
    protected MorphSettings activeSettings = null;

    public void initializeSettings()
    {
        if (!this.needSettingsUpdate)
        {
            if (this.settings == null)
            {
                this.reportMissingSettings();

                this.settings = MorphSettings.DEFAULT_MORPHED.copy();
            }

            return;
        }

        this.settings = MorphSettings.DEFAULT_MORPHED.copy();

        if (this.activeSettings != null)
        {
            this.settings.applyOverrides(this.activeSettings);
        }

        finishInitializingSettings();
    }

    private void reportMissingSettings()
    {
        if (Metamorph.developmentEnvironment.getAsBoolean())
        {
            Metamorph.LOGGER.error("needSettingsUpdate was not set to true when changing morph settings, or the settings was set to null directly when it shouldn't be");
        }
        else if (this.activeSettings != null && REPORTED_DROPPED_SETTINGS.add(this.name == null ? "" : this.name))
        {
            Metamorph.LOGGER.warn("Morph \"{}\" reached its settings with none initialized while it has morphs.json overrides - falling back to the default morphed settings, so its configured settings are not applied to this instance (Metamorph 1.4 behaved the same way).", this.name);
        }
    }

    private static final Set<String> REPORTED_DROPPED_SETTINGS = ConcurrentHashMap.newKeySet();

    protected void finishInitializingSettings()
    {
        this.needSettingsUpdate = false;
        this.forcedSettings = false;
    }

    public void setActiveSettings(MorphSettings activeSettings)
    {
        this.activeSettings = activeSettings;
        this.needSettingsUpdate = true;
    }

    /**
     * This forces a morph to use the given settings.
     */
    public void forceSettings(MorphSettings settingsToForce)
    {
        if (settingsToForce == null)
        {
            settingsToForce = MorphSettings.DEFAULT_MORPHED.copy();
        }

        this.settings = settingsToForce;
        this.forcedSettings = true;
    }

    /**
     * This forces a morph to use the updated settings.
     */
    public void forceEditSettings(MorphSettings.Edit edit)
    {
        MorphSettings settingsCopy = this.getSettings().copy();
        edit.apply(settingsCopy);
        forceSettings(settingsCopy);
    }

    /**
     * Undoes the effects of {@link #forceSettings}
     */
    public void clearForcedSettings()
    {
        this.settings = null;
        this.forcedSettings = false;
        this.needSettingsUpdate = true;
    }

    /**
     * Gets the morph settings or initializes them if not defined.
     */
    public MorphSettings getSettings()
    {
        if (!this.forcedSettings)
        {
            initializeSettings();
        }

        return this.settings;
    }

    /**
     * Custom hitbox setting
     */
    public Hitbox hitbox = new Hitbox();

    /**
     * Whether this morph is erroring when rendering
     */
    public boolean errorRendering;

    /**
     * Get display name of this morph
     */
    public String getDisplayName()
    {
        if (this.displayName != null && !this.displayName.isEmpty())
        {
            return this.displayName;
        }

        return this.getSubclassDisplayName();
    }

    protected String getSubclassDisplayName()
    {
        return this.name;
    }

    public boolean hasCustomName()
    {
        return this.displayName != null && !this.displayName.isEmpty();
    }

    public interface IRenderDispatcher
    {
        void render(AbstractMorph morph, LivingEntity entity, double x, double y, double z, float entityYaw, float partialTicks);

        void renderOnScreen(AbstractMorph morph, Player player, int x, int y, float scale, float alpha);

        boolean renderHand(AbstractMorph morph, Player player, InteractionHand hand);
    }

    public static IRenderDispatcher renderDispatcher;

    public void renderOnScreen(Player player, int x, int y, float scale, float alpha)
    {
        if (renderDispatcher != null)
        {
            renderDispatcher.renderOnScreen(this, player, x, y, scale, alpha);
        }
    }

    public void render(LivingEntity entity, double x, double y, double z, float entityYaw, float partialTicks)
    {
        if (renderDispatcher != null)
        {
            renderDispatcher.render(this, entity, x, y, z, entityYaw, partialTicks);
        }
    }

    public boolean renderHand(Player player, InteractionHand hand)
    {
        if (renderDispatcher != null)
        {
            return renderDispatcher.renderHand(this, player, hand);
        }

        return this.claimsHandByDefault();
    }

    public boolean claimsHandByDefault()
    {
        return !this.getSettings().hands;
    }

    /* Update loop */

    public void update(LivingEntity target)
    {
        this.updateHitbox(target);

        MorphSettings settings = this.getSettings();

        if (settings.speed != 0.1F)
        {
            AttributeInstance instance = target.getAttribute(Attributes.MOVEMENT_SPEED);

            if (instance != null)
            {
                instance.setBaseValue(settings.speed);
            }
        }

        for (IAbility ability : settings.abilities)
        {
            ability.update(target);
        }

        this.age++;
    }

    /* Morph and demorph handlers */

    /**
     * Morph into the current morph
     */
    public void morph(LivingEntity target)
    {
        this.updateHitbox(target);

        for (IAbility ability : this.getSettings().abilities)
        {
            ability.onMorph(target);
        }
    }

    /**
     * Demorph from the current morph
     */
    public void demorph(LivingEntity target)
    {
        /* The morph's box is re-applied every tick by update(); once the morph
         * is gone nothing runs again, so the last size it asked for would stick
         * to the player forever. This is the release. */
        clearSizeDefault(target);

        for (IAbility ability : this.getSettings().abilities)
        {
            ability.onDemorph(target);
        }
    }

    /* Adjusting size */

    protected void updateHitbox(LivingEntity target)
    {
        if (this.hitbox.enabled)
        {
            float height = target.isShiftKeyDown() ? this.hitbox.sneakingHeight : this.hitbox.height;

            this.updateSize(target, this.hitbox.width, height, this.hitbox.eye);
        }
        else
        {
            this.updateUserHitbox(target);
        }
    }

    protected void updateUserHitbox(LivingEntity target)
    {}

    public void updateSize(LivingEntity target, float width, float height)
    {
        updateSizeDefault(target, width, height);
    }

    /**
     * Update player's size based on given width and height
     */
    public void updateSize(LivingEntity target, float width, float height, float eyeFactor)
    {
        updateSizeDefault(target, width, height, eyeFactor);
    }

    public static void updateSizeDefault(LivingEntity target, float width, float height)
    {
        updateSizeDefault(target, width, height, 0.9F);
    }

    public static void updateSizeDefault(LivingEntity target, float width, float height, float eyeFactor)
    {
        float minEyeToHeadDifference = 0.1F;
        height = Math.max(height, minEyeToHeadDifference * 2);

        boolean applyEye = false;
        float eyeHeight = 0F;

        if (target instanceof Player && !Metamorph.disablePov.get())
        {
            applyEye = true;
            eyeHeight = height * eyeFactor;

            if (eyeHeight + minEyeToHeadDifference > height)
            {
                eyeHeight = height - minEyeToHeadDifference;
            }
        }

        if (sizeHandler != null)
        {
            sizeHandler.apply(target, width, height, eyeHeight, applyEye);
        }
    }

    public static void clearSizeDefault(LivingEntity target)
    {
        if (sizeHandler != null)
        {
            sizeHandler.clear(target);
        }
    }

    /* Safe shortcuts for activating action and attack */

    /**
     * Execute action with (or on) given player
     */
    public void action(LivingEntity target)
    {
        if (this.getSettings().action != null)
        {
            this.getSettings().action.execute(target, this);
        }
    }

    /**
     * Attack a target
     */
    public void attack(Entity target, LivingEntity source)
    {
        if (this.getSettings().attack != null)
        {
            this.getSettings().attack.attack(target, source);
        }
    }

    /**
     * Used when copying morphs. Subclasses must override.
     */
    public abstract AbstractMorph create();

    /**
     * Clone a morph
     */
    public final AbstractMorph copy()
    {
        AbstractMorph morph = this.create();
        assert (this.getClass().isInstance(morph));

        morph.copy(this);

        return morph;
    }

    /**
     * Copy this {@link AbstractMorph}. Subclasses with new data must override.
     */
    public void copy(AbstractMorph from)
    {
        this.name = from.name;
        this.displayName = from.displayName;
        this.favorite = from.favorite;
        this.settings = from.settings != null ? from.settings.copy() : null;
        this.activeSettings = from.activeSettings != null ? from.activeSettings.copy() : null;
        this.forcedSettings = from.forcedSettings;
        this.needSettingsUpdate = from.needSettingsUpdate;
        this.keybind = from.keybind;
        this.hitbox.copy(from.hitbox);
    }

    /* Getting size */

    /**
     * Get width of this morph
     */
    public abstract float getWidth(LivingEntity target);

    /**
     * Get height of this morph
     */
    public abstract float getHeight(LivingEntity target);

    /**
     * Get the eye height of this morph. Not used by updateSize.
     */
    public float getEyeHeight(LivingEntity target)
    {
        if (!Metamorph.disablePov.get())
        {
            return this.getHeight(target) * 0.9F;
        }
        else
        {
            return 1.62F;
        }
    }

    /**
     * Get the default sound that this morph makes when it is hurt
     */
    public final SoundEvent getHurtSound(LivingEntity target)
    {
        return getHurtSound(target, null);
    }

    public SoundEvent getHurtSound(LivingEntity target, DamageSource damageSource)
    {
        return null;
    }

    public SoundEvent getDeathSound(LivingEntity target)
    {
        return null;
    }

    /**
     * Make this return true if you override playStepSound(..)
     */
    public boolean hasCustomStepSound(LivingEntity target)
    {
        return false;
    }

    /**
     * Plays the sound that this morph makes when it takes a step.
     */
    public void playStepSound(LivingEntity target)
    {}

    /**
     * Called when the player just changed dimensions
     */
    public void onChangeDimension(Player player, int oldDim, int currentDim)
    {}

    /**
     * Check either if given object is the same as this morph
     */
    @Override
    public boolean equals(Object obj)
    {
        if (obj instanceof AbstractMorph)
        {
            AbstractMorph morph = (AbstractMorph) obj;

            return Objects.equals(this.name, morph.name) &&
                Objects.equals(this.displayName, morph.displayName) &&
                Objects.equals(this.hitbox, morph.hitbox) &&
                Objects.equals(this.forcedSettings ? this.settings : null, morph.forcedSettings ? morph.settings : null);
        }

        return super.equals(obj);
    }

    /**
     * Check whether the morph can be merged.
     */
    public boolean canMerge(AbstractMorph morph)
    {
        return false;
    }

    /**
     * Collect the data from previous morph
     */
    public void afterMerge(AbstractMorph morph)
    {}

    /**
     * Whether to activate the use target option in GUIs by default
     */
    public boolean useTargetDefault()
    {
        return false;
    }

    protected void mergeBasic(AbstractMorph morph)
    {
        this.displayName = morph.displayName;
        this.settings = morph.settings;
        this.forcedSettings = morph.forcedSettings;
        this.hitbox.copy(morph.hitbox);
    }

    /**
     * Reset data for editing
     */
    public void reset()
    {
        setActiveSettings(null);
        clearForcedSettings();
        this.hitbox.reset();
    }

    /* Reading / writing to NBT */

    public final CompoundTag toNBT()
    {
        CompoundTag tag = new CompoundTag();

        this.toNBT(tag);

        return tag;
    }

    /**
     * Save abstract morph's properties to NBT compound
     */
    public void toNBT(CompoundTag tag)
    {
        tag.putString("Name", this.name);

        if (this.forcedSettings)
        {
            CompoundTag settings = new CompoundTag();

            this.getSettings().toNBT(settings);

            if (!settings.isEmpty())
            {
                tag.put("Settings", settings);
            }
        }

        tag.putBoolean("ForcedSettings", this.forcedSettings);

        if (this.displayName != null && !this.displayName.isEmpty())
        {
            tag.putString("DisplayName", this.displayName);
        }

        if (this.favorite)
        {
            tag.putBoolean("Favorite", this.favorite);
        }

        if (this.keybind >= 0)
        {
            tag.putInt("Keybind", this.keybind);
        }

        if (!this.hitbox.isDefault())
        {
            tag.put("Hitbox", this.hitbox.toNBT());
        }
    }

    /**
     * Read abstract morph's properties from NBT compound
     */
    public void fromNBT(CompoundTag tag)
    {
        this.reset();

        this.name = tag.getString("Name");

        boolean hasForcedSettings = false;
        if (tag.contains("ForcedSettings"))
        {
            hasForcedSettings = tag.getBoolean("ForcedSettings");
        }

        if (tag.contains("Settings"))
        {
            this.settings = new MorphSettings();
            this.settings.fromNBT(tag.getCompound("Settings"));

            if (hasForcedSettings)
            {
                this.forcedSettings = true;
            }
        }

        if (tag.contains("DisplayName"))
        {
            this.displayName = tag.getString("DisplayName");
        }

        if (tag.contains("Favorite"))
        {
            this.favorite = tag.getBoolean("Favorite");
        }

        if (tag.contains("Keybind"))
        {
            this.keybind = tag.getInt("Keybind");
        }

        if (tag.contains("Hitbox"))
        {
            this.hitbox.fromNBT(tag.getCompound("Hitbox"));
        }
    }
}
