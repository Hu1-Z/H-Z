package tailorworks.betterbloodoverlay_1_20_1;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.model.AgeableListModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.ListModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.ModelPart.Cube;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.fml.util.ObfuscationReflectionHelper;

@OnlyIn(Dist.CLIENT)
final class ModelWalker {
   private static Field CUBES;
   private static Field CHILDREN;
   private static Field A_SCALE_HEAD;
   private static Field A_HEAD_Y;
   private static Field A_HEAD_Z;
   private static Field A_HEAD_SCALE;
   private static Field A_BODY_SCALE;
   private static Field A_BODY_Y;
   private static Method A_HEAD_PARTS;
   private static Method A_BODY_PARTS;
   private static Method L_PARTS;
   private static boolean reflectOk;
   private static final Map<Class<?>, List<Field>> PART_FIELDS;

   private ModelWalker() {
   }

   static void collect(EntityModel<?> model, PoseStack ps, ModelWalker.Sink sink) {
      try {
         if (reflectOk) {
            collectExact(model, ps, sink);
            return;
         }
      } catch (Throwable ignored) {
         reflectOk = false;
      }

      for (ModelPart root : fieldRoots(model)) {
         root.visit(ps, (pose, path, idx, cube) -> sink.box(pose, cube));
      }
   }

   private static void collectExact(EntityModel<?> model, PoseStack ps, ModelWalker.Sink sink) throws Exception {
      if (model instanceof HierarchicalModel<?> hm) {
         walk(hm.root(), ps, sink);
      } else if (model instanceof AgeableListModel<?> am) {
         Iterable<ModelPart> head = (Iterable<ModelPart>)A_HEAD_PARTS.invoke(am);
         Iterable<ModelPart> body = (Iterable<ModelPart>)A_BODY_PARTS.invoke(am);
         if (am.young) {
            ps.pushPose();
            if (A_SCALE_HEAD.getBoolean(am)) {
               float f = 1.5F / A_HEAD_SCALE.getFloat(am);
               ps.scale(f, f, f);
            }

            ps.translate(0.0F, A_HEAD_Y.getFloat(am) / 16.0F, A_HEAD_Z.getFloat(am) / 16.0F);

            for (ModelPart p : head) {
               walk(p, ps, sink);
            }

            ps.popPose();
            ps.pushPose();
            float f1 = 1.0F / A_BODY_SCALE.getFloat(am);
            ps.scale(f1, f1, f1);
            ps.translate(0.0F, A_BODY_Y.getFloat(am) / 16.0F, 0.0F);

            for (ModelPart p : body) {
               walk(p, ps, sink);
            }

            ps.popPose();
         } else {
            for (ModelPart p : head) {
               walk(p, ps, sink);
            }

            for (ModelPart p : body) {
               walk(p, ps, sink);
            }
         }
      } else if (model instanceof ListModel<?> lm) {
         for (ModelPart p : (Iterable)L_PARTS.invoke(lm)) {
            walk(p, ps, sink);
         }
      } else {
         for (ModelPart p : fieldRoots(model)) {
            walk(p, ps, sink);
         }
      }
   }

   private static void walk(ModelPart part, PoseStack ps, ModelWalker.Sink sink) throws Exception {
      if (part != null && part.visible) {
         List<Cube> cubes = (List<Cube>)CUBES.get(part);
         Map<String, ModelPart> children = (Map<String, ModelPart>)CHILDREN.get(part);
         if (!cubes.isEmpty() || !children.isEmpty()) {
            ps.pushPose();
            part.translateAndRotate(ps);
            if (!part.skipDraw) {
               for (Cube c : cubes) {
                  sink.box(ps.last(), c);
               }
            }

            for (ModelPart ch : children.values()) {
               walk(ch, ps, sink);
            }

            ps.popPose();
         }
      }
   }

   static List<ModelPart> fieldRoots(EntityModel<?> model) {
      if (model instanceof HierarchicalModel<?> hm) {
         try {
            return List.of(hm.root());
         } catch (Exception e) {
            return List.of();
         }
      } else {
         List<ModelPart> all = new ArrayList<>();

         for (Field f : PART_FIELDS.computeIfAbsent(model.getClass(), ModelWalker::scanFields)) {
            try {
               if (f.get(model) instanceof ModelPart p && !all.contains(p)) {
                  all.add(p);
               }
            } catch (Exception var7) {
            }
         }

         Set<ModelPart> nested = Collections.newSetFromMap(new IdentityHashMap<>());

         for (ModelPart p : all) {
            p.getAllParts().skip(1L).forEach(nested::add);
         }

         List<ModelPart> roots = new ArrayList<>();

         for (ModelPart p : all) {
            if (!nested.contains(p)) {
               roots.add(p);
            }
         }

         return roots;
      }
   }

   private static List<Field> scanFields(Class<?> cls) {
      List<Field> fields = new ArrayList<>();

      for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass()) {
         for (Field f : c.getDeclaredFields()) {
            if (f.getType() == ModelPart.class && !Modifier.isStatic(f.getModifiers())) {
               try {
                  f.setAccessible(true);
                  fields.add(f);
               } catch (Exception var8) {
               }
            }
         }
      }

      return fields;
   }

   static {
      try {
         CUBES = ObfuscationReflectionHelper.findField(ModelPart.class, "cubes");
         CHILDREN = ObfuscationReflectionHelper.findField(ModelPart.class, "children");
         A_SCALE_HEAD = ObfuscationReflectionHelper.findField(AgeableListModel.class, "scaleHead");
         A_HEAD_SCALE = ObfuscationReflectionHelper.findField(AgeableListModel.class, "babyHeadScale");
         A_BODY_SCALE = ObfuscationReflectionHelper.findField(AgeableListModel.class, "babyBodyScale");
         A_BODY_Y = ObfuscationReflectionHelper.findField(AgeableListModel.class, "bodyYOffset");
         A_HEAD_Y = ObfuscationReflectionHelper.findField(AgeableListModel.class, "babyYHeadOffset");
         A_HEAD_Z = ObfuscationReflectionHelper.findField(AgeableListModel.class, "babyZHeadOffset");
         A_HEAD_PARTS = ObfuscationReflectionHelper.findMethod(AgeableListModel.class, "headParts", new Class[0]);
         A_BODY_PARTS = ObfuscationReflectionHelper.findMethod(AgeableListModel.class, "bodyParts", new Class[0]);
         L_PARTS = ObfuscationReflectionHelper.findMethod(ListModel.class, "parts", new Class[0]);
         reflectOk = true;
      } catch (Throwable t) {
         reflectOk = false;
      }

      PART_FIELDS = new HashMap<>();
   }

   interface Sink {
      void box(Pose var1, Cube var2);
   }
}
