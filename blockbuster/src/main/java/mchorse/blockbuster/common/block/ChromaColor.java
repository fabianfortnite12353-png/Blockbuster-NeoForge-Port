package mchorse.blockbuster.common.block;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;

public enum ChromaColor implements StringRepresentable
{
    GREEN("green"), BLUE("blue"), RED("red"), YELLOW("yellow"), CYAN("cyan"), PURPLE("purple"), WHITE("white"), BLACK("black");

    public final String name;

    private ChromaColor(String name)
    {
        this.name = name;
    }

    @Override
    public String getSerializedName()
    {
        return this.name;
    }

    public static ChromaColor byMeta(int meta)
    {
        ChromaColor[] values = values();

        if (meta < 0 || meta >= values.length)
        {
            return GREEN;
        }

        return values[meta];
    }

    public static ChromaColor fromStack(ItemStack stack)
    {
        if (stack == null)
        {
            return GREEN;
        }

        net.minecraft.world.item.component.BlockItemStateProperties props = stack.get(net.minecraft.core.component.DataComponents.BLOCK_STATE);
        String value = props == null ? null : props.properties().get("color");

        if (value == null)
        {
            return GREEN;
        }

        return byName(value);
    }

    /**
     * Lookup by serialized name, defaulting to {@link #GREEN} (total reader).
     */
    public static ChromaColor byName(String name)
    {
        for (ChromaColor color : values())
        {
            if (color.name.equals(name))
            {
                return color;
            }
        }

        return GREEN;
    }
}
