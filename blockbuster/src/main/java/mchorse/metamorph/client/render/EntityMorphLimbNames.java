package mchorse.metamorph.client.render;

import mchorse.metamorph.api.morphs.EntityMorphLimbs;
import net.minecraft.client.model.AgeableListModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.QuadrupedModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartNames;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

public final class EntityMorphLimbNames
{
    private EntityMorphLimbNames()
    {}

    public static final String[] BIPED = {
        PartNames.HEAD,
        PartNames.HAT,
        PartNames.BODY,
        PartNames.RIGHT_ARM,
        PartNames.LEFT_ARM,
        PartNames.RIGHT_LEG,
        PartNames.LEFT_LEG
    };

    public static final String[] QUADRUPED = {
        PartNames.HEAD,
        PartNames.BODY,
        PartNames.RIGHT_HIND_LEG,
        PartNames.LEFT_HIND_LEG,
        PartNames.RIGHT_FRONT_LEG,
        PartNames.LEFT_FRONT_LEG
    };

    public static Collection<String> names(EntityModel<?> model)
    {
        if (model == null)
        {
            return Collections.emptyList();
        }

        Set<String> names = new LinkedHashSet<String>();

        if (model instanceof HumanoidModel)
        {
            Collections.addAll(names, BIPED);
        }
        else if (model instanceof QuadrupedModel)
        {
            Collections.addAll(names, QUADRUPED);
        }

        for (ModelPart part : EntityMorphArms.parts(model))
        {
            names.addAll(part.children.keySet());
        }

        return names;
    }

    public static void collect(ModelPart part, Set<String> names)
    {
        if (part == null)
        {
            return;
        }

        for (Map.Entry<String, ModelPart> entry : part.children.entrySet())
        {
            names.add(entry.getKey());
            collect(entry.getValue(), names);
        }
    }
}
