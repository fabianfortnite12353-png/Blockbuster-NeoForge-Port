package mchorse.metamorph.client.render;

import net.minecraft.client.model.AgeableListModel;
import net.minecraft.client.model.geom.ModelPart;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.Collections;

public final class AgeableModelAccess
{
    private static final MethodHandle HEAD_PARTS = find("headParts");
    private static final MethodHandle BODY_PARTS = find("bodyParts");

    private AgeableModelAccess()
    {}

    private static MethodHandle find(String name)
    {
        try
        {
            java.lang.reflect.Method method = AgeableListModel.class.getDeclaredMethod(name);

            method.setAccessible(true);

            return MethodHandles.lookup().unreflect(method)
                .asType(MethodType.methodType(Iterable.class, AgeableListModel.class));
        }
        catch (Throwable t)
        {
            return null;
        }
    }

    public static Iterable<ModelPart> headParts(AgeableListModel<?> model)
    {
        return invoke(HEAD_PARTS, model);
    }

    public static Iterable<ModelPart> bodyParts(AgeableListModel<?> model)
    {
        return invoke(BODY_PARTS, model);
    }

    @SuppressWarnings("unchecked")
    private static Iterable<ModelPart> invoke(MethodHandle handle, AgeableListModel<?> model)
    {
        if (handle == null || model == null)
        {
            return Collections.emptyList();
        }

        try
        {
            Iterable<ModelPart> result = (Iterable<ModelPart>) (Iterable<?>) handle.invokeExact(model);

            return result == null ? Collections.<ModelPart>emptyList() : result;
        }
        catch (Throwable t)
        {
            return Collections.emptyList();
        }
    }
}
