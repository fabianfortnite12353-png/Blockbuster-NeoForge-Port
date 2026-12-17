package mchorse.blockbuster_pack.morphs;

import mchorse.blockbuster.legacy.LegacyParticleTypes;
import mchorse.mclib.utils.Interpolations;
import mchorse.metamorph.api.MorphManager;
import mchorse.metamorph.api.MorphUtils;
import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import javax.vecmath.Matrix3f;
import javax.vecmath.Vector3d;
import javax.vecmath.Vector3f;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Random;

public class ParticleMorph extends AbstractMorph
{
    private static final int[] EMPTY_ARGS = {};

    public static final String DEFAULT_TYPE = "explode";

    public static final boolean ALWAYS_SPAWN = true;

    public interface Emission
    {
        void emit(double x, double y, double z, double sx, double sy, double sz);
    }

    /* Common arguments */
    public ParticleMode mode = ParticleMode.VANILLA;
    public int frequency = 2;
    public int duration = -1;
    public int delay = 0;
    public int cap = 2500;

    /* Vanilla parameters */
    public String vanillaType = DEFAULT_TYPE;
    public double vanillaX;
    public double vanillaY;
    public double vanillaZ;
    public double vanillaDX = 0.1;
    public double vanillaDY = 0.1;
    public double vanillaDZ = 0.1;
    public double speed = 0.1;
    public int count = 10;
    public boolean localRotation = true;
    public int[] arguments = EMPTY_ARGS;

    /* Morph parameters */
    public AbstractMorph morph;
    public MorphParticle.MovementType movementType = MorphParticle.MovementType.OUT;
    public boolean yaw = true;
    public boolean pitch = true;
    public boolean sequencer;
    public boolean random;
    public int fade = 10;
    public int lifeSpan = 50;
    public int maximum = 25;

    public Vector3d lastGlobal = new Vector3d();
    public Matrix3f lastRotation = new Matrix3f();
    int tick;
    List<MorphParticle> morphParticles = new ArrayList<MorphParticle>();
    int morphIndex;
    public Random rand = new Random();

    public ParticleMorph()
    {
        super();

        this.name = "particle";
        this.lastRotation.setIdentity();
    }

    public AbstractMorph getMorph()
    {
        AbstractMorph morph = this.morph;

        if (this.sequencer && morph instanceof SequencerMorph)
        {
            SequencerMorph seq = (SequencerMorph) morph;

            morph = this.random ? seq.getRandom() : seq.get(this.morphIndex++ % seq.morphs.size());
        }

        return MorphUtils.copy(morph.copy());
    }

    public boolean isAlive()
    {
        return this.duration < 0 || this.tick < this.duration;
    }

    public boolean shouldFire()
    {
        return this.frequency != 0 && this.tick >= this.delay && this.tick % this.frequency == 0 && this.isAlive();
    }

    public int particlesPerSecond()
    {
        return (int) (20 / (float) this.frequency * this.count);
    }

    public boolean withinCap()
    {
        if (this.mode == ParticleMode.VANILLA)
        {
            return this.particlesPerSecond() <= this.cap;
        }

        return this.maximum <= this.cap;
    }

    public int getTick()
    {
        return this.tick;
    }

    public void setTick(int tick)
    {
        this.tick = tick;
    }

    public List<MorphParticle> getMorphParticles()
    {
        return this.morphParticles;
    }

    @Override
    public void update(LivingEntity target)
    {
        super.update(target);

        boolean client = target.level().isClientSide;

        if (this.shouldFire())
        {
            if (this.withinCap() && client)
            {
                if (this.mode == ParticleMode.VANILLA && this.vanillaType != null)
                {
                    this.emitVanilla(target);
                }
                else if (this.mode == ParticleMode.MORPH && this.morph != null && this.morphParticles.size() < this.maximum)
                {
                    for (int i = 0; i < this.count && this.morphParticles.size() < this.maximum; i++)
                    {
                        this.morphParticles.add(new MorphParticle(this));
                    }
                }
            }
        }

        /* Update morph based particles */
        if (client)
        {
            Iterator<MorphParticle> it = this.morphParticles.iterator();

            while (it.hasNext())
            {
                MorphParticle particle = it.next();

                particle.update(target);

                if (particle.isDead())
                {
                    it.remove();
                }
            }
        }

        this.tick++;
    }

    private void emitVanilla(LivingEntity target)
    {
        ParticleOptions effect = LegacyParticleTypes.create(this.vanillaType, this.arguments);

        if (effect == null)
        {
            return;
        }

        this.emitVanilla((x, y, z, sx, sy, sz) ->
            target.level().addParticle(effect, ALWAYS_SPAWN, x, y, z, sx, sy, sz));
    }

    int emitVanilla(Emission sink)
    {
        double x = this.lastGlobal.x + this.vanillaX;
        double y = this.lastGlobal.y + this.vanillaY;
        double z = this.lastGlobal.z + this.vanillaZ;

        Vector3f vector = new Vector3f(0, 0, 0);

        for (int i = 0; i < this.count; i++)
        {
            double dx = this.rand.nextGaussian() * this.vanillaDX;
            double dy = this.rand.nextGaussian() * this.vanillaDY;
            double dz = this.rand.nextGaussian() * this.vanillaDZ;
            double sx = this.rand.nextGaussian() * this.speed;
            double sy = this.rand.nextGaussian() * this.speed;
            double sz = this.rand.nextGaussian() * this.speed;

            if (this.localRotation)
            {
                vector.set((float) dx, (float) dy, (float) dz);
                this.lastRotation.transform(vector);

                dx = vector.x;
                dy = vector.y;
                dz = vector.z;
            }

            try
            {
                sink.emit(x + dx, y + dy, z + dz, sx, sy, sz);
            }
            catch (Throwable e)
            {}
        }

        return this.count;
    }

    @Override
    public boolean equals(Object obj)
    {
        boolean result = super.equals(obj);

        if (obj instanceof ParticleMorph)
        {
            ParticleMorph particle = (ParticleMorph) obj;

            /* Common properties */
            result = result && this.mode == particle.mode;
            result = result && this.frequency == particle.frequency;
            result = result && this.duration == particle.duration;
            result = result && this.delay == particle.delay;
            result = result && this.cap == particle.cap;

            /* Vanilla properties */
            result = result && Objects.equals(this.vanillaType, particle.vanillaType);
            result = result && this.vanillaX == particle.vanillaX;
            result = result && this.vanillaY == particle.vanillaY;
            result = result && this.vanillaZ == particle.vanillaZ;
            result = result && this.vanillaDX == particle.vanillaDX;
            result = result && this.vanillaDY == particle.vanillaDY;
            result = result && this.vanillaDZ == particle.vanillaDZ;
            result = result && this.speed == particle.speed;
            result = result && this.count == particle.count;
            result = result && this.localRotation == particle.localRotation;

            boolean sameArgs = false;

            if (this.arguments.length == particle.arguments.length)
            {
                int same = 0;

                for (int i = 0; i < this.arguments.length; i++)
                {
                    if (this.arguments[i] == particle.arguments[i])
                    {
                        same++;
                    }
                }

                sameArgs = same == this.arguments.length;
            }

            result = result && sameArgs;

            result = result && Objects.equals(this.morph, particle.morph);
            result = result && this.movementType == particle.movementType;
            result = result && this.yaw == particle.yaw;
            result = result && this.pitch == particle.pitch;
            result = result && this.sequencer == particle.sequencer;
            result = result && this.random == particle.random;
            result = result && this.fade == particle.fade;
            result = result && this.lifeSpan == particle.lifeSpan;
            result = result && this.maximum == particle.maximum;
        }

        return result;
    }

    @Override
    public boolean canMerge(AbstractMorph morph)
    {
        if (morph instanceof ParticleMorph)
        {
            this.copy(morph);
            this.tick = this.morphIndex = 0;

            return true;
        }

        return super.canMerge(morph);
    }

    @Override
    public boolean useTargetDefault()
    {
        return true;
    }

    @Override
    public AbstractMorph create()
    {
        return new ParticleMorph();
    }

    @Override
    public void copy(AbstractMorph from)
    {
        super.copy(from);

        if (from instanceof ParticleMorph)
        {
            ParticleMorph morph = (ParticleMorph) from;

            this.mode = morph.mode;
            this.frequency = morph.frequency;
            this.duration = morph.duration;
            this.delay = morph.delay;
            this.cap = morph.cap;

            this.vanillaType = morph.vanillaType;
            this.vanillaX = morph.vanillaX;
            this.vanillaY = morph.vanillaY;
            this.vanillaZ = morph.vanillaZ;
            this.vanillaDX = morph.vanillaDX;
            this.vanillaDY = morph.vanillaDY;
            this.vanillaDZ = morph.vanillaDZ;
            this.speed = morph.speed;
            this.count = morph.count;
            this.localRotation = morph.localRotation;
            this.arguments = morph.arguments;

            this.morph = MorphUtils.copy(morph.morph);
            this.movementType = morph.movementType;
            this.yaw = morph.yaw;
            this.pitch = morph.pitch;
            this.sequencer = morph.sequencer;
            this.random = morph.random;
            this.fade = morph.fade;
            this.lifeSpan = morph.lifeSpan;
            this.maximum = morph.maximum;
        }
    }

    @Override
    public float getWidth(LivingEntity target)
    {
        return 0.6F;
    }

    @Override
    public float getHeight(LivingEntity target)
    {
        return 1.8F;
    }

    @Override
    public void fromNBT(CompoundTag tag)
    {
        super.fromNBT(tag);

        if (tag.contains("Mode")) this.mode = tag.getString("Mode").equals(ParticleMode.MORPH.type) ? ParticleMode.MORPH : ParticleMode.VANILLA;
        if (tag.contains("Frequency")) this.frequency = tag.getInt("Frequency");
        if (tag.contains("Duration")) this.duration = tag.getInt("Duration");
        if (tag.contains("Delay")) this.delay = tag.getInt("Delay");
        if (tag.contains("Cap")) this.cap = tag.getInt("Cap");

        if (tag.contains("Type")) this.vanillaType = tag.getString("Type");
        if (tag.contains("X")) this.vanillaX = tag.getDouble("X");
        if (tag.contains("Y")) this.vanillaY = tag.getDouble("Y");
        if (tag.contains("Z")) this.vanillaZ = tag.getDouble("Z");
        if (tag.contains("DX")) this.vanillaDX = tag.getDouble("DX");
        if (tag.contains("DY")) this.vanillaDY = tag.getDouble("DY");
        if (tag.contains("DZ")) this.vanillaDZ = tag.getDouble("DZ");
        if (tag.contains("Speed")) this.speed = tag.getDouble("Speed");
        if (tag.contains("Count")) this.count = tag.getInt("Count");
        if (tag.contains("LocalRotation")) this.localRotation = tag.getBoolean("LocalRotation");
        if (tag.contains("Args")) this.arguments = tag.getIntArray("Args");

        if (tag.contains("Morph")) this.morph = MorphManager.INSTANCE.morphFromNBT(tag.getCompound("Morph"));
        if (tag.contains("Movement")) this.movementType = MorphParticle.MovementType.getType(tag.getString("Movement"));
        if (tag.contains("Yaw")) this.yaw = tag.getBoolean("Yaw");
        if (tag.contains("Pitch")) this.pitch = tag.getBoolean("Pitch");
        if (tag.contains("Sequencer")) this.sequencer = tag.getBoolean("Sequencer");
        if (tag.contains("Random")) this.random = tag.getBoolean("Random");
        if (tag.contains("Fade")) this.fade = tag.getInt("Fade");
        if (tag.contains("Life")) this.lifeSpan = tag.getInt("Life");
        if (tag.contains("Max")) this.maximum = tag.getInt("Max");
    }

    @Override
    public void toNBT(CompoundTag tag)
    {
        super.toNBT(tag);

        if (this.mode != ParticleMode.VANILLA) tag.putString("Mode", this.mode.type);
        if (this.frequency != 2) tag.putInt("Frequency", this.frequency);
        if (this.duration != -1) tag.putInt("Duration", this.duration);
        if (this.delay != 0) tag.putInt("Delay", this.delay);
        if (this.cap != 2500) tag.putInt("Cap", this.cap);

        if (!DEFAULT_TYPE.equals(this.vanillaType)) tag.putString("Type", this.vanillaType);
        if (this.vanillaX != 0) tag.putDouble("X", this.vanillaX);
        if (this.vanillaY != 0) tag.putDouble("Y", this.vanillaY);
        if (this.vanillaZ != 0) tag.putDouble("Z", this.vanillaZ);
        if (this.vanillaDX != 0.1) tag.putDouble("DX", this.vanillaDX);
        if (this.vanillaDY != 0.1) tag.putDouble("DY", this.vanillaDY);
        if (this.vanillaDZ != 0.1) tag.putDouble("DZ", this.vanillaDZ);
        if (this.speed != 0.1) tag.putDouble("Speed", this.speed);
        if (this.count != 10) tag.putInt("Count", this.count);
        if (!this.localRotation) tag.putBoolean("LocalRotation", this.localRotation);
        if (this.arguments.length != 0) tag.putIntArray("Args", this.arguments);

        if (this.morph != null)
        {
            CompoundTag morph = new CompoundTag();

            this.morph.toNBT(morph);
            tag.put("Morph", morph);
        }

        if (this.movementType != MorphParticle.MovementType.OUT) tag.putString("Movement", this.movementType.id);
        if (!this.yaw) tag.putBoolean("Yaw", this.yaw);
        if (!this.pitch) tag.putBoolean("Pitch", this.pitch);
        if (this.sequencer) tag.putBoolean("Sequencer", this.sequencer);
        if (this.random) tag.putBoolean("Random", this.random);
        if (this.fade != 10) tag.putInt("Fade", this.fade);
        if (this.lifeSpan != 50) tag.putInt("Life", this.lifeSpan);
        if (this.maximum != 25) tag.putInt("Max", this.maximum);
    }

    public static class MorphParticle
    {
        public ParticleMorph parent;
        public AbstractMorph morph;
        public MovementType movementType;

        public float targetX;
        public float targetY;
        public float targetZ;

        public float x;
        public float y;
        public float z;
        public float prevX;
        public float prevY;
        public float prevZ;

        public float yaw;
        public float pitch;
        public float prevYaw;
        public float prevPitch;

        public int timer;

        public MorphParticle(ParticleMorph morph)
        {
            this.parent = morph;
            this.morph = morph.getMorph();
            this.movementType = morph.movementType;
            this.movementType.calculateInitial(this);

            /* Stupid workaround to fix initial rotation */
            this.timer = 1;
            this.movementType.calculate(this);
            this.calculateRotation();
            this.movementType.calculateInitial(this);

            this.prevYaw = this.yaw;
            this.prevPitch = this.pitch;
        }

        public void update(LivingEntity entity)
        {
            this.timer++;
            this.prevX = this.x;
            this.prevY = this.y;
            this.prevZ = this.z;
            this.prevYaw = this.yaw;
            this.prevPitch = this.pitch;

            this.movementType.calculate(this);
            this.calculateRotation();

            this.morph.update(entity);
        }

        public void calculateRotation()
        {
            double dX = this.x - this.prevX;
            double dY = this.y - this.prevY;
            double dZ = this.z - this.prevZ;

            double horizontalDistance = (double) Mth.sqrt((float) (dX * dX + dZ * dZ));
            this.yaw = (float) (180 - Mth.atan2(dZ, dX) * 180 / Math.PI) + 90;
            this.pitch = (float) (Mth.atan2(dY, horizontalDistance) * 180 / Math.PI);
        }

        public boolean isDead()
        {
            return this.timer >= this.parent.lifeSpan;
        }

        public float getFactor()
        {
            return this.parent.lifeSpan == 0 ? 1 : this.timer / (float) this.parent.lifeSpan;
        }

        public static enum MovementType
        {
            OUT("out")
            {
                @Override
                public void calculateInitial(MorphParticle particle)
                {
                    particle.targetX = (particle.parent.rand.nextFloat() * 2 - 1) * (float) particle.parent.vanillaDX;
                    particle.targetY = (particle.parent.rand.nextFloat() * 2 - 1) * (float) particle.parent.vanillaDY;
                    particle.targetZ = (particle.parent.rand.nextFloat() * 2 - 1) * (float) particle.parent.vanillaDZ;

                    particle.x = particle.prevX = 0;
                    particle.y = particle.prevY = 0;
                    particle.z = particle.prevZ = 0;
                }

                @Override
                public void calculate(MorphParticle particle)
                {
                    float factor = particle.getFactor();

                    particle.x = Interpolations.lerp(0, particle.targetX, factor);
                    particle.y = Interpolations.lerp(0, particle.targetY, factor);
                    particle.z = Interpolations.lerp(0, particle.targetZ, factor);
                }
            },
            IN("in")
            {
                @Override
                public void calculateInitial(MorphParticle particle)
                {
                    particle.targetX = particle.x = particle.prevX = (particle.parent.rand.nextFloat() * 2 - 1) * (float) particle.parent.vanillaDX;
                    particle.targetY = particle.y = particle.prevY = (particle.parent.rand.nextFloat() * 2 - 1) * (float) particle.parent.vanillaDY;
                    particle.targetZ = particle.z = particle.prevZ = (particle.parent.rand.nextFloat() * 2 - 1) * (float) particle.parent.vanillaDZ;
                }

                @Override
                public void calculate(MorphParticle particle)
                {
                    float factor = particle.getFactor();

                    particle.x = Interpolations.lerp(particle.targetX, 0, factor);
                    particle.y = Interpolations.lerp(particle.targetY, 0, factor);
                    particle.z = Interpolations.lerp(particle.targetZ, 0, factor);
                }
            },
            DROP("drop")
            {
                @Override
                public void calculateInitial(MorphParticle particle)
                {
                    particle.x = particle.prevX = (particle.parent.rand.nextFloat() * 2 - 1) * (float) particle.parent.vanillaDX;
                    particle.y = particle.prevY = (particle.parent.rand.nextFloat() * 2 - 1) * (float) particle.parent.vanillaDY;
                    particle.z = particle.prevZ = (particle.parent.rand.nextFloat() * 2 - 1) * (float) particle.parent.vanillaDZ;
                }

                @Override
                public void calculate(MorphParticle particle)
                {
                    if (particle.targetY < 5)
                    {
                        particle.targetY += 0.02F;
                    }

                    particle.y -= particle.targetY;
                }
            };

            public final String id;

            public static MovementType getType(String id)
            {
                for (MovementType type : values())
                {
                    if (type.id.equals(id)) return type;
                }

                return OUT;
            }

            private MovementType(String type)
            {
                this.id = type;
            }

            public abstract void calculateInitial(MorphParticle particle);

            public abstract void calculate(MorphParticle particle);
        }
    }

    public static enum ParticleMode
    {
        VANILLA("vanilla"), MORPH("morph");

        public final String type;

        private ParticleMode(String type)
        {
            this.type = type;
        }
    }
}
