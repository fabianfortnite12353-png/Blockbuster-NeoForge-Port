package mchorse.blockbuster.mixin.client.iris;

import java.util.List;
import java.util.Set;

import org.objectweb.asm.tree.ClassNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public class IrisMixinPlugin implements IMixinConfigPlugin
{
    private static final Logger LOGGER = LoggerFactory.getLogger("blockbuster/iris");

    public static final String MOD_ID = "iris";

    public static final String IRIS_VERSION = "1.8.12+1.21.1";

    public static final String[] PINNED_CLASSES =
    {
        "net.irisshaders.iris.Iris",
        "net.irisshaders.iris.shaderpack.preprocessor.JcppProcessor",
        "net.irisshaders.iris.shaderpack.option.ShaderPackOptions",
        "net.irisshaders.iris.shaderpack.properties.PackDirectives",
        "net.irisshaders.iris.gl.program.ProgramUniforms",
        "net.irisshaders.iris.uniforms.custom.CustomUniforms",
        "net.irisshaders.iris.uniforms.custom.CustomUniforms$Builder",
        "net.irisshaders.iris.uniforms.custom.cached.CachedUniform",
        "net.irisshaders.iris.uniforms.custom.cached.FloatCachedUniform",
        "net.irisshaders.iris.uniforms.custom.cached.IntCachedUniform",
        "net.irisshaders.iris.gl.uniform.UniformUpdateFrequency"
    };

    private boolean enabled;

    @Override
    public void onLoad(String mixinPackage)
    {
        this.enabled = check();
    }

    public static boolean check()
    {
        if (!irisModPresent())
        {
            return false;
        }

        return allPinnedPresent(IrisMixinPlugin.class.getClassLoader());
    }

    private static boolean irisModPresent()
    {
        try
        {
            if (net.neoforged.fml.loading.LoadingModList.get().getModFileById(MOD_ID) != null)
            {
                return true;
            }
        }
        catch (Throwable t)
        {
            /* fall through to the resource probe */
        }

        return isPresent(IrisMixinPlugin.class.getClassLoader(), "net.irisshaders.iris.Iris");
    }

    public static boolean allPinnedPresent(ClassLoader loader)
    {
        for (String name : PINNED_CLASSES)
        {
            if (!isPresent(loader, name))
            {
                LOGGER.error("Iris is installed but '{}' is missing - Aperture's shader-bound curves are disabled. This build of Blockbuster targets Iris {}.", name, IRIS_VERSION);

                return false;
            }
        }

        return true;
    }

    public static boolean isPresent(ClassLoader loader, String name)
    {
        if (loader == null)
        {
            return false;
        }

        try
        {
            return loader.getResource(name.replace('.', '/') + ".class") != null;
        }
        catch (Throwable t)
        {
            return false;
        }
    }

    @Override
    public String getRefMapperConfig()
    {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName)
    {
        return this.enabled;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets)
    {}

    @Override
    public List<String> getMixins()
    {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo)
    {}

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo)
    {}
}
