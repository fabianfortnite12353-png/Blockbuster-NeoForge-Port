package mchorse.blockbuster.client.compat.iris;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;
import java.util.regex.Pattern;

import mchorse.aperture.client.AsmShaderHandler;
import mchorse.aperture.utils.CodelineParser;
import mchorse.blockbuster.Blockbuster;

public final class ShaderCurveBridge
{
    public static final String UNIFORM_PREFIX = "_uniform_";

    public static final Pattern PATTERN_DEFINE = Pattern.compile("^\\s*#define\\s", Pattern.CASE_INSENSITIVE);
    public static final Pattern PATTERN_IF = Pattern.compile("^\\s*#(?:el)?(?:if)\\s", Pattern.CASE_INSENSITIVE);
    public static final Pattern PATTERN_CONST = Pattern.compile("^\\s*const\\s");
    public static final Pattern PATTERN_CASE = Pattern.compile("^\\s*case\\s");
    public static final Pattern PATTERN_ARRAY = Pattern.compile("\\[\\s*[_A-Za-z].*\\s*\\]");

    public static final Map<String, Integer> uniform1i = AsmShaderHandler.uniform1i;

    public static final Map<String, Float> uniform1f = AsmShaderHandler.uniform1f;

    /** Discovered float option uniforms, by <b>option</b> name (insertion order). */
    public static final Map<String, OptionUniform> option1f = new LinkedHashMap<>();

    /** Discovered integer option uniforms, by <b>option</b> name (insertion order). */
    public static final Map<String, OptionUniform> option1i = new LinkedHashMap<>();

    public static final Map<String, String> cachedShaders = new HashMap<>();

    public static CodelineParser caseParser = new CodelineParser(':');
    public static CodelineParser constParser = new CodelineParser(';');

    public static float sunPathRotation()
    {
        return AsmShaderHandler.sunPathRotation;
    }

    /** @see #sunPathRotation() */
    public static void sunPathRotation(float value)
    {
        AsmShaderHandler.sunPathRotation = value;
    }

    private static final Map<String, String> optionValues = new HashMap<>();

    /** Every option the pack exposes, in discovery order, by option name. */
    private static final Map<String, ShaderUniformOption> options = new LinkedHashMap<>();

    /** Every const option the pack exposes (only {@code sunPathRotation} is ever eligible). */
    private static final Map<String, ShaderUniformConstOption> constOptions = new LinkedHashMap<>();

    /** Name of the loaded pack, for {@link ShaderPackDenyList}. */
    private static String packName;

    public static BooleanSupplier optionCurvesEnabled = () -> true;

    public static Runnable curveRefresh;

    private static Sink sink = Sink.NONE;

    private ShaderCurveBridge()
    {}

    /* ------------------------------------------------------------------ */
    /* Sink                                                                */
    /* ------------------------------------------------------------------ */

    public interface Sink
    {
        Sink NONE = new Sink() {};

        default void pushFloat(String name, float value)
        {}

        /** @see #pushFloat(String, float) */
        default void pushInt(String name, int value)
        {}

        /** Drop cached uniform locations (a pack reload rebuilds every program). */
        default void invalidate()
        {}
    }

    public static void setSink(Sink value)
    {
        sink = value == null ? Sink.NONE : value;
    }

    public static Sink getSink()
    {
        return sink;
    }

    /* ------------------------------------------------------------------ */
    /* Config                                                              */
    /* ------------------------------------------------------------------ */

    public static boolean areOptionCurvesEnabled()
    {
        BooleanSupplier supplier = optionCurvesEnabled;

        return supplier == null || supplier.getAsBoolean();
    }

    /* ------------------------------------------------------------------ */
    /* Pack lifecycle                                                      */
    /* ------------------------------------------------------------------ */

    public static void onPackLoadStart()
    {
        cachedShaders.clear();
        option1f.clear();
        option1i.clear();
        options.clear();
        constOptions.clear();
        optionValues.clear();
        caseParser.reset();
        constParser.reset();
        packName = null;
        sink.invalidate();
    }

    public static void onPackLoaded(String name)
    {
        packName = name;

        Runnable refresh = curveRefresh;

        if (refresh != null)
        {
            try
            {
                refresh.run();
            }
            catch (Exception e)
            {
                Blockbuster.LOGGER.error("Failed to refresh Aperture shader curves after a shader pack load", e);
            }
        }
    }

    public static void reset()
    {
        onPackLoadStart();
        uniform1f.clear();
        uniform1i.clear();
        sunPathRotation(0F);

        Runnable refresh = curveRefresh;

        if (refresh != null)
        {
            try
            {
                refresh.run();
            }
            catch (Exception e)
            {
                Blockbuster.LOGGER.error("Failed to refresh Aperture shader curves after shaders were disabled", e);
            }
        }
    }

    public static String getPackName()
    {
        return packName;
    }

    /* ------------------------------------------------------------------ */
    /* Option registration & discovery                                     */
    /* ------------------------------------------------------------------ */

    public static ShaderUniformOption addOption(ShaderUniformOption option, String currentValue)
    {
        options.put(option.getName(), option);

        if (currentValue != null)
        {
            optionValues.put(option.getName(), currentValue);
        }

        return option;
    }

    public static ShaderUniformConstOption addConstOption(ShaderUniformConstOption option, String currentValue)
    {
        constOptions.put(option.getName(), option);

        if (currentValue != null)
        {
            optionValues.put(option.getName(), currentValue);
        }

        return option;
    }

    public static Collection<ShaderUniformOption> getOptions()
    {
        return options.values();
    }

    public static Collection<ShaderUniformConstOption> getConstOptions()
    {
        return constOptions.values();
    }

    public static ShaderUniformOption getOption(String name)
    {
        return options.get(name);
    }

    public static void beginOptionScan()
    {
        caseParser.reset();
    }

    public static void scanLine(String line, Collection<ShaderUniformOption> candidates)
    {
        scanLine(line, candidates, false);
    }

    public static void scanLine(String line, Collection<ShaderUniformOption> candidates, boolean declaresOption)
    {
        if (declaresOption || !areOptionCurvesEnabled())
        {
            return;
        }

        if (PATTERN_IF.matcher(line).find())
        {
            for (ShaderUniformOption uniform : candidates)
            {
                if (uniform.isUniform())
                {
                    uniform.checkMacro(line);
                }
            }
        }
        else if (caseParser.cache.length() > 0 || PATTERN_CASE.matcher(line).find())
        {
            caseParser.parseLine(line);

            if (caseParser.isEnd)
            {
                String caseLine = caseParser.cache.toString();

                for (ShaderUniformOption uniform : candidates)
                {
                    if (uniform.isUniform())
                    {
                        uniform.checkCase(caseLine);
                    }
                }

                caseParser.reset();
            }
        }
        else if (PATTERN_ARRAY.matcher(line).find())
        {
            for (ShaderUniformOption uniform : candidates)
            {
                if (uniform.isUniform())
                {
                    uniform.checkArray(line);
                }
            }
        }
    }

    /* ------------------------------------------------------------------ */
    /* Source rewriting                                                    */
    /* ------------------------------------------------------------------ */

    public static String processSource(String source)
    {
        if (source == null || !areOptionCurvesEnabled() || (options.isEmpty() && constOptions.isEmpty()))
        {
            return source;
        }

        String cached = cachedShaders.get(source);

        if (cached != null)
        {
            return cached;
        }

        try
        {
            List<ShaderUniformOption> eligible = new ArrayList<>();
            List<ShaderUniformConstOption> eligibleConst = new ArrayList<>();

            for (ShaderUniformOption option : options.values())
            {
                if (!ShaderPackDenyList.isDenied(packName, option.getName()))
                {
                    eligible.add(option);
                }
            }

            for (ShaderUniformConstOption option : constOptions.values())
            {
                if (!ShaderPackDenyList.isDenied(packName, option.getName()))
                {
                    eligibleConst.add(option);
                }
            }

            String rewritten = ShaderSourceRewriter.rewrite(source, eligible, eligibleConst, ShaderCurveBridge::addOptionUniform, ShaderCurveBridge::addOptionUniformConst);

            cachedShaders.put(source, rewritten);

            return rewritten;
        }
        catch (Exception e)
        {
            Blockbuster.LOGGER.error("Failed to rewrite shader source for Aperture option curves; leaving it untouched", e);

            cachedShaders.put(source, source);

            return source;
        }
    }

    public static void addOptionUniform(ShaderUniformOption option)
    {
        if (!option.isUniform())
        {
            return;
        }

        if (option.uniformType == ShaderUniformOption.INTEGER)
        {
            option1i.computeIfAbsent(option.getName(), name -> new OptionUniform(name, UNIFORM_PREFIX + name, true));
        }
        else if (option.uniformType == ShaderUniformOption.FLOAT)
        {
            option1f.computeIfAbsent(option.getName(), name -> new OptionUniform(name, UNIFORM_PREFIX + name, false));
        }
    }

    public static void addOptionUniformConst(ShaderUniformConstOption option)
    {
        if (!option.isUniform())
        {
            return;
        }

        if ("int".equals(option.type))
        {
            option1i.computeIfAbsent(option.getName(), name -> new OptionUniform(name, name, true));
        }
        else if ("float".equals(option.type))
        {
            option1f.computeIfAbsent(option.getName(), name -> new OptionUniform(name, name, false));
        }
    }

    /* ------------------------------------------------------------------ */
    /* Per-frame push                                                      */
    /* ------------------------------------------------------------------ */

    public static float optionUniformValue(OptionUniform uniform)
    {
        Float override = uniform1f.get(uniform.uniformName);

        if (override != null)
        {
            return override;
        }

        Integer intOverride = uniform1i.get(uniform.uniformName);

        if (intOverride != null)
        {
            return intOverride;
        }

        return parseFloat(optionValues.get(uniform.optionName));
    }

    /** @see #optionUniformValue(OptionUniform) */
    public static int optionUniformIntValue(OptionUniform uniform)
    {
        Integer override = uniform1i.get(uniform.uniformName);

        if (override != null)
        {
            return override;
        }

        Float floatOverride = uniform1f.get(uniform.uniformName);

        if (floatOverride != null)
        {
            return floatOverride.intValue();
        }

        return (int) parseFloat(optionValues.get(uniform.optionName));
    }

    private static float parseFloat(String value)
    {
        if (value == null)
        {
            return 0F;
        }

        try
        {
            return Float.parseFloat(value);
        }
        catch (NumberFormatException e)
        {
            return 0F;
        }
    }

    public static void pushBuiltinOverrides()
    {
        if (uniform1f.isEmpty() && uniform1i.isEmpty())
        {
            return;
        }

        Sink target = sink;

        for (Map.Entry<String, Float> entry : uniform1f.entrySet())
        {
            target.pushFloat(entry.getKey(), entry.getValue());
        }

        for (Map.Entry<String, Integer> entry : uniform1i.entrySet())
        {
            target.pushInt(entry.getKey(), entry.getValue());
        }
    }

    /* ------------------------------------------------------------------ */
    /* ------------------------------------------------------------------ */

    public record ShaderOptionInfo(String id, String displayName, boolean integer, boolean visible)
    {}

    public static List<ShaderOptionInfo> describeOptions()
    {
        List<ShaderOptionInfo> out = new ArrayList<>();

        collectSorted(out, option1f.values(), true, false);
        collectSorted(out, option1i.values(), true, true);
        collectSorted(out, option1f.values(), false, false);
        collectSorted(out, option1i.values(), false, true);

        return out;
    }

    private static void collectSorted(List<ShaderOptionInfo> out, Collection<OptionUniform> uniforms, boolean visible, boolean integer)
    {
        List<ShaderOptionInfo> group = new ArrayList<>();

        for (OptionUniform uniform : uniforms)
        {
            String id = uniform.optionName;

            if (ShaderUniformConstOption.SUN_PATH_ROTATION.equals(id))
            {
                continue;
            }

            ShaderUniformOption option = options.get(id);

            if (option == null || option.isVisible() != visible)
            {
                continue;
            }

            group.add(new ShaderOptionInfo(id, option.getNameText(), integer, visible));
        }

        group.sort((a, b) -> a.displayName().compareTo(b.displayName()));
        out.addAll(group);
    }

    /* ------------------------------------------------------------------ */

    public static final class OptionUniform
    {
        /** The pack's option name, e.g. {@code SHADOW_QUALITY}. */
        public final String optionName;

        public final String uniformName;

        public final boolean integer;

        public OptionUniform(String optionName, String uniformName, boolean integer)
        {
            this.optionName = optionName;
            this.uniformName = uniformName;
            this.integer = integer;
        }

        @Override
        public String toString()
        {
            return "OptionUniform{" + this.optionName + " -> " + this.uniformName + (this.integer ? ", int}" : ", float}");
        }
    }
}
