package mchorse.blockbuster.client.gui.dashboard.panels.recording_editor;

import mchorse.blockbuster.recording.actions.Action;
import mchorse.blockbuster.recording.actions.ActionRegistry;

public class RecordTimelineColors
{
    public static float actionHue(Action action)
    {
        return (ActionRegistry.getType(action) - 1) / ((float) ActionRegistry.getMaxID());
    }

    public static int actionColor(Action action)
    {
        return hsvToRgb(actionHue(action), 1F, 1F);
    }

    public static float selectedHue(float hue)
    {
        return clamp((hue - 0.5F) < 0 ? 0.5F + hue : hue - 0.5F, 0F, 0.5F);
    }

    public static int selectedColor(Action action)
    {
        return hsvToRgb(selectedHue(actionHue(action)), 0.5F, 1F);
    }

    public static int hsvToRgb(float hue, float saturation, float value)
    {
        int i = (int) (hue * 6.0F) % 6;
        float f = hue * 6.0F - i;
        float g = value * (1.0F - saturation);
        float h = value * (1.0F - f * saturation);
        float k = value * (1.0F - (1.0F - f) * saturation);
        float l;
        float m;
        float n;

        switch (i)
        {
            case 0:
                l = value;
                m = k;
                n = g;
                break;
            case 1:
                l = h;
                m = value;
                n = g;
                break;
            case 2:
                l = g;
                m = value;
                n = k;
                break;
            case 3:
                l = g;
                m = h;
                n = value;
                break;
            case 4:
                l = k;
                m = g;
                n = value;
                break;
            case 5:
                l = value;
                m = g;
                n = h;
                break;
            default:
                throw new RuntimeException("Something went wrong when converting from HSV to RGB. Input was " + hue + ", " + saturation + ", " + value);
        }

        int o = clampInt((int) (l * 255.0F), 0, 255);
        int p = clampInt((int) (m * 255.0F), 0, 255);
        int q = clampInt((int) (n * 255.0F), 0, 255);

        return o << 16 | p << 8 | q;
    }

    private static float clamp(float value, float min, float max)
    {
        return value < min ? min : (Math.min(value, max));
    }

    private static int clampInt(int value, int min, int max)
    {
        return value < min ? min : (Math.min(value, max));
    }
}
