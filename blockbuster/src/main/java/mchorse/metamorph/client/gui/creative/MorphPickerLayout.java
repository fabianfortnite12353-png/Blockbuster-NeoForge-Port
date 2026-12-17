package mchorse.metamorph.client.gui.creative;

public final class MorphPickerLayout
{
    public static final int CELL_WIDTH = 55;
    public static final int CELL_HEIGHT = 70;
    public static final int HEADER_HEIGHT = 20;
    public static final int CATEGORY_HEIGHT = 16;
    public static final int LAST_SECTION_TAIL = 30;
    public static final int SCROLL_SPEED = 45;
    public static final int QUICK_EDITOR_WIDTH = 200;

    private MorphPickerLayout()
    {}

    public static int perRow(int areaWidth)
    {
        return Math.max(areaWidth / CELL_WIDTH, 1);
    }
}
