package mchorse.blockbuster.fabric;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class KeyBindingHelper
{
    static final List<KeyMapping> QUEUE = Collections.synchronizedList(new ArrayList<>());

    private KeyBindingHelper()
    {}

    public static KeyMapping registerKeyBinding(KeyMapping binding)
    {
        QUEUE.add(binding);

        return binding;
    }

    public static InputConstants.Key getBoundKeyOf(KeyMapping binding)
    {
        return binding.getKey();
    }
}
