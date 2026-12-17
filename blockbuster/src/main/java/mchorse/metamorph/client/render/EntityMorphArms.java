package mchorse.metamorph.client.render;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.model.AgeableListModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.QuadrupedModel;
import net.minecraft.client.model.geom.ModelPart;

public final class EntityMorphArms
{
    private EntityMorphArms()
    {
    }

    public static final class Arms
    {
        public final ModelPart left;
        public final ModelPart right;

        public Arms(ModelPart left, ModelPart right)
        {
            this.left = left;
            this.right = right;
        }

        public boolean complete()
        {
            return this.left != null && this.right != null;
        }
    }

    public static Arms find(EntityModel<?> model)
    {
        if (model instanceof HumanoidModel)
        {
            HumanoidModel<?> biped = (HumanoidModel<?>) model;

            return new Arms(biped.leftArm, biped.rightArm);
        }

        if (model instanceof QuadrupedModel)
        {
            QuadrupedModel<?> quadruped = (QuadrupedModel<?>) model;

            return new Arms(quadruped.leftHindLeg, quadruped.rightFrontLeg);
        }

        return byPivot(parts(model));
    }

    public static Arms byPivot(List<ModelPart> parts)
    {
        if (parts == null || parts.isEmpty())
        {
            return new Arms(null, null);
        }

        List<ModelPart> left = new ArrayList<ModelPart>(parts);
        List<ModelPart> right = new ArrayList<ModelPart>(parts);

        left.sort(new Comparator<ModelPart>()
        {
            @Override
            public int compare(ModelPart a, ModelPart b)
            {
                return truncate(a.x - b.x);
            }
        });

        right.sort(new Comparator<ModelPart>()
        {
            @Override
            public int compare(ModelPart a, ModelPart b)
            {
                return truncate(b.x - a.x);
            }
        });

        return new Arms(left.get(0), right.get(0));
    }

    public static int truncate(float delta)
    {
        return (int) (delta < 0 ? Math.floor(delta) : Math.ceil(delta));
    }

    public static List<ModelPart> parts(EntityModel<?> model)
    {
        List<ModelPart> parts = new ArrayList<ModelPart>();

        if (model instanceof AgeableListModel)
        {
            AgeableListModel<?> animal = (AgeableListModel<?>) model;

            for (ModelPart part : AgeableModelAccess.headParts(animal))
            {
                collect(part, parts);
            }

            for (ModelPart part : AgeableModelAccess.bodyParts(animal))
            {
                collect(part, parts);
            }
        }
        else if (model instanceof HierarchicalModel)
        {
            collect(((HierarchicalModel<?>) model).root(), parts);
        }

        return parts;
    }

    private static void collect(ModelPart part, List<ModelPart> out)
    {
        if (part == null || out.contains(part))
        {
            return;
        }

        out.add(part);

        for (ModelPart child : part.children.values())
        {
            collect(child, out);
        }
    }
}
