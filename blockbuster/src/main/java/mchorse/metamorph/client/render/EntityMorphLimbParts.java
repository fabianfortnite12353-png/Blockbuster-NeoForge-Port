package mchorse.metamorph.client.render;

import mchorse.metamorph.Metamorph;
import net.minecraft.client.model.AgeableListModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.QuadrupedModel;
import net.minecraft.client.model.geom.ModelPart;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class EntityMorphLimbParts
{
    /** One-shot "no such limb on this model" warning keys. */
    private static final Set<String> WARNED = ConcurrentHashMap.newKeySet();

    private EntityMorphLimbParts()
    {}

    public static List<ModelPart> path(EntityModel<?> model, String limb)
    {
        if (model == null || limb == null || limb.isEmpty())
        {
            return null;
        }

        ModelPart root = namedRoots(model).get(limb);

        if (root != null)
        {
            return Collections.singletonList(root);
        }

        for (ModelPart part : roots(model))
        {
            List<ModelPart> path = descend(part, limb);

            if (path != null)
            {
                return path;
            }
        }

        warn(model, limb);

        return null;
    }

    public static Map<String, ModelPart> namedRoots(EntityModel<?> model)
    {
        Map<String, ModelPart> roots = new LinkedHashMap<String, ModelPart>();

        if (model instanceof HumanoidModel)
        {
            HumanoidModel<?> biped = (HumanoidModel<?>) model;
            ModelPart[] parts = {biped.head, biped.hat, biped.body, biped.rightArm, biped.leftArm, biped.rightLeg, biped.leftLeg};

            put(roots, EntityMorphLimbNames.BIPED, parts);
        }
        else if (model instanceof QuadrupedModel)
        {
            QuadrupedModel<?> quadruped = (QuadrupedModel<?>) model;
            ModelPart[] parts = {quadruped.head, quadruped.body, quadruped.rightHindLeg, quadruped.leftHindLeg, quadruped.rightFrontLeg, quadruped.leftFrontLeg};

            put(roots, EntityMorphLimbNames.QUADRUPED, parts);
        }

        return roots;
    }

    private static void put(Map<String, ModelPart> roots, String[] names, ModelPart[] parts)
    {
        for (int i = 0; i < names.length; i++)
        {
            if (parts[i] != null)
            {
                roots.put(names[i], parts[i]);
            }
        }
    }

    public static List<ModelPart> roots(EntityModel<?> model)
    {
        List<ModelPart> roots = new ArrayList<ModelPart>();

        if (model instanceof AgeableListModel)
        {
            AgeableListModel<?> animal = (AgeableListModel<?>) model;

            for (ModelPart part : AgeableModelAccess.headParts(animal))
            {
                roots.add(part);
            }

            for (ModelPart part : AgeableModelAccess.bodyParts(animal))
            {
                roots.add(part);
            }
        }
        else if (model instanceof HierarchicalModel)
        {
            roots.add(((HierarchicalModel<?>) model).root());
        }

        return roots;
    }

    private static List<ModelPart> descend(ModelPart part, String limb)
    {
        if (part == null)
        {
            return null;
        }

        for (Map.Entry<String, ModelPart> entry : part.children.entrySet())
        {
            if (entry.getKey().equals(limb))
            {
                List<ModelPart> path = new ArrayList<ModelPart>();

                path.add(part);
                path.add(entry.getValue());

                return path;
            }

            List<ModelPart> deeper = descend(entry.getValue(), limb);

            if (deeper != null)
            {
                deeper.add(0, part);

                return deeper;
            }
        }

        return null;
    }

    private static void warn(EntityModel<?> model, String limb)
    {
        String key = model.getClass().getName() + "#" + limb;

        if (WARNED.add(key))
        {
            Metamorph.LOGGER.warn("body part is attached to limb \"{}\", which {} does not have - the part is not drawn", limb, model.getClass().getSimpleName());
        }
    }
}
