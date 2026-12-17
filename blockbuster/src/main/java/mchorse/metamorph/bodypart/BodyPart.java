package mchorse.metamorph.bodypart;

import java.util.Objects;

import javax.vecmath.Matrix4f;
import javax.vecmath.Vector3f;
import javax.vecmath.Vector4f;

import mchorse.blockbuster.legacy.LegacyIdMap;
import mchorse.mclib.utils.Interpolation;
import mchorse.mclib.utils.MatrixUtils;
import mchorse.mclib.utils.NBTUtils;
import mchorse.metamorph.api.Morph;
import mchorse.metamorph.api.MorphUtils;
import mchorse.metamorph.api.morphs.AbstractMorph;
import mchorse.metamorph.api.morphs.EntityMorphLimbs;
import mchorse.metamorph.api.morphs.utils.Animation;
import mchorse.metamorph.api.morphs.utils.IAnimationProvider;
import mchorse.metamorph.api.morphs.utils.IMorphGenerator;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public class BodyPart
{
    public static Vector3f cachedTranslation = new Vector3f();

    public static boolean recording = false;

    public Matrix4f lastMatrix = null;

    public LivingEntity entity;

    public Morph morph = new Morph();
    public ItemStack[] slots = new ItemStack[] {ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY};

    protected CompoundTag[] loadedSlots = new CompoundTag[6];
    public Vector3f translate = new Vector3f();
    public Vector3f scale = new Vector3f(1, 1, 1);
    public Vector3f rotate = new Vector3f(180, 0, 0);
    public boolean useTarget = false;
    public boolean enabled = true;
    public boolean animate = true;
    public String limb = "";

    protected String loadedLimb;

    private Vector3f lastTranslate;
    private Vector3f lastScale;
    private Vector3f lastRotate;

    public void addTranslation(double x, double y, double z, boolean local)
    {
        Vector4f trans = new Vector4f((float) x, (float) y, (float) z, 1);

        if (local)
        {
            float rotX = (float) Math.toRadians(this.rotate.x);
            float rotY = (float) Math.toRadians(this.rotate.y);
            float rotZ = (float) Math.toRadians(this.rotate.z);

            MatrixUtils.getRotationMatrix(rotX, rotY, rotZ, MatrixUtils.RotationOrder.XYZ).transform(trans);
        }

        this.translate.add(new Vector3f(trans.x, trans.y, trans.z));
    }

    public boolean translateLegacyLimb()
    {
        if (this.limb == null || this.limb.isEmpty())
        {
            return false;
        }

        String translated = EntityMorphLimbs.translate(this.limb);

        if (translated.equals(this.limb))
        {
            return false;
        }

        this.loadedLimb = this.limb;
        this.limb = translated;

        return true;
    }

    protected String limbForNBT()
    {
        if (this.loadedLimb != null && this.limb.equals(EntityMorphLimbs.translate(this.loadedLimb)))
        {
            return this.loadedLimb;
        }

        return this.limb;
    }

    public void updateEntity()
    {
        if (this.entity == null)
        {
            return;
        }

        for (int i = 0; i < this.slots.length; i++)
        {
            this.entity.setItemSlot(EquipmentSlot.values()[i], this.slots[i]);
        }
    }

    public void update(AbstractMorph parent, LivingEntity entity)
    {
        entity = this.useTarget ? entity : this.entity;

        if (entity != null && this.enabled)
        {
            if (!this.useTarget)
            {
                this.entity.tickCount++;
            }

            AbstractMorph morph = this.morph.get();

            if (morph != null)
            {
                float bodyYaw = entity.yBodyRot;
                float prevBodyYaw = entity.yBodyRotO;
                float headYaw = entity.yHeadRot;
                float prevHeadYaw = entity.yHeadRotO;

                entity.yHeadRot = entity.yHeadRot - entity.yBodyRot;
                entity.yHeadRotO = entity.yHeadRotO - entity.yBodyRotO;
                entity.yBodyRot = entity.yBodyRotO = 0;

                morph.update(entity);

                entity.yBodyRot = bodyYaw;
                entity.yBodyRotO = prevBodyYaw;
                entity.yHeadRot = headYaw;
                entity.yHeadRotO = prevHeadYaw;
            }
        }
    }

    Vector3f getLastTranslate()
    {
        return this.lastTranslate;
    }

    Vector3f getLastScale()
    {
        return this.lastScale;
    }

    Vector3f getLastRotate()
    {
        return this.lastRotate;
    }

    public boolean canMerge(BodyPart part)
    {
        this.morph.set(part.morph.copy());

        if (Objects.equals(this.limb, part.limb))
        {
            this.lastTranslate = new Vector3f(this.translate);
            this.lastScale = new Vector3f(this.scale);
            this.lastRotate = new Vector3f(this.rotate);
        }
        else
        {
            this.lastTranslate = null;
            this.lastScale = null;
            this.lastRotate = null;
        }

        this.translate.set(part.translate);
        this.scale.set(part.scale);
        this.rotate.set(part.rotate);
        this.useTarget = part.useTarget;
        this.enabled = part.enabled;
        this.animate = part.animate;

        for (int i = 0; i < part.slots.length; i++)
        {
            this.slots[i] = part.slots[i];
            this.loadedSlots[i] = part.loadedSlots[i];
        }

        this.limb = part.limb;
        this.loadedLimb = part.loadedLimb;

        return true;
    }

    public void pause(BodyPart previous, int offset)
    {
        if (previous != null && Objects.equals(this.limb, previous.limb))
        {
            this.lastTranslate = new Vector3f(previous.translate);
            this.lastScale = new Vector3f(previous.scale);
            this.lastRotate = new Vector3f(previous.rotate);
        }

        MorphUtils.pause(this.morph.get(), previous == null ? null : previous.morph.get(), offset);
    }

    public BodyPart genCurrentBodyPart(AbstractMorph morph, float partialTicks)
    {
        BodyPart part = this.copy();

        if (morph instanceof IAnimationProvider)
        {
            Animation animation = ((IAnimationProvider) morph).getAnimation();

            if (animation.isInProgress() && this.lastTranslate != null && this.animate)
            {
                Interpolation inter = animation.interp;
                float factor = animation.getFactor(partialTicks);

                part.translate.x = inter.interpolate(this.lastTranslate.x, this.translate.x, factor);
                part.translate.y = inter.interpolate(this.lastTranslate.y, this.translate.y, factor);
                part.translate.z = inter.interpolate(this.lastTranslate.z, this.translate.z, factor);
                part.scale.x = inter.interpolate(this.lastScale.x, this.scale.x, factor);
                part.scale.y = inter.interpolate(this.lastScale.y, this.scale.y, factor);
                part.scale.z = inter.interpolate(this.lastScale.z, this.scale.z, factor);
                part.rotate.x = inter.interpolate(this.lastRotate.x, this.rotate.x, factor);
                part.rotate.y = inter.interpolate(this.lastRotate.y, this.rotate.y, factor);
                part.rotate.z = inter.interpolate(this.lastRotate.z, this.rotate.z, factor);
            }
        }

        if (this.morph.get() instanceof IMorphGenerator)
        {
            IMorphGenerator generator = (IMorphGenerator) this.morph.get();

            if (generator.canGenerate())
            {
                part.morph.setDirect(generator.genCurrentMorph(partialTicks));
            }
        }

        return part;
    }

    @Override
    public boolean equals(Object obj)
    {
        if (obj instanceof BodyPart)
        {
            BodyPart part = (BodyPart) obj;

            boolean result = Objects.equals(this.morph, part.morph);
            result = result && Objects.equals(this.translate, part.translate);
            result = result && Objects.equals(this.scale, part.scale);
            result = result && Objects.equals(this.rotate, part.rotate);
            result = result && this.useTarget == part.useTarget;
            result = result && this.enabled == part.enabled;
            result = result && this.animate == part.animate;

            for (int i = 0; i < this.slots.length; i++)
            {
                result = result && ItemStack.matches(this.slots[i], part.slots[i]);
            }

            result = result && Objects.equals(this.limb, part.limb);

            return result;
        }

        return super.equals(obj);
    }

    public BodyPart copy()
    {
        BodyPart part = new BodyPart();

        part.morph.copy(this.morph);
        part.translate.set(this.translate);
        part.scale.set(this.scale);
        part.rotate.set(this.rotate);
        part.useTarget = this.useTarget;
        part.enabled = this.enabled;
        part.animate = this.animate;

        for (int i = 0; i < this.slots.length; i++)
        {
            part.slots[i] = this.slots[i];
            part.loadedSlots[i] = this.loadedSlots[i];
        }

        part.limb = this.limb;
        part.loadedLimb = this.loadedLimb;

        return part;
    }

    public void fromNBT(CompoundTag tag)
    {
        if (tag.contains("Morph", Tag.TAG_COMPOUND))
        {
            this.morph.fromNBT(tag.getCompound("Morph"));
        }

        if (tag.contains("Items", Tag.TAG_LIST))
        {
            ListTag items = tag.getList("Items", Tag.TAG_COMPOUND);

            for (int i = 0, c = Math.min(items.size(), this.slots.length); i < c; i++)
            {
                CompoundTag compound = items.getCompound(i);

                ItemStack stack = LegacyIdMap.itemStack(compound);

                this.slots[i] = stack;
                this.loadedSlots[i] = stack.isEmpty() ? null : compound.copy();
            }
        }

        NBTUtils.readFloatList(tag.getList("T", Tag.TAG_FLOAT), this.translate);
        NBTUtils.readFloatList(tag.getList("S", Tag.TAG_FLOAT), this.scale);
        NBTUtils.readFloatList(tag.getList("R", Tag.TAG_FLOAT), this.rotate);

        if (tag.contains("Target")) this.useTarget = tag.getBoolean("Target");
        if (tag.contains("Enabled")) this.enabled = tag.getBoolean("Enabled");
        if (tag.contains("Animate")) this.animate = tag.getBoolean("Animate");
        if (tag.contains("Limb")) this.limb = tag.getString("Limb");

        this.loadedLimb = null;
    }

    public void toNBT(CompoundTag tag)
    {
        CompoundTag morph = this.morph.toNBT();

        if (morph != null)
        {
            tag.put("Morph", morph);
        }

        ListTag list = new ListTag();
        int empty = 0;

        for (int i = 0; i < this.slots.length; i++)
        {
            CompoundTag compound = new CompoundTag();
            ItemStack stack = this.slots[i];

            if (!stack.isEmpty())
            {
                if (this.loadedSlots[i] != null)
                {
                    compound = this.loadedSlots[i].copy();
                }
                else
                {
                    compound = (CompoundTag) stack.save(net.minecraft.core.RegistryAccess.EMPTY, compound);
                }
            }
            else
            {
                empty += 1;
            }

            list.add(compound);
        }

        if (empty != this.slots.length)
        {
            tag.put("Items", list);
        }

        if (this.translate.x != 0 || this.translate.y != 0 || this.translate.z != 0)
        {
            tag.put("T", NBTUtils.writeFloatList(new ListTag(), this.translate));
        }

        if (this.scale.x != 1 || this.scale.y != 1 || this.scale.z != 1)
        {
            tag.put("S", NBTUtils.writeFloatList(new ListTag(), this.scale));
        }

        if (this.rotate.x != 180 || this.rotate.y != 0 || this.rotate.z != 0)
        {
            tag.put("R", NBTUtils.writeFloatList(new ListTag(), this.rotate));
        }

        if (this.useTarget) tag.putBoolean("Target", this.useTarget);
        if (!this.enabled) tag.putBoolean("Enabled", this.enabled);
        if (!this.animate) tag.putBoolean("Animate", this.animate);
        String limb = this.limbForNBT();

        if (!limb.isEmpty()) tag.putString("Limb", limb);
    }
}
