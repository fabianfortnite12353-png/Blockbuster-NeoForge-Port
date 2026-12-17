package mchorse.metamorph.client.gui.overlays;

public class GuiHud
{
    /** The air maximum; the bar is hidden at or above this. */
    public static final int MAX_AIR = 300;

    /** Total number of bubbles at full air. */
    public static final int BUBBLES = 10;

    /** Icon-sheet u-offset of a full bubble. */
    public static final int ICON_FULL = 16;

    /** Icon-sheet u-offset of a partial (bursting) bubble. */
    public static final int ICON_PARTIAL = 25;

    public boolean renderSquidAir = false;

    public int squidAir = MAX_AIR;

    public static boolean shouldRender(int squidAir)
    {
        return squidAir < MAX_AIR;
    }

    public static int fullBubbles(int squidAir)
    {
        return ceil((squidAir - 2) * 10.0D / MAX_AIR);
    }

    public static int partialBubbles(int squidAir)
    {
        return ceil(squidAir * 10.0D / MAX_AIR) - fullBubbles(squidAir);
    }

    /**
     * Total bubbles drawn (full + partial) for the given air value.
     */
    public static int totalBubbles(int squidAir)
    {
        return fullBubbles(squidAir) + partialBubbles(squidAir);
    }

    public static int bubbleIconU(int i, int full)
    {
        return i < full ? ICON_FULL : ICON_PARTIAL;
    }

    private static int ceil(double value)
    {
        int i = (int) value;

        return value > (double) i ? i + 1 : i;
    }
}
