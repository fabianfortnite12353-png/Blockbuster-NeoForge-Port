package mchorse.blockbuster.client.compat.iris;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ShaderSourceRewriter
{
    private ShaderSourceRewriter()
    {}

    public static final class Result
    {
        public final String source;
        public final List<ShaderUniformOption> patchedOptions = new ArrayList<>();
        public final List<ShaderUniformConstOption> patchedConstOptions = new ArrayList<>();

        Result(String source)
        {
            this.source = source;
        }
    }

    public static Result rewrite(String source, List<ShaderUniformOption> options, List<ShaderUniformConstOption> constOptions)
    {
        List<ShaderUniformOption> patched = new ArrayList<>();
        List<ShaderUniformConstOption> patchedConst = new ArrayList<>();
        String rewritten = rewrite(source, options, constOptions, patched::add, patchedConst::add);
        Result result = new Result(rewritten);

        result.patchedOptions.addAll(patched);
        result.patchedConstOptions.addAll(patchedConst);

        return result;
    }

    public static String rewrite(String source, List<ShaderUniformOption> options, List<ShaderUniformConstOption> constOptions, Consumer<ShaderUniformOption> onOption, Consumer<ShaderUniformConstOption> onConstOption)
    {
        List<ShaderUniformOption> uniformOptions = new ArrayList<>();
        List<ShaderUniformConstOption> uniformConstOptions = new ArrayList<>();
        Set<String> uniforms = new LinkedHashSet<>();
        Set<Pattern> definePatterns = new LinkedHashSet<>();
        Set<Pattern> constPatterns = new LinkedHashSet<>();

        for (ShaderUniformOption option : options)
        {
            if (option.isEnabled() && option.isUniform())
            {
                uniformOptions.add(option);
                definePatterns.add(Pattern.compile(String.format("^\\s*#\\w+\\s+(\\S+)\\s+(?:.*\\W)?%s(?:\\W.*)?$", option.getName())));
                constPatterns.add(Pattern.compile(String.format("^\\s*const\\s+\\S+\\s+(\\w+)\\s*=(?:.*\\W)?%s(?:\\W.*)?$", option.getName())));
            }
        }

        for (ShaderUniformConstOption option : constOptions)
        {
            if (option.isEnabled() && option.isUniform())
            {
                uniformConstOptions.add(option);
                definePatterns.add(Pattern.compile(String.format("^\\s*#\\w+\\s+(\\S+)\\s+(?:.*\\W)?%s(?:\\W.*)?$", option.getName())));
                constPatterns.add(Pattern.compile(String.format("^\\s*const\\s+\\S+\\s+(\\w+)\\s*=(?:.*\\W)?%s(?:\\W.*)?$", option.getName())));
            }
        }

        StringBuilder builder = new StringBuilder();
        StringBuilder lineBuffer = new StringBuilder();

        ShaderUniformOption.doPatch = true;
        ShaderUniformConstOption.doPatch = true;

        try (BufferedReader reader = new BufferedReader(new StringReader(source)))
        {
            String line;

            while ((line = reader.readLine()) != null)
            {
                boolean matched = false;

                if (ShaderCurveBridge.PATTERN_DEFINE.matcher(line).find())
                {
                    for (ShaderUniformOption uniform : uniformOptions)
                    {
                        if (matched = uniform.matchesLine(line))
                        {
                            line = uniform.getSourceLine();

                            uniforms.add(String.format("uniform %s %s;\n", uniform.uniformType == ShaderUniformOption.INTEGER ? "int" : "float", ShaderCurveBridge.UNIFORM_PREFIX + uniform.getName()));
                            onOption.accept(uniform);

                            break;
                        }
                    }

                    if (!matched)
                    {
                        String defVar = null;

                        for (Pattern pattern : definePatterns)
                        {
                            Matcher found = pattern.matcher(line);

                            if (found.find())
                            {
                                defVar = found.group(1);

                                break;
                            }
                        }

                        if (defVar != null)
                        {
                            definePatterns.add(Pattern.compile(String.format("^\\s*#\\w+\\s+(\\S+)\\s+(?:.*\\W)?%s(?:\\W.*)?$", defVar)));
                            constPatterns.add(Pattern.compile(String.format("^\\s*const\\s+\\w+\\s+(\\w+)\\s*=(?:.*\\W)?%s(?:\\W.*)?$", defVar)));
                        }
                    }
                }

                if (!matched && ShaderCurveBridge.PATTERN_CONST.matcher(line).find())
                {
                    line = readConstStatement(line, reader, lineBuffer);

                    for (ShaderUniformConstOption uniform : uniformConstOptions)
                    {
                        if (matched = uniform.matchesLine(line))
                        {
                            line = uniform.getSourceLine();

                            uniforms.add(String.format("uniform %s %s;\n/*\n%s\n*/\n", uniform.type, uniform.getName(), line));
                            onConstOption.accept(uniform);

                            line = "";

                            break;
                        }
                    }

                    if (!matched)
                    {
                        String constVar = null;

                        for (Pattern pattern : constPatterns)
                        {
                            Matcher found = pattern.matcher(line);

                            if (found.find())
                            {
                                constVar = found.group(1);
                                line = lineBuffer.toString().replaceFirst("const\\s", "");

                                break;
                            }
                        }

                        if (constVar != null)
                        {
                            definePatterns.add(Pattern.compile(String.format("^\\s*#\\w+\\s+(\\S+)\\s+(?:.*\\W)?%s(?:\\W.*)?$", constVar)));
                            constPatterns.add(Pattern.compile(String.format("^\\s*const\\s+\\w+\\s+(\\w+)\\s*=(?:.*\\W)?%s(?:\\W.*)?$", constVar)));
                        }
                        else
                        {
                            line = lineBuffer.toString();
                        }
                    }
                }

                builder.append(line).append('\n');
            }
        }
        catch (IOException e)
        {
            /* StringReader cannot actually throw, but readLine declares it. */
            throw new UncheckedIOException(e);
        }
        finally
        {
            ShaderUniformOption.doPatch = false;
            ShaderUniformConstOption.doPatch = false;
        }

        int pos = uniformInsertPosition(builder);

        for (String uniform : uniforms)
        {
            builder.insert(pos, uniform);
        }

        return builder.toString();
    }

    static String readConstStatement(String line, BufferedReader reader, StringBuilder origin) throws IOException
    {
        origin.setLength(0);
        origin.append(line);

        ShaderCurveBridge.constParser.reset();
        ShaderCurveBridge.constParser.parseLine(line);

        while (!ShaderCurveBridge.constParser.isEnd)
        {
            line = reader.readLine();

            if (line == null)
            {
                break;
            }

            ShaderCurveBridge.constParser.parseLine(line);
            origin.append('\n').append(line);
        }

        return ShaderCurveBridge.constParser.cache.toString();
    }

    static int uniformInsertPosition(CharSequence source)
    {
        String text = source.toString();
        int version = text.indexOf("#version");
        int line = text.indexOf("#line", Math.max(version, 0));

        if (line >= 0)
        {
            return line;
        }

        if (version < 0)
        {
            return 0;
        }

        int newline = text.indexOf('\n', version);

        return newline < 0 ? text.length() : newline + 1;
    }
}
