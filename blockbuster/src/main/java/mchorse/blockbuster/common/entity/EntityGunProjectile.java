package mchorse.blockbuster.common.entity;

import java.util.Optional;
import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.common.GunProps;
import mchorse.blockbuster.network.Dispatcher;
import mchorse.blockbuster.network.common.guns.PacketGunProjectile;
import mchorse.blockbuster.network.common.guns.PacketGunProjectileSpawnData;
import mchorse.blockbuster.network.common.guns.PacketGunProjectileVanish;
import mchorse.blockbuster.network.common.guns.PacketGunStuck;
import mchorse.metamorph.api.Morph;
import mchorse.metamorph.api.MorphManager;
import mchorse.metamorph.api.MorphUtils;
import mchorse.metamorph.api.morphs.AbstractMorph;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class EntityGunProjectile extends Projectile
{
    public GunProps props;
    public AbstractMorph original;
    public Morph morph = new Morph();
    public int hits;
    public int impact;
    public boolean vanish;
    public int vanishDelay;
    public boolean stuck;

    public int ticksExisted;

    /* Syncing on the client side the position */
    public int updatePos;
    public double targetX;
    public double targetY;
    public double targetZ;

    public double initMX;
    public double initMY;
    public double initMZ;

    public boolean setInit;

    public EntityGunProjectile(EntityType<? extends EntityGunProjectile> type, Level world)
    {
        super(type, world);

        this.impact = -1;
    }

    public EntityGunProjectile(Level world, GunProps props, AbstractMorph morph)
    {
        this(Blockbuster.GUN_PROJECTILE, world);

        this.props = props;
        this.morph.setDirect(morph);
        this.original = this.morph.copy();

        if (props != null)
        {
            this.setHitbox(props.hitboxX, props.hitboxY);
        }
    }

    private void setHitbox(float width, float height)
    {
        this.refreshDimensions();
    }

    public void shootFrom(Entity thrower)
    {
        if (thrower instanceof EntityActor.EntityFakePlayer fake && fake.actor != null)
        {
            thrower = fake.actor;
        }

        this.setOwner(thrower);
    }

    public void setInitialMotion()
    {
        Vec3 v = this.getDeltaMovement();

        this.initMX = v.x;
        this.initMY = v.y;
        this.initMZ = v.z;
    }

    public PacketGunProjectileSpawnData buildSpawnData()
    {
        CompoundTag propsTag = this.props == null ? null : this.props.toNBT();
        CompoundTag morphTag = this.morph.get() == null ? null : this.morph.toNBT();

        return new PacketGunProjectileSpawnData(this.getId(), propsTag, morphTag, this.initMX, this.initMY, this.initMZ);
    }

    public void applySpawnData(PacketGunProjectileSpawnData message)
    {
        if (message.props != null)
        {
            this.props = new GunProps(message.props);
            this.setHitbox(this.props.hitboxX, this.props.hitboxY);
        }

        if (message.morph != null)
        {
            this.morph.fromNBT(message.morph);
        }

        this.initMX = message.initMX;
        this.initMY = message.initMY;
        this.initMZ = message.initMZ;
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player)
    {
        super.startSeenByPlayer(player);

        Dispatcher.sendTo(this.buildSpawnData(), player);
    }

    @Override
    protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder)
    {}

    @Override
    public void tick()
    {
        this.ticksExisted++;

        if (this.vanish)
        {
            if (!this.level().isClientSide && this.vanishDelay <= 0)
            {
                this.discard();
            }

            if (this.vanishDelay > 0)
            {
                this.vanishDelay--;
            }
        }

        if (!this.level().hasChunkAt(this.blockPosition()))
        {
            this.discard();
        }

        if (this.level().isClientSide && !this.setInit)
        {
            this.setInit = true;
            this.setDeltaMovement(this.initMX, this.initMY, this.initMZ);
        }

        if (!this.stuck)
        {
            Vec3 velocity = this.getDeltaMovement();
            Vec3 position = this.position();
            Vec3 next = position.add(velocity);
            Entity entity = null;

            HitResult result = this.level().clip(new ClipContext(position, next, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));

            if (result != null && result.getType() != HitResult.Type.MISS)
            {
                next = result.getLocation();
            }
            else
            {
                result = null;
            }

            if (this.props != null && !this.props.ignoreEntities)
            {
                AABB searchBox = this.getBoundingBox().expandTowards(velocity).inflate(1.0D);
                double dist = 0.0D;

                for (Entity current : this.level().getEntities(this, searchBox, e -> !(e instanceof EntityGunProjectile) && e != this.getOwner() && e.isPickable()))
                {
                    AABB box = current.getBoundingBox().inflate(0.30000001192092896D);
                    Optional<Vec3> ray = box.clip(position, next);

                    if (ray.isPresent())
                    {
                        double d1 = position.distanceToSqr(ray.get());

                        if (d1 < dist || dist == 0.0D)
                        {
                            entity = current;
                            dist = d1;
                        }
                    }
                }
            }

            if (entity != null)
            {
                result = new EntityHitResult(entity);
            }

            /* Update position */
            this.setPosRaw(position.x + velocity.x, position.y + velocity.y, position.z + velocity.z);

            if (result != null)
            {
                boolean portal = result.getType() == HitResult.Type.BLOCK
                    && this.level().getBlockState(((BlockHitResult) result).getBlockPos()).is(Blocks.NETHER_PORTAL);

                if (!portal)
                {
                    this.onImpact(result);
                }
            }

            velocity = this.getDeltaMovement();
            float distance = Mth.sqrt((float) (velocity.x * velocity.x + velocity.z * velocity.z));

            this.setYRot((float) (Mth.atan2(velocity.x, velocity.z) * (180D / Math.PI)));
            this.setXRot((float) (Mth.atan2(velocity.y, distance) * (180D / Math.PI)));
            this.setXRot(lerpRotation(this.xRotO, this.getXRot()));
            this.setYRot(lerpRotation(this.yRotO, this.getYRot()));

            float friction = this.props == null ? 1F : this.props.friction;

            if (this.isInWater())
            {
                for (int j = 0; j < 4; ++j)
                {
                    this.level().addParticle(ParticleTypes.BUBBLE, this.getX() - velocity.x * 0.25D, this.getY() - velocity.y * 0.25D, this.getZ() - velocity.z * 0.25D, velocity.x, velocity.y, velocity.z);
                }

                friction *= 0.8F;
            }

            if (this.onGround())
            {
                friction *= 0.9F;
            }

            double mx = velocity.x * friction;
            double my = velocity.y * friction;
            double mz = velocity.z * friction;

            if (!this.isNoGravity())
            {
                my -= this.getGravityVelocity();
            }

            this.setDeltaMovement(mx, my, mz);

            if (this.props != null && this.hits < this.props.hits)
            {
                double diff = mx * mx + my * my + mz * mz;

                if (diff < 100 * 100)
                {
                    this.noPhysics = this.props.ignoreBlocks;
                    this.move(MoverType.SELF, new Vec3(mx, my, mz));
                }
                else
                {
                    this.discard();
                }
            }
            else
            {
                this.setPos(this.getX(), this.getY(), this.getZ());
            }
        }

        this.updateProjectile();
    }

    private float getGravityVelocity()
    {
        return this.props == null ? 0.03F : this.props.gravity;
    }

    private void updateProjectile()
    {
        if (this.level().isClientSide && this.updatePos > 0)
        {
            double d0 = this.getX() + (this.targetX - this.getX()) / this.updatePos;
            double d1 = this.getY() + (this.targetY - this.getY()) / this.updatePos;
            double d2 = this.getZ() + (this.targetZ - this.getZ()) / this.updatePos;

            this.updatePos--;
            this.setPos(d0, d1, d2);
        }

        AbstractMorph projectileMorph = this.morph.get();

        if (projectileMorph != null && this.props != null)
        {
            this.props.createEntity(this.level());

            LivingEntity dummy = this.props.getEntity(this);

            if (dummy != null)
            {
                projectileMorph.update(dummy);
            }
        }

        if (this.props == null || this.level().isClientSide)
        {
            return;
        }

        if (this.ticksExisted > this.props.lifeSpan)
        {
            this.discard();

            this.executeCommand(this.props.vanishCommand);
        }

        if (this.props.ticking > 0 && this.ticksExisted % this.props.ticking == 0)
        {
            this.executeCommand(this.props.tickCommand);
        }

        if (this.impact >= 0)
        {
            if (this.impact == 0)
            {
                AbstractMorph original = MorphUtils.copy(this.original);

                this.morph.set(original);

                Dispatcher.sendToTracked(this, new PacketGunProjectile(this.getId(), original));
            }

            this.impact--;
        }
    }

    protected void onImpact(HitResult result)
    {
        if (this.stuck || this.vanish || this.props == null)
        {
            return;
        }

        this.hits++;

        boolean shouldDie = this.props.vanish && this.hits >= this.props.hits && !this.props.sticks;
        boolean impactMorph = false;
        boolean isBlock = result.getType() == HitResult.Type.BLOCK;
        boolean isEntity = result.getType() == HitResult.Type.ENTITY;

        if (isBlock && !this.props.ignoreBlocks)
        {
            BlockHitResult block = (BlockHitResult) result;
            Direction side = block.getDirection();
            Direction.Axis axis = side.getAxis();
            float factor = (this.props.bounce && this.hits <= this.props.hits ? -1 : 0);

            Vec3 v = this.getDeltaMovement();
            double mx = v.x;
            double my = v.y;
            double mz = v.z;

            if (axis == Direction.Axis.X) mx *= factor;
            if (axis == Direction.Axis.Y) my *= factor;
            if (axis == Direction.Axis.Z) mz *= factor;

            mx *= this.props.bounceFactor;
            my *= this.props.bounceFactor;
            mz *= this.props.bounceFactor;

            this.setDeltaMovement(mx, my, mz);

            Vec3 hit = block.getLocation();
            double px = hit.x + this.getBbWidth() / 2 * side.getStepX();
            double py = hit.y - this.getBbHeight() * (side == Direction.DOWN ? 1 : 0);
            double pz = hit.z + this.getBbWidth() / 2 * side.getStepZ();

            this.setPosRaw(px, py, pz);

            if (this.props.sticks)
            {
                this.stuck = true;

                if (!this.level().isClientSide)
                {
                    if (side == Direction.WEST || side == Direction.EAST) px += this.props.penetration * side.getStepX();
                    else if (side == Direction.UP || side == Direction.DOWN) py += this.props.penetration * side.getStepY();
                    else if (side == Direction.NORTH || side == Direction.SOUTH) pz += this.props.penetration * side.getStepZ();

                    this.setPosRaw(px, py, pz);

                    Dispatcher.sendToTracked(this, new PacketGunStuck(this.getId(), (float) px, (float) py, (float) pz));
                }
            }
        }

        if (!this.level().isClientSide)
        {
            if (isBlock && !this.props.ignoreBlocks)
            {
                if (!this.props.impactCommand.isEmpty())
                {
                    BlockHitResult block = (BlockHitResult) result;
                    String command = this.props.impactCommand;
                    int x = block.getBlockPos().getX();
                    int y = block.getBlockPos().getY();
                    int z = block.getBlockPos().getZ();

                    command = command.replaceAll("\\$\\{x\\}", String.valueOf(x));
                    command = command.replaceAll("\\$\\{y\\}", String.valueOf(y));
                    command = command.replaceAll("\\$\\{z\\}", String.valueOf(z));

                    this.executeCommand(command);
                }

                impactMorph = true;
            }

            if (isEntity && !this.props.ignoreEntities)
            {
                Entity target = ((EntityHitResult) result).getEntity();

                this.executeCommand(this.props.impactEntityCommand);

                if (this.props.damage > 0)
                {
                    if (target instanceof Mob)
                    {
                        Mob living = (Mob) target;

                        target.hurt(this.damageSources().thrown(this, this.getOwner()), 0);
                        living.setHealth(living.getHealth() - this.props.damage);
                    }
                    else
                    {
                        target.hurt(this.damageSources().thrown(this, this.getOwner()), this.props.damage);
                    }
                }

                if (this.props.knockbackHorizontal != 0 && target instanceof LivingEntity)
                {
                    Vec3 v = this.getDeltaMovement();

                    ((LivingEntity) target).knockback(Math.abs(this.props.knockbackHorizontal), -v.x, -v.z);

                    if (this.props.knockbackHorizontal < 0)
                    {
                        Vec3 tv = target.getDeltaMovement();
                        target.setDeltaMovement(tv.x * -1, tv.y, tv.z * -1);
                    }
                }

                Vec3 tv = target.getDeltaMovement();
                target.setDeltaMovement(tv.x, tv.y + this.props.knockbackVertical, tv.z);

                impactMorph = true;
            }

            if (shouldDie)
            {
                this.vanish = true;
                this.vanishDelay = this.props.vanishDelay;

                if (this.vanishDelay > 0)
                {
                    Dispatcher.sendToTracked(this, new PacketGunProjectileVanish(this.getId(), this.vanishDelay));
                }

                return;
            }

            if (impactMorph && this.props.impactDelay > 0)
            {
                AbstractMorph morph = MorphManager.INSTANCE.morphFromNBT(this.props.impactMorph);

                this.morph.set(morph);
                this.impact = this.props.impactDelay;

                Dispatcher.sendToTracked(this, new PacketGunProjectile(this.getId(), morph));
            }
        }
    }

    private void executeCommand(String command)
    {
        if (command != null && !command.isEmpty() && this.getServer() != null)
        {
            this.getServer().getCommands().performPrefixedCommand(this.createCommandSourceStack(), command);
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result)
    {
        this.onImpact(result);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag nbt)
    {
        super.readAdditionalSaveData(nbt);

        this.discard();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag nbt)
    {
        super.addAdditionalSaveData(nbt);
    }

    @Override
    public void lerpTo(double x, double y, double z, float yaw, float pitch, int interpolationSteps)
    {
        if (this.stuck)
        {
            return;
        }

        double dx = this.getX() - x;
        double dy = this.getY() - y;
        double dz = this.getZ() - z;
        double dist = dx * dx + dy * dy + dz * dz;
        double syncDistance = Blockbuster.bbGunSyncDistance.get();

        if (syncDistance > 0 && dist > syncDistance * syncDistance)
        {
            this.updatePos = interpolationSteps;
            this.targetX = x;
            this.targetY = y;
            this.targetZ = z;
        }
    }
}
