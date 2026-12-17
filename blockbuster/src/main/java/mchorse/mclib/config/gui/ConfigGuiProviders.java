package mchorse.mclib.config.gui;

import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiButtonElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiCirculateElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiToggleElement;
import mchorse.mclib.client.gui.framework.elements.input.GuiColorElement;
import mchorse.mclib.client.gui.framework.elements.input.GuiKeybindElement;
import mchorse.mclib.client.gui.framework.elements.input.GuiTextElement;
import mchorse.mclib.client.gui.framework.elements.input.GuiTexturePicker;
import mchorse.mclib.client.gui.framework.elements.input.GuiTrackpadElement;
import mchorse.mclib.client.gui.framework.elements.utils.GuiLabel;
import mchorse.mclib.client.gui.utils.Elements;
import mchorse.mclib.client.gui.utils.keys.IKey;
import mchorse.mclib.config.values.IConfigGuiProvider;
import mchorse.mclib.config.values.Value;
import mchorse.mclib.config.values.ValueBoolean;
import mchorse.mclib.config.values.ValueDouble;
import mchorse.mclib.config.values.ValueFloat;
import mchorse.mclib.config.values.ValueInt;
import mchorse.mclib.config.values.ValueLong;
import mchorse.mclib.config.values.ValueRL;
import mchorse.mclib.config.values.ValueString;
import net.minecraft.client.Minecraft;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ConfigGuiProviders
{
    public static GuiTexturePicker picker;

    private static final Map<Class<? extends Value>, IValueGuiFactory<? extends Value>> FACTORIES = new LinkedHashMap<Class<? extends Value>, IValueGuiFactory<? extends Value>>();

    public interface IValueGuiFactory<T extends Value>
    {
        public List<GuiElement> getFields(Minecraft mc, GuiConfigPanel gui, T value);
    }

    static
    {
        register(ValueBoolean.class, ConfigGuiProviders::booleanFields);
        register(ValueInt.class, ConfigGuiProviders::intFields);
        register(ValueLong.class, ConfigGuiProviders::longFields);
        register(ValueFloat.class, ConfigGuiProviders::floatFields);
        register(ValueDouble.class, ConfigGuiProviders::doubleFields);
        register(ValueString.class, ConfigGuiProviders::stringFields);
        register(ValueRL.class, ConfigGuiProviders::rlFields);
    }

    public static <T extends Value> void register(Class<T> type, IValueGuiFactory<T> factory)
    {
        FACTORIES.put(type, factory);
    }

    public static boolean has(Value value)
    {
        return value instanceof IConfigGuiProvider || get(value.getClass()) != null;
    }

    public static IValueGuiFactory<? extends Value> get(Class<? extends Value> type)
    {
        Class<?> current = type;

        while (current != null && Value.class.isAssignableFrom(current))
        {
            IValueGuiFactory<? extends Value> factory = FACTORIES.get(current);

            if (factory != null)
            {
                return factory;
            }

            current = current.getSuperclass();
        }

        return null;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static List<GuiElement> getFields(Minecraft mc, GuiConfigPanel gui, Value value)
    {
        if (value instanceof IConfigGuiProvider)
        {
            return ((IConfigGuiProvider) value).getFields(mc, gui);
        }

        IValueGuiFactory factory = get(value.getClass());

        return factory == null ? null : factory.getFields(mc, gui, value);
    }

    private static List<GuiElement> booleanFields(Minecraft mc, GuiConfigPanel gui, ValueBoolean value)
    {
        GuiToggleElement toggle = new GuiToggleElement(mc, value);

        toggle.flex().reset();

        return Arrays.asList(toggle);
    }

    private static List<GuiElement> intFields(Minecraft mc, GuiConfigPanel gui, ValueInt value)
    {
        GuiElement element = new GuiElement(mc);
        GuiLabel label = Elements.label(IKey.lang(value.getLabelKey()), 0).anchor(0, 0.5F);

        element.flex().row(0).preferred(0).height(20);
        element.add(label);

        if (value.getSubtype() == ValueInt.Subtype.COLOR || value.getSubtype() == ValueInt.Subtype.COLOR_ALPHA)
        {
            GuiColorElement color = new GuiColorElement(mc, value);

            color.flex().w(90);
            element.add(color.removeTooltip());
        }
        else if (value.getSubtype() == ValueInt.Subtype.KEYBIND || value.getSubtype() == ValueInt.Subtype.COMBOKEY)
        {
            GuiKeybindElement keybind = new GuiKeybindElement(mc, value);

            keybind.flex().w(90);
            element.add(keybind.removeTooltip());
        }
        else if (value.getSubtype() == ValueInt.Subtype.MODES)
        {
            GuiCirculateElement button = new GuiCirculateElement(mc, null);

            for (IKey key : value.getLabels())
            {
                button.addLabel(key);
            }

            button.callback = (b) -> value.set(button.getValue());
            button.setValue(value.get());
            button.flex().w(90);
            element.add(button);
        }
        else
        {
            GuiTrackpadElement trackpad = new GuiTrackpadElement(mc, value);

            trackpad.flex().w(90);
            element.add(trackpad.removeTooltip());
        }

        return Arrays.asList(element.tooltip(IKey.lang(value.getCommentKey())));
    }

    private static List<GuiElement> longFields(Minecraft mc, GuiConfigPanel gui, ValueLong value)
    {
        GuiElement element = new GuiElement(mc);
        GuiLabel label = Elements.label(IKey.lang(value.getLabelKey()), 0).anchor(0, 0.5F);

        element.flex().row(0).preferred(0).height(20);
        element.add(label);

        GuiTrackpadElement trackpad = new GuiTrackpadElement(mc, value);

        trackpad.flex().w(90);
        element.add(trackpad.removeTooltip());

        return Arrays.asList(element.tooltip(IKey.lang(value.getCommentKey())));
    }

    private static List<GuiElement> floatFields(Minecraft mc, GuiConfigPanel gui, ValueFloat value)
    {
        GuiElement element = new GuiElement(mc);
        GuiLabel label = Elements.label(IKey.lang(value.getLabelKey()), 0).anchor(0, 0.5F);
        GuiTrackpadElement trackpad = new GuiTrackpadElement(mc, value);

        trackpad.flex().w(90);

        element.flex().row(0).preferred(0).height(20);
        element.add(label, trackpad.removeTooltip());

        return Arrays.asList(element.tooltip(IKey.lang(value.getCommentKey())));
    }

    private static List<GuiElement> doubleFields(Minecraft mc, GuiConfigPanel gui, ValueDouble value)
    {
        GuiElement element = new GuiElement(mc);
        GuiLabel label = Elements.label(IKey.lang(value.getLabelKey()), 0).anchor(0, 0.5F);
        GuiTrackpadElement trackpad = new GuiTrackpadElement(mc, value);

        trackpad.flex().w(90);

        element.flex().row(0).preferred(0).height(20);
        element.add(label, trackpad.removeTooltip());

        return Arrays.asList(element.tooltip(IKey.lang(value.getCommentKey())));
    }

    private static List<GuiElement> stringFields(Minecraft mc, GuiConfigPanel gui, ValueString value)
    {
        GuiElement element = new GuiElement(mc);
        GuiLabel label = Elements.label(IKey.lang(value.getConfig().getValueLabelKey(value)), 0).anchor(0, 0.5F);
        GuiTextElement textbox = new GuiTextElement(mc, value);

        textbox.field.setMaxStringLength(10000);
        textbox.setText(value.get());
        textbox.flex().w(90);

        element.flex().row(0).preferred(0).height(20);
        element.add(label, textbox.removeTooltip());

        return Arrays.asList(element.tooltip(IKey.lang(value.getConfig().getValueCommentKey(value))));
    }

    private static List<GuiElement> rlFields(Minecraft mc, GuiConfigPanel gui, ValueRL value)
    {
        GuiElement element = new GuiElement(mc);
        GuiLabel label = Elements.label(IKey.lang(value.getLabelKey()), 0).anchor(0, 0.5F);
        GuiButtonElement pick = new GuiButtonElement(mc, IKey.lang("mclib.gui.pick_texture"), (button) ->
        {
            if (picker == null)
            {
                picker = new GuiTexturePicker(mc, null);
            }

            picker.callback = value::set;
            picker.fill(value.get());
            picker.flex().relative(gui).wh(1F, 1F);
            picker.resize();

            if (picker.hasParent())
            {
                picker.removeFromParent();
            }

            gui.add(picker);
        });

        pick.flex().w(90);

        element.flex().row(0).preferred(0).height(20);
        element.add(label, pick);

        return Arrays.asList(element.tooltip(IKey.lang(value.getCommentKey())));
    }
}
