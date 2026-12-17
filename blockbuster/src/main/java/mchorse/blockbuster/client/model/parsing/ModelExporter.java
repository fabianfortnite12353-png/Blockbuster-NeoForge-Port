package mchorse.blockbuster.client.model.parsing;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import mchorse.blockbuster.api.Model;
import mchorse.blockbuster.api.ModelLimb;
import mchorse.blockbuster.api.ModelPose;
import mchorse.blockbuster.api.ModelTransform;
import mchorse.blockbuster.client.gui.dashboard.panels.model_editor.utils.ModelUtils;
import mchorse.mclib.utils.resources.RLUtils;
import net.minecraft.client.model.AgeableListModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.TamableAnimal;

public class ModelExporter
{
    public static final int[] DEFAULT_TEXTURE = new int[] {64, 32};

    private LivingEntity entity;
    private LivingEntityRenderer<LivingEntity, EntityModel<LivingEntity>> render;

    @SuppressWarnings({"rawtypes", "unchecked"})
    public ModelExporter(LivingEntity entity, LivingEntityRenderer render)
    {
        this.entity = entity;
        this.render = (LivingEntityRenderer<LivingEntity, EntityModel<LivingEntity>>) render;
    }

    private EntityModel<LivingEntity> getModel()
    {
        return this.render.getModel();
    }

    public Model exportModel(String name)
    {
        Model data = exportModel(name, this.getModel(), this.entity);

        this.setDefaultTexture(data);

        return data;
    }

    public String exportJSON(String name)
    {
        return ModelUtils.toJson(this.exportModel(name));
    }

    public static Model exportModel(String name, EntityModel<LivingEntity> model, LivingEntity entity)
    {
        Model data = new Model();

        pose(model, entity, false);

        List<NamedPart> roots = modelParts(model);

        data.name = name;
        data.texture = solveTextureSize(roots);

        Map<String, ModelPart> limbs = generateLimbs(data, roots);

        pose(model, entity, false);
        savePose("standing", data, limbs, entity.getBbWidth(), entity.getBbHeight());
        savePose("sleeping", data, limbs, entity.getBbWidth(), entity.getBbHeight());
        savePose("flying", data, limbs, entity.getBbWidth(), entity.getBbHeight());

        /* Save sneaking pose */
        setSneaking(entity);
        pose(model, entity, true);
        savePose("sneaking", data, limbs, entity.getBbWidth(), entity.getBbHeight());

        return data;
    }

    public static void pose(EntityModel<LivingEntity> model, LivingEntity entity, boolean sneaking)
    {
        model.attackTime = 0;
        model.riding = false;
        model.young = entity.isBaby();

        if (model instanceof HumanoidModel)
        {
            ((HumanoidModel<?>) model).crouching = sneaking;
        }

        model.prepareMobModel(entity, 0, 0, 0);
        model.setupAnim(entity, 0, 0, 0, 0, 0);
    }

    private void setDefaultTexture(Model data)
    {
        try
        {
            ResourceLocation texture = this.render.getTextureLocation(this.entity);

            if (texture != null)
            {
                data.defaultTexture = RLUtils.create(texture.getNamespace(), texture.getPath());
            }
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
    }

    public static void setSneaking(LivingEntity entity)
    {
        if (entity instanceof TamableAnimal)
        {
            ((TamableAnimal) entity).setOrderedToSit(true);
        }
        else
        {
            entity.setShiftKeyDown(true);

            if (entity.level() != null)
            {
                entity.setPose(Pose.CROUCHING);
            }
        }
    }

    public static final class NamedPart
    {
        public final String name;
        public final ModelPart part;

        public NamedPart(String name, ModelPart part)
        {
            this.name = name;
            this.part = part;
        }
    }

    public static void savePose(String poseName, Model data, Map<String, ModelPart> limbs, float width, float height)
    {
        ModelPose pose = new ModelPose();

        pose.size = new float[] {width, height, width};

        for (Map.Entry<String, ModelPart> entry : limbs.entrySet())
        {
            String key = entry.getKey();
            ModelPart part = entry.getValue();
            ModelTransform transform = new ModelTransform();

            float PI = (float) Math.PI;

            float rx = part.xRot * 180 / PI;
            float ry = part.yRot * 180 / PI;
            float rz = part.zRot * 180 / PI;

            float x = part.x;
            float y = part.y;
            float z = part.z;

            if (data.limbs.get(key).parent.isEmpty())
            {
                x *= -1;
                y = -(y - 24);
                z *= -1;
            }
            else
            {
                x *= -1;
                y *= -1;
                z *= -1;
            }

            transform.rotate = new float[] {rx, ry, rz};
            transform.translate = new float[] {x, y, z};

            pose.limbs.put(key, transform);
        }

        data.poses.put(poseName, pose);
    }

    public static Map<String, ModelPart> generateLimbs(Model data, List<NamedPart> roots)
    {
        return generateLimbs(data, roots, data.texture);
    }

    public static Map<String, ModelPart> generateLimbs(Model data, List<NamedPart> roots, int[] texture)
    {
        Map<String, ModelPart> limbs = new HashMap<String, ModelPart>();
        int[] limbId = new int[1];

        for (NamedPart root : roots)
        {
            generateLimbs(limbs, root.part, root.name, data, texture, "", limbId);
        }

        return limbs;
    }

    private static void generateLimbs(Map<String, ModelPart> limbs, ModelPart part, String partName, Model data, int[] texture, String parentName, int[] limbId)
    {
        int j = 0;
        String firstName = "";

        for (ModelPart.Cube box : part.cubes)
        {
            ModelLimb limb = new ModelLimb();
            String name = limbName(data, partName, j, limbId[0]);

            if (j == 0)
            {
                limb.mirror = isMirrored(box);
                limb.parent = parentName;
                firstName = name;
                limbs.put(name, part);
            }
            else
            {
                limb.parent = firstName;
            }

            limb.size = getModelSize(box);
            limb.texture = getModelOffset(box, texture);
            limb.anchor = getAnchor(box, limb.size);

            data.limbs.put(name, limb);

            limbId[0]++;
            j++;
        }

        for (Map.Entry<String, ModelPart> child : part.children.entrySet())
        {
            generateLimbs(limbs, child.getValue(), child.getKey(), data, texture, firstName, limbId);
        }
    }

    private static String limbName(Model data, String partName, int j, int limbId)
    {
        String name = partName.isEmpty()
            ? "limb_" + limbId
            : (j == 0 ? partName : partName + "_" + j);

        if (!data.limbs.containsKey(name))
        {
            return name;
        }

        name = "limb_" + limbId;

        for (int i = 2; data.limbs.containsKey(name); i++)
        {
            name = "limb_" + limbId + "_" + i;
        }

        return name;
    }

    public static int[] getModelSize(ModelPart.Cube box)
    {
        int w = (int) (box.maxX - box.minX);
        int h = (int) (box.maxY - box.minY);
        int d = (int) (box.maxZ - box.minZ);

        return new int[] {w, h, d};
    }

    public static int[] getModelOffset(ModelPart.Cube box, int[] texture)
    {
        float[] bounds = uvBounds(box);

        if (bounds == null)
        {
            return new int[] {0, 0};
        }

        return new int[] {(int) (bounds[0] * texture[0]), (int) (bounds[1] * texture[1])};
    }

    public static float[] getAnchor(ModelPart.Cube box, int[] size)
    {
        float w = size[0] != 0 ? -box.minX / size[0] : 0;
        float h = size[1] != 0 ? -box.minY / size[1] : 0;
        float d = size[2] != 0 ? -box.minZ / size[2] : 0;

        return new float[] {w, h, d};
    }

    public static boolean isMirrored(ModelPart.Cube box)
    {
        for (ModelPart.Polygon quad : box.polygons)
        {
            if (quad == null || quad.vertices.length < 2)
            {
                continue;
            }

            float a = quad.vertices[0].pos.x();
            float b = quad.vertices[1].pos.x();

            if (a != b)
            {
                return a < b;
            }
        }

        return false;
    }

    public static int[] solveTextureSize(List<NamedPart> roots)
    {
        List<ModelPart> parts = new ArrayList<ModelPart>();

        for (NamedPart root : roots)
        {
            collect(root.part, parts);
        }

        return solveTextureSizeForParts(parts);
    }

    public static int[] solveTextureSizeForParts(Collection<ModelPart> parts)
    {
        int width = 0;
        int height = 0;

        for (ModelPart part : parts)
        {
            for (ModelPart.Cube box : part.cubes)
            {
                if (box.polygons.length != 6)
                {
                    continue;
                }

                float[] bounds = uvBounds(box);

                if (bounds == null)
                {
                    continue;
                }

                float spanU = bounds[2] - bounds[0];
                float spanV = bounds[3] - bounds[1];

                float pixelsU = 2 * ((box.maxX - box.minX) + (box.maxZ - box.minZ));
                float pixelsV = (box.maxY - box.minY) + (box.maxZ - box.minZ);

                if (spanU > 0 && pixelsU > 0)
                {
                    width = Math.max(width, Math.round(pixelsU / spanU));
                }

                if (spanV > 0 && pixelsV > 0)
                {
                    height = Math.max(height, Math.round(pixelsV / spanV));
                }
            }
        }

        if (width <= 0 || height <= 0)
        {
            return new int[] {DEFAULT_TEXTURE[0], DEFAULT_TEXTURE[1]};
        }

        return new int[] {width, height};
    }

    private static float[] uvBounds(ModelPart.Cube box)
    {
        float minU = Float.MAX_VALUE;
        float minV = Float.MAX_VALUE;
        float maxU = -Float.MAX_VALUE;
        float maxV = -Float.MAX_VALUE;
        boolean any = false;

        for (ModelPart.Polygon quad : box.polygons)
        {
            if (quad == null)
            {
                continue;
            }

            for (ModelPart.Vertex vertex : quad.vertices)
            {
                minU = Math.min(vertex.u, minU);
                minV = Math.min(vertex.v, minV);
                maxU = Math.max(vertex.u, maxU);
                maxV = Math.max(vertex.v, maxV);
                any = true;
            }
        }

        return any ? new float[] {minU, minV, maxU, maxV} : null;
    }

    public static List<NamedPart> modelParts(EntityModel<?> model)
    {
        List<NamedPart> parts = new ArrayList<NamedPart>();
        Set<ModelPart> seen = new HashSet<ModelPart>();

        for (Field field : getInheritedFields(model.getClass()))
        {
            Class<?> type = field.getType();
            boolean single = ModelPart.class.equals(type);
            boolean array = ModelPart[].class.equals(type);

            if (!single && !array)
            {
                continue;
            }

            try
            {
                field.setAccessible(true);

                if (single)
                {
                    add(parts, seen, field.getName(), (ModelPart) field.get(model));
                }
                else
                {
                    ModelPart[] more = (ModelPart[]) field.get(model);

                    for (int i = 0; more != null && i < more.length; i++)
                    {
                        add(parts, seen, field.getName() + "_" + i, more[i]);
                    }
                }
            }
            catch (Exception e)
            {
                e.printStackTrace();

                continue;
            }
        }

        if (parts.isEmpty())
        {
            for (ModelPart part : accessorParts(model))
            {
                add(parts, seen, "limb_" + parts.size(), part);
            }
        }

        /* Eliminate any parts reachable from another part */
        List<NamedPart> roots = new ArrayList<NamedPart>();

        for (NamedPart child : parts)
        {
            boolean isChild = false;

            for (NamedPart parent : parts)
            {
                if (parent.part != child.part && contains(parent.part, child.part))
                {
                    isChild = true;

                    break;
                }
            }

            if (!isChild)
            {
                roots.add(child);
            }
        }

        return roots;
    }

    private static void add(List<NamedPart> parts, Set<ModelPart> seen, String name, ModelPart part)
    {
        if (part != null && seen.add(part))
        {
            parts.add(new NamedPart(name, part));
        }
    }

    /** Whether {@code needle} sits anywhere below {@code part}. */
    private static boolean contains(ModelPart part, ModelPart needle)
    {
        for (ModelPart child : part.children.values())
        {
            if (child == needle || contains(child, needle))
            {
                return true;
            }
        }

        return false;
    }

    private static List<ModelPart> accessorParts(EntityModel<?> model)
    {
        List<ModelPart> parts = new ArrayList<ModelPart>();

        if (model instanceof AgeableListModel)
        {
            AgeableListModel<?> animal = (AgeableListModel<?>) model;

            for (ModelPart part : mchorse.metamorph.client.render.AgeableModelAccess.headParts(animal))
            {
                parts.add(part);
            }

            for (ModelPart part : mchorse.metamorph.client.render.AgeableModelAccess.bodyParts(animal))
            {
                parts.add(part);
            }
        }
        else if (model instanceof HierarchicalModel)
        {
            parts.add(((HierarchicalModel<?>) model).root());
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

    /**
     * From StackOverflow
     */
    public static List<Field> getInheritedFields(Class<?> type)
    {
        List<Field> fields = new ArrayList<Field>();

        for (Class<?> c = type; c != null; c = c.getSuperclass())
        {
            fields.addAll(Arrays.asList(c.getDeclaredFields()));
        }

        return fields;
    }
}
