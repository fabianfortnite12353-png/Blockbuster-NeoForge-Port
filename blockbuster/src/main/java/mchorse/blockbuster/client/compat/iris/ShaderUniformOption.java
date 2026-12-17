package mchorse.blockbuster.client.compat.iris;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ShaderUniformOption
{
    public static final int NOT_SUPPORT = 0;
    public static final int INTEGER = 1;
    public static final int FLOAT = 2;

    public static final Pattern PATTERN_VARIABLE = Pattern.compile("^\\s*#define\\s+(\\w+)\\s+(-?[0-9\\.Ff]+|\\w+)\\s*(//.*)?$");

    /** @see ShaderUniformOption the {@code doPatch} latch */
    public static boolean doPatch = false;

    public final String name;
    public final String description;
    public final String[] values;
    public final String path;

    public final Pattern defineChecker;
    public final Pattern caseChecker;
    public final Pattern arrayChecker;

    public String value;
    public int uniformType;

    private boolean enabled = true;
    private boolean visible;
    private String nameText;

    public ShaderUniformOption(String name, String description, String value, String[] values, String path)
    {
        this.name = name;
        this.description = description;
        this.value = value;
        this.values = values == null ? new String[] {value} : values;
        this.path = path;
        this.nameText = name;
        this.visible = this.values.length > 1;

        this.defineChecker = Pattern.compile(String.format(".*\\W%s(?:\\W.*)?", name));
        this.caseChecker = Pattern.compile(String.format("^\\s*case\\s+%s\\s*:", name));
        this.arrayChecker = Pattern.compile(String.format("\\[(?:.*\\W)?%s(?:\\W.*)?\\]", name));

        if (value != null && !this.checkReversedName(name))
        {
            boolean isInteger = true;
            boolean isFloat = true;

            for (String val : this.values)
            {
                isInteger = isInteger && this.checkInt(val);
                isFloat = isFloat && this.checkFloat(val);
            }

            this.uniformType = isInteger ? INTEGER : (isFloat ? FLOAT : NOT_SUPPORT);
        }
        else
        {
            this.uniformType = NOT_SUPPORT;
        }
    }

    public String getName()
    {
        return this.name;
    }

    public String getValue()
    {
        return this.value;
    }

    public String[] getValues()
    {
        return this.values;
    }

    public String getNameText()
    {
        return this.nameText;
    }

    public void setNameText(String nameText)
    {
        this.nameText = nameText == null ? this.name : nameText;
    }

    public boolean isEnabled()
    {
        return this.enabled;
    }

    public void setEnabled(boolean enabled)
    {
        this.enabled = enabled;
    }

    public boolean isVisible()
    {
        return this.visible;
    }

    public void setVisible(boolean visible)
    {
        this.visible = visible;
    }

    public boolean matchesLine(String line)
    {
        if (this.isUniform() && !doPatch)
        {
            return false;
        }

        Matcher matcher = PATTERN_VARIABLE.matcher(line);

        if (!matcher.matches())
        {
            return false;
        }

        String captured = matcher.group(1);

        return captured.matches(this.getName());
    }

    public String getSourceLine()
    {
        if (this.isUniform())
        {
            return "#define " + this.getName() + " " + ShaderCurveBridge.UNIFORM_PREFIX + this.getName();
        }

        return "#define " + this.getName() + " " + this.getValue() + " // Shader option " + this.getValue();
    }

    public boolean isUniform()
    {
        return this.uniformType != NOT_SUPPORT && ShaderCurveBridge.areOptionCurvesEnabled();
    }

    public void checkMacro(String line)
    {
        if (this.defineChecker.matcher(line).matches())
        {
            this.uniformType = NOT_SUPPORT;
        }
    }

    public void checkCase(String line)
    {
        if (this.caseChecker.matcher(line).find())
        {
            this.uniformType = NOT_SUPPORT;
        }
    }

    public void checkArray(String line)
    {
        if (this.arrayChecker.matcher(line).find())
        {
            this.uniformType = NOT_SUPPORT;
        }
    }

    private boolean checkInt(String str)
    {
        try
        {
            Integer.parseInt(str);

            return true;
        }
        catch (NumberFormatException e)
        {
            return false;
        }
    }

    private boolean checkFloat(String str)
    {
        try
        {
            Float.parseFloat(str);

            return true;
        }
        catch (NumberFormatException e)
        {
            return false;
        }
    }

    private boolean checkReversedName(String name)
    {
        return name == null || name.contains("__") || name.toLowerCase().startsWith("gl_");
    }

    @Override
    public String toString()
    {
        return "ShaderUniformOption{" + this.name + ", type=" + this.uniformType + "}";
    }
}
