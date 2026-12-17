package mchorse.blockbuster.client.particles.emitter;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.client.particles.BedrockScheme;
import mchorse.blockbuster.client.particles.SnowstormRenderSetup;
import mchorse.blockbuster.client.particles.components.IComponentEmitterInitialize;
import mchorse.blockbuster.client.particles.components.IComponentEmitterUpdate;
import mchorse.blockbuster.client.particles.components.IComponentParticleInitialize;
import mchorse.blockbuster.client.particles.components.IComponentParticleMorphRender;
import mchorse.blockbuster.client.particles.components.IComponentParticleRender;
import mchorse.blockbuster.client.particles.components.IComponentParticleUpdate;
import mchorse.blockbuster.client.particles.components.IComponentRenderBase;
import mchorse.blockbuster.client.particles.components.appearance.BedrockComponentAppearanceBillboard;
import mchorse.blockbuster.client.particles.components.appearance.BedrockComponentCollisionAppearance;
import mchorse.blockbuster.client.particles.components.appearance.BedrockComponentParticleMorph;
import mchorse.blockbuster.client.particles.components.meta.BedrockComponentInitialization;
import mchorse.blockbuster.client.particles.components.rate.BedrockComponentRateSteady;
import mchorse.mclib.client.gui.framework.elements.GuiModelRenderer;
import mchorse.mclib.math.IValue;
import mchorse.mclib.math.Variable;
import mchorse.mclib.utils.Interpolations;
import mchorse.mclib.utils.resources.ResourceLocation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import javax.vecmath.Matrix3f;
import javax.vecmath.Vector3d;
import javax.vecmath.Vector3f;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public class BedrockEmitter
{
    public BedrockScheme scheme;
    public List<BedrockParticle> particles = new ArrayList<BedrockParticle>();
    public List<BedrockParticle> splitParticles = new ArrayList<BedrockParticle>();
    public Map<String, IValue> variables;
    public Map<String, Double> initialValues = new HashMap<String, Double>();

    public LivingEntity target;
    public Level world;
    public boolean lit;

    public boolean added;
    public int sanityTicks;
    public boolean running = true;

    /* Intermediate values */
    public Vector3d lastGlobal = new Vector3d();
    public Vector3d prevGlobal = new Vector3d();
    public Matrix3f rotation = new Matrix3f(1, 0, 0, 0, 1, 0, 0, 0, 1);
    public Matrix3f prevRotation = new Matrix3f(1, 0, 0, 0, 1, 0, 0, 0, 1);
    public Vector3f angularVelocity = new Vector3f();
    /**
     * Translation of immediate bodypart
     */
    public Vector3d translation = new Vector3d();

    /* Runtime properties */
    public int age;
    public int lifetime;
    public double spawnedParticles;
    public boolean playing = true;

    public float random1 = (float) RandomProvider.nextDouble();
    public float random2 = (float) RandomProvider.nextDouble();
    public float random3 = (float) RandomProvider.nextDouble();
    public float random4 = (float) RandomProvider.nextDouble();

    private BlockPos.MutableBlockPos blockPos = new BlockPos.MutableBlockPos();

    public double[] scale = {1, 1, 1};

    public BedrockParticle guiParticle;

    /* Camera properties */
    public int perspective;
    public float cYaw;
    public float cPitch;

    public double cX;
    public double cY;
    public double cZ;

    public double renderOriginX;
    public double renderOriginY;
    public double renderOriginZ;

    /* Cached variable references to avoid hash look ups */
    private Variable varAge;
    private Variable varLifetime;
    private Variable varRandom1;
    private Variable varRandom2;
    private Variable varRandom3;
    private Variable varRandom4;

    /* Exclusive Blockbuster variables */
    private Variable varSpeedABS;
    private Variable varSpeedX;
    private Variable varSpeedY;
    private Variable varSpeedZ;
    private Variable varPosX;
    private Variable varPosY;
    private Variable varPosZ;
    private Variable varPosDistance;
    private Variable varBounces;

    private Variable varEmitterAge;
    private Variable varEmitterLifetime;
    private Variable varEmitterRandom1;
    private Variable varEmitterRandom2;
    private Variable varEmitterRandom3;
    private Variable varEmitterRandom4;

    public boolean isFinished()
    {
        return !this.running && this.particles.isEmpty();
    }

    public double getDistanceSq()
    {
        this.setupCameraProperties(0F);

        double dx = this.cX - this.lastGlobal.x;
        double dy = this.cY - this.lastGlobal.y;
        double dz = this.cZ - this.lastGlobal.z;

        return dx * dx + dy * dy + dz * dz;
    }

    public double getAge()
    {
        return this.getAge(0);
    }

    public double getAge(float partialTicks)
    {
        return (this.age + partialTicks) / 20.0;
    }

    public void setTarget(LivingEntity target)
    {
        this.target = target;
        this.world = target == null ? null : target.level();
    }

    public void setScheme(BedrockScheme scheme)
    {
        this.setScheme(scheme, null);
    }

    public void setScheme(BedrockScheme scheme, Map<String, String> variables)
    {
        this.scheme = scheme;

        if (this.scheme == null)
        {
            return;
        }

        if (variables != null)
        {
            this.parseVariables(variables);
        }

        this.lit = true;
        this.stop();
        this.start();

        this.setupVariables();
        this.setEmitterVariables(0);
    }

    /* Variable related code */

    public void setupVariables()
    {
        this.varAge = this.scheme.parser.variables.get("variable.particle_age");
        this.varLifetime = this.scheme.parser.variables.get("variable.particle_lifetime");
        this.varRandom1 = this.scheme.parser.variables.get("variable.particle_random_1");
        this.varRandom2 = this.scheme.parser.variables.get("variable.particle_random_2");
        this.varRandom3 = this.scheme.parser.variables.get("variable.particle_random_3");
        this.varRandom4 = this.scheme.parser.variables.get("variable.particle_random_4");

        this.varSpeedABS = this.scheme.parser.variables.get("variable.particle_speed.length");
        this.varSpeedX = this.scheme.parser.variables.get("variable.particle_speed.x");
        this.varSpeedY = this.scheme.parser.variables.get("variable.particle_speed.y");
        this.varSpeedZ = this.scheme.parser.variables.get("variable.particle_speed.z");
        this.varPosX = this.scheme.parser.variables.get("variable.particle_pos.x");
        this.varPosY = this.scheme.parser.variables.get("variable.particle_pos.y");
        this.varPosZ = this.scheme.parser.variables.get("variable.particle_pos.z");
        this.varPosDistance = this.scheme.parser.variables.get("variable.particle_pos.distance");
        this.varBounces = this.scheme.parser.variables.get("variable.particle_bounces");

        this.varEmitterAge = this.scheme.parser.variables.get("variable.emitter_age");
        this.varEmitterLifetime = this.scheme.parser.variables.get("variable.emitter_lifetime");
        this.varEmitterRandom1 = this.scheme.parser.variables.get("variable.emitter_random_1");
        this.varEmitterRandom2 = this.scheme.parser.variables.get("variable.emitter_random_2");
        this.varEmitterRandom3 = this.scheme.parser.variables.get("variable.emitter_random_3");
        this.varEmitterRandom4 = this.scheme.parser.variables.get("variable.emitter_random_4");
    }

    public void setParticleVariables(BedrockParticle particle, float partialTicks)
    {
        if (this.varAge != null) this.varAge.set(particle.getAge(partialTicks));
        if (this.varLifetime != null) this.varLifetime.set(particle.lifetime / 20.0);
        if (this.varRandom1 != null) this.varRandom1.set(particle.random1);
        if (this.varRandom2 != null) this.varRandom2.set(particle.random2);
        if (this.varRandom3 != null) this.varRandom3.set(particle.random3);
        if (this.varRandom4 != null) this.varRandom4.set(particle.random4);

        Vector3d relativePos = new Vector3d(particle.getGlobalPosition(this));
        relativePos.sub(this.lastGlobal);

        if (this.varPosDistance != null) this.varPosDistance.set(relativePos.length());
        if (this.varPosX != null) this.varPosX.set(relativePos.x);
        if (this.varPosY != null) this.varPosY.set(relativePos.y);
        if (this.varPosZ != null) this.varPosZ.set(relativePos.z);
        if (this.varSpeedABS != null) this.varSpeedABS.set(particle.speed.length());
        if (this.varSpeedX != null) this.varSpeedX.set(particle.speed.x);
        if (this.varSpeedY != null) this.varSpeedY.set(particle.speed.y);
        if (this.varSpeedZ != null) this.varSpeedZ.set(particle.speed.z);
        if (this.varBounces != null) this.varBounces.set(particle.bounces);

        this.scheme.updateCurves();

        BedrockComponentInitialization component = this.scheme.get(BedrockComponentInitialization.class);

        if (component != null)
        {
            component.particleUpdate.get();
        }
    }

    public void setEmitterVariables(float partialTicks)
    {
        for (Map.Entry<String, Double> entry : this.initialValues.entrySet())
        {
            Variable var = this.scheme.parser.variables.get(entry.getKey());

            if (var != null)
            {
                var.set(entry.getValue());
            }
        }

        if (this.varEmitterAge != null) this.varEmitterAge.set(this.getAge(partialTicks));
        if (this.varEmitterLifetime != null) this.varEmitterLifetime.set(this.lifetime / 20.0);
        if (this.varEmitterRandom1 != null) this.varEmitterRandom1.set(this.random1);
        if (this.varEmitterRandom2 != null) this.varEmitterRandom2.set(this.random2);
        if (this.varEmitterRandom3 != null) this.varEmitterRandom3.set(this.random3);
        if (this.varEmitterRandom4 != null) this.varEmitterRandom4.set(this.random4);

        this.scheme.updateCurves();
    }

    public void parseVariables(Map<String, String> variables)
    {
        this.variables = new HashMap<String, IValue>();

        for (Map.Entry<String, String> entry : variables.entrySet())
        {
            this.parseVariable(entry.getKey(), entry.getValue());
        }
    }

    public void parseVariable(String name, String expression)
    {
        try
        {
            this.variables.put(name, this.scheme.parser.parse(expression));
        }
        catch (Exception e)
        {}
    }

    public void replaceVariables()
    {
        if (this.variables == null)
        {
            return;
        }

        for (Map.Entry<String, IValue> entry : this.variables.entrySet())
        {
            Variable var = this.scheme.parser.variables.get(entry.getKey());

            if (var != null)
            {
                var.set(entry.getValue().get().doubleValue());
            }
        }
    }

    public void start()
    {
        if (this.playing)
        {
            return;
        }

        this.age = 0;
        this.spawnedParticles = 0;
        this.playing = true;

        for (IComponentEmitterInitialize component : this.scheme.emitterInitializes)
        {
            component.apply(this);
        }
    }

    public void stop()
    {
        if (!this.playing)
        {
            return;
        }

        this.spawnedParticles = 0;
        this.playing = false;

        this.random1 = (float) RandomProvider.nextDouble();
        this.random2 = (float) RandomProvider.nextDouble();
        this.random3 = (float) RandomProvider.nextDouble();
        this.random4 = (float) RandomProvider.nextDouble();
    }

    /**
     * Update this current emitter
     */
    public void update()
    {
        if (this.scheme == null)
        {
            return;
        }

        this.setEmitterVariables(0);

        for (IComponentEmitterUpdate component : this.scheme.emitterUpdates)
        {
            component.update(this);
        }

        this.setEmitterVariables(0);
        this.updateParticles();

        this.age += 1;
        this.sanityTicks += 1;
    }

    /**
     * Update all particles
     */
    private void updateParticles()
    {
        Iterator<BedrockParticle> it = this.particles.iterator();

        while (it.hasNext())
        {
            BedrockParticle particle = it.next();

            this.updateParticle(particle);

            if (particle.dead)
            {
                it.remove();
            }
        }

        if (!this.splitParticles.isEmpty())
        {
            this.particles.addAll(this.splitParticles);
            this.splitParticles.clear();
        }
    }

    /**
     * Update a single particle
     */
    private void updateParticle(BedrockParticle particle)
    {
        particle.update(this);

        this.setParticleVariables(particle, 0);

        for (IComponentParticleUpdate component : this.scheme.particleUpdates)
        {
            component.update(this, particle);
        }
    }

    /**
     * Spawn a particle
     */
    public void spawnParticle()
    {
        if (!this.running)
        {
            return;
        }

        this.particles.add(this.createParticle(false));
    }

    public BedrockParticle createParticle(boolean forceRelative)
    {
        BedrockParticle particle = new BedrockParticle();

        this.setParticleVariables(particle, 0);
        particle.setupMatrix(this);

        for (IComponentParticleInitialize component : this.scheme.particleInitializes)
        {
            component.apply(this, particle);
        }

        if (particle.relativePosition && !particle.relativeRotation)
        {
            Vector3f vec = new Vector3f(particle.position);

            particle.matrix.transform(vec);

            particle.position.x = vec.x;
            particle.position.y = vec.y;
            particle.position.z = vec.z;
        }

        if (!(particle.relativePosition && particle.relativeRotation))
        {
            particle.position.add(this.lastGlobal);
            particle.initialPosition.add(this.lastGlobal);
        }

        particle.prevPosition.set(particle.position);
        particle.rotation = particle.initialRotation;
        particle.prevRotation = particle.rotation;

        return particle;
    }

    public void setupCameraProperties(float partialTicks)
    {
        if (this.world != null)
        {
            Entity camera = Minecraft.getInstance().getCameraEntity();

            this.perspective = Minecraft.getInstance().options.getCameraType().ordinal();
            this.cYaw = 180 - Interpolations.lerp(camera.yRotO, camera.getYRot(), partialTicks);
            this.cPitch = 180 - Interpolations.lerp(camera.xRotO, camera.getXRot(), partialTicks);
            this.cX = Interpolations.lerp(camera.xo, camera.getX(), partialTicks);
            this.cY = Interpolations.lerp(camera.yo, camera.getY(), partialTicks) + camera.getEyeHeight(camera.getPose());
            this.cZ = Interpolations.lerp(camera.zo, camera.getZ(), partialTicks);
        }
    }

    public boolean isMorphParticle()
    {
        return this.scheme.getOrCreate(BedrockComponentParticleMorph.class).enabled;
    }

    public void render(float partialTicks)
    {
        if (this.scheme == null)
        {
            return;
        }

        this.setupCameraProperties(partialTicks);

        BedrockComponentParticleMorph particleMorphComponent = this.scheme.getOrCreate(BedrockComponentParticleMorph.class);
        List<IComponentParticleRender> renders = this.scheme.particleRender;
        List<IComponentParticleMorphRender> morphRenders = this.scheme.particleMorphRender;

        boolean morphRendering = this.isMorphParticle();
        boolean particleRendering = !morphRendering || particleMorphComponent.renderTexture;

        /* particle rendering */
        if (particleRendering)
        {
            this.setupOpenGL(partialTicks);

            for (IComponentParticleRender component : renders)
            {
                component.preRender(this, partialTicks);
            }

            if (!this.particles.isEmpty())
            {
                this.depthSorting();

                this.renderParticles(this.scheme.texture, renders, false, partialTicks);

                BedrockComponentCollisionAppearance collisionAppearance = this.scheme.getOrCreate(BedrockComponentCollisionAppearance.class);

                if (collisionAppearance != null && collisionAppearance.texture != null)
                {
                    this.renderParticles(collisionAppearance.texture, renders, true, partialTicks);
                }
            }

            for (IComponentParticleRender component : renders)
            {
                component.postRender(this, partialTicks);
            }

            this.endOpenGL();
        }

        /* Morph rendering */
        if (morphRendering)
        {
            for (IComponentParticleMorphRender component : morphRenders)
            {
                component.preRender(this, partialTicks);
            }

            if (!this.particles.isEmpty())
            {
                /* only depth sort either in particle rendering or morph rendering */
                if (!particleRendering)
                {
                    this.depthSorting();
                }

                this.renderParticles(morphRenders, false, partialTicks);
            }

            for (IComponentParticleMorphRender component : morphRenders)
            {
                if (component.getClass() == BedrockComponentRateSteady.class)
                {
                    if (!particleRendering)
                    {
                        /* only spawn particles either in particles or in morph rendering */
                        component.postRender(this, partialTicks);
                    }
                }
                else
                {
                    component.postRender(this, partialTicks);
                }
            }
        }
    }

    private void renderParticles(List<? extends IComponentParticleMorphRender> renderComponents, boolean collided, float partialTicks)
    {
        BufferBuilder builder = null;

        for (BedrockParticle particle : this.particles)
        {
            this.setEmitterVariables(partialTicks);
            this.setParticleVariables(particle, partialTicks);

            for (IComponentRenderBase component : renderComponents)
            {
                component.render(this, particle, builder, partialTicks);
            }
        }
    }

    private void renderParticles(ResourceLocation texture, List<? extends IComponentParticleRender> renderComponents, boolean collided, float partialTicks)
    {
        SnowstormRenderSetup.beginQuadPass(texture, this.age, partialTicks);

        BufferBuilder builder = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.PARTICLE);

        for (BedrockParticle particle : this.particles)
        {
            boolean collisionStuff = particle.isCollisionTexture(this) || particle.isCollisionTinting(this);

            if (collisionStuff != collided)
            {
                continue;
            }

            this.setEmitterVariables(partialTicks);
            this.setParticleVariables(particle, partialTicks);

            for (IComponentRenderBase component : renderComponents)
            {
                if (!(collisionStuff && component.getClass() == BedrockComponentAppearanceBillboard.class))
                {
                    component.render(this, particle, builder, partialTicks);
                }
            }
        }

        MeshData mesh = builder.build();

        if (mesh != null)
        {
            BufferUploader.drawWithShader(mesh);
        }
    }

    private void setupOpenGL(float partialTicks)
    {
        this.scheme.material.beginGL();

        Minecraft.getInstance().gameRenderer.lightTexture().turnOnLightLayer();

        if (!GuiModelRenderer.isRendering())
        {
            Vec3 camera = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();

            this.setRenderOrigin(camera.x, camera.y, camera.z);

            RenderSystem.disableCull();
        }
    }

    private void endOpenGL()
    {
        if (!GuiModelRenderer.isRendering())
        {
            this.clearRenderOrigin();

            RenderSystem.enableCull();
        }

        Minecraft.getInstance().gameRenderer.lightTexture().turnOffLightLayer();

        this.scheme.material.endGL();
    }

    public void setRenderOrigin(double x, double y, double z)
    {
        this.renderOriginX = x;
        this.renderOriginY = y;
        this.renderOriginZ = z;
    }

    public void clearRenderOrigin()
    {
        this.setRenderOrigin(0, 0, 0);
    }

    void depthSorting()
    {
        if (Blockbuster.snowstormDepthSorting.get())
        {
            this.particles.sort((a, b) ->
            {
                double ad = a.getDistanceSq(this);
                double bd = b.getDistanceSq(this);

                if (ad < bd)
                {
                    return 1;
                }
                else if (ad > bd)
                {
                    return -1;
                }

                return 0;
            });
        }
    }

    public void renderOnScreen(int x, int y, float scale)
    {
        if (this.scheme == null)
        {
            return;
        }

        BedrockComponentParticleMorph particleMorphComponent = this.scheme.getOrCreate(BedrockComponentParticleMorph.class);
        float partialTicks = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);

        List<IComponentParticleRender> listParticle = this.scheme.getComponents(IComponentParticleRender.class);
        List<IComponentParticleMorphRender> listMorph = this.scheme.getComponents(IComponentParticleMorphRender.class);

        Matrix3f rotation = this.rotation;

        this.rotation = new Matrix3f(1, 0, 0, 0, 1, 0, 0, 0, 1);

        if (!listParticle.isEmpty() && !this.isMorphParticle())
        {
            SnowstormRenderSetup.bindTexture(this.scheme.texture, this.age, partialTicks);

            this.scheme.material.beginGL();
            RenderSystem.disableCull();

            if (this.guiParticle == null || this.guiParticle.dead)
            {
                this.guiParticle = this.createParticle(true);
            }

            this.rotation.setIdentity();
            this.guiParticle.update(this);
            this.setEmitterVariables(partialTicks);
            this.setParticleVariables(this.guiParticle, partialTicks);

            for (IComponentParticleRender render : listParticle)
            {
                render.renderOnScreen(this.guiParticle, x, y, scale, partialTicks);
            }

            this.scheme.material.endGL();
            RenderSystem.enableCull();
        }

        if (!listMorph.isEmpty() && this.isMorphParticle())
        {
            if (this.guiParticle == null || this.guiParticle.dead)
            {
                this.guiParticle = this.createParticle(true);
            }

            this.rotation.setIdentity();
            this.guiParticle.update(this);
            this.setEmitterVariables(partialTicks);
            this.setParticleVariables(this.guiParticle, partialTicks);

            for (IComponentParticleMorphRender render : listMorph)
            {
                render.renderOnScreen(this.guiParticle, x, y, scale, partialTicks);
            }
        }

        this.rotation = rotation;
    }

    /**
     * Get brightness for the block
     */
    public int getBrightnessForRender(float partialTicks, double x, double y, double z)
    {
        if (this.lit || this.world == null)
        {
            return 15728880;
        }

        return this.getWorldBrightness(x, y, z);
    }

    public int getWorldBrightness(double x, double y, double z)
    {
        if (this.world == null)
        {
            return 15728880;
        }

        this.blockPos.set(x, y, z);

        return this.world.hasChunkAt(this.blockPos) ? LevelRenderer.getLightColor(this.world, this.blockPos) : 0;
    }
}
