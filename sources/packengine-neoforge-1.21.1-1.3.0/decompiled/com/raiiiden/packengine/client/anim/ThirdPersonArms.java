package com.raiiiden.packengine.client.anim;

import com.mojang.blaze3d.Blaze3D;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.raiiiden.packengine.client.geo.GeoAssets;
import com.raiiiden.packengine.client.geo.GeoMeshRenderer;
import com.raiiiden.packengine.common.item.PackEngineItem;
import com.raiiiden.packengine.engine.anim.AnimController;
import com.raiiiden.packengine.engine.anim.AnimInstance;
import com.raiiiden.packengine.engine.anim.BonePose;
import com.raiiiden.packengine.engine.geo.GeoBone;
import com.raiiiden.packengine.engine.geo.GeoCube;
import com.raiiiden.packengine.engine.geo.GeoModel;
import com.raiiiden.packengine.engine.geo.GeoQuad;
import com.raiiiden.packengine.pack.definition.AutoThirdPerson;
import com.raiiiden.packengine.pack.definition.ItemDefinition;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.Map.Entry;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector4f;

public final class ThirdPersonArms {
   public static final String LEFT_BONE = "left_hand";
   public static final String RIGHT_BONE = "right_hand";
   private static final float GRIP_NEAR = 7.0F;
   private static final float GRIP_FAR = 11.0F;
   private static final float ITEM_NEAR = 2.5F;
   private static final float ITEM_FAR = 4.5F;
   private static final float TORSO_X = 5.5F;
   private static final float TORSO_Z = 3.5F;
   private static final Map<GeoModel, float[]> BOUNDS = new WeakHashMap<>();
   private static final Map<GeoModel, boolean[]> ARM_CHAINS = new WeakHashMap<>();
   private static final double FADE = 3.0;
   private static final String RIG_PREFIX = "packengine:entity/";
   private static final Map<Integer, ThirdPersonArms.RigPlay> PLAYS = new HashMap<>();

   private ThirdPersonArms() {
   }

   public static boolean playOn(int entityId, PackEngineItem item, ItemStack stack, String clip, int transitionTicks) {
      String rig = "packengine:entity/" + entityId;
      ThirdPersonArms.RigPlay old = PLAYS.get(entityId);
      if (old != null && old.item != item) {
         ItemAnimations.forgetRig(old.item, old.rig);
         old = null;
      }

      AnimController controller = ItemAnimations.rig(item, rig).controller();
      controller.setTransitionLength(transitionTicks);
      controller.forceAnimationReset();
      if (!controller.tryTriggerAnimation(PackEngineItem.extraTriggerKey(clip))) {
         return false;
      }

      double now = now();
      double started = now;
      if (old != null) {
         started = Double.isNaN(old.ending) ? old.started : now - 3.0 * Math.max(0.0, 1.0 - (now - old.ending) / 3.0);
      }

      PLAYS.put(entityId, new ThirdPersonArms.RigPlay(item, rig, stack, started));
      return true;
   }

   public static void stopOn(int entityId) {
      ThirdPersonArms.RigPlay play = PLAYS.get(entityId);
      if (play != null && Double.isNaN(play.ending)) {
         play.ending = now();
         ItemAnimations.rig(play.item, play.rig).controller().stopTriggeredAnimation();
      }
   }

   public static boolean playingOn(int entityId) {
      ThirdPersonArms.RigPlay play = PLAYS.get(entityId);
      return play != null && Double.isNaN(play.ending);
   }

   public static boolean apply(PlayerModel<?> model, LivingEntity entity, float headX, float headY) {
      boolean posed = false;

      for (InteractionHand hand : new InteractionHand[]{InteractionHand.OFF_HAND, InteractionHand.MAIN_HAND}) {
         ItemStack stack = entity.getItemInHand(hand);
         if (stack.getItem() instanceof PackEngineItem item) {
            ItemDefinition definition = item.getDefinition();
            AutoThirdPerson auto = definition.autoThirdPerson();
            if (auto != null) {
               HumanoidArm arm = hand == InteractionHand.MAIN_HAND ? entity.getMainArm() : entity.getMainArm().getOpposite();
               AnimInstance pose = ItemAnimations.holder(item, entity.getId()).animate(stack);
               posed |= poseHands(model, definition, auto, pose, arm == HumanoidArm.LEFT, headX, headY, 1.0F);
            }
         }
      }

      return applyRig(model, entity, headX, headY) || posed;
   }

   private static boolean applyRig(PlayerModel<?> model, LivingEntity entity, float headX, float headY) {
      ThirdPersonArms.RigPlay play = PLAYS.get(entity.getId());
      if (play == null) {
         return false;
      }

      ItemAnimations.Entry entry = ItemAnimations.rig(play.item, play.rig);
      AnimInstance pose = entry.animate(play.stack);
      double now = now();
      if (Double.isNaN(play.ending) && entry.controller().triggeredSequence() == null) {
         play.ending = now;
      }

      float weight = (float)Math.min(
         Mth.clamp((now - play.started) / 3.0, 0.0, 1.0), Double.isNaN(play.ending) ? 1.0 : 1.0 - Mth.clamp((now - play.ending) / 3.0, 0.0, 1.0)
      );
      if (!Double.isNaN(play.ending) && now - play.ending >= 3.0) {
         PLAYS.remove(entity.getId());
         ItemAnimations.forgetRig(play.item, play.rig);
         return false;
      } else {
         ItemDefinition definition = play.item.getDefinition();
         AutoThirdPerson auto = definition.autoThirdPerson() != null ? definition.autoThirdPerson() : AutoThirdPerson.DEFAULT;
         return weight > 0.0F && poseHands(model, definition, auto, pose, entity.getMainArm() == HumanoidArm.LEFT, headX, headY, weight);
      }
   }

   private static boolean poseHands(
      PlayerModel<?> model,
      ItemDefinition definition,
      AutoThirdPerson auto,
      @Nullable AnimInstance animated,
      boolean left,
      float headX,
      float headY,
      float weight
   ) {
      if (animated == null) {
         return false;
      }

      GeoModel geo = GeoAssets.model(definition.model());
      if (geo == null) {
         return false;
      }

      int holding = geo.boneIndex(auto.leftHand() ? "left_hand" : "right_hand");
      if (holding < 0) {
         return false;
      }

      BonePose pose = unscaledArms(geo, animated);
      boolean mirror = left != auto.leftHand();
      boolean flip = flips(definition);
      Matrix3f head = new Matrix3f().set(new Quaternionf().rotationZYX(model.head.zRot, headY, headX * auto.followPitch()));
      Matrix4f grip = armFrame(geo, pose, holding, auto.leftHand(), flip, new Matrix4f());
      ModelPart holder = left ? model.leftArm : model.rightArm;
      poseArm(holder, model.body, left, geo, grip, holding, auto.leftHand(), flip, mirror, head, auto.maxOffset(), weight);
      int free = geo.boneIndex(auto.leftHand() ? "right_hand" : "left_hand");
      if (free < 0) {
         return true;
      }

      Matrix4f other = armFrame(geo, pose, free, !auto.leftHand(), flip, new Matrix4f());
      float helping = weight
         * (auto.twoHanded() != null ? (auto.twoHanded() ? 1.0F : 0.0F) : gripWeight(geo, pose, auto.hiddenBones(), grip, auto.leftHand(), other));
      if (helping > 0.0F) {
         ModelPart helper = left ? model.rightArm : model.leftArm;
         Vector3f rest = new Vector3f(helper.x, helper.y, helper.z);
         poseArm(helper, model.body, !left, geo, other, free, !auto.leftHand(), flip, mirror, head, auto.maxOffset(), helping);
         Vector3f spot = new Matrix4f(grip).invert().transformPosition(other.transformPosition(fist(!auto.leftHand()), new Vector3f()).add(itemOffset(auto)));
         if (mirror) {
            spot.x = -spot.x;
         }

         Vector3f anchor = fist(left);
         spot.sub(anchor).mul(itemScale(geo, definition, auto, holding)).add(anchor).mul(16.0F);
         new Quaternionf().rotationZYX(holder.zRot, holder.yRot, holder.xRot).transform(spot).add(holder.x, holder.y, holder.z);
         reach(helper, !left, spot, rest, auto.maxOffset(), helping);
      }

      return true;
   }

   public static void prune(Level level) {
      Iterator<Entry<Integer, ThirdPersonArms.RigPlay>> it = PLAYS.entrySet().iterator();

      while (it.hasNext()) {
         Entry<Integer, ThirdPersonArms.RigPlay> play = it.next();
         if (level.getEntity(play.getKey()) == null) {
            ItemAnimations.forgetRig(play.getValue().item, play.getValue().rig);
            it.remove();
         }
      }
   }

   public static void clear() {
      PLAYS.clear();
   }

   private static double now() {
      return Blaze3D.getTime() * 20.0;
   }

   private static void poseArm(
      ModelPart part,
      ModelPart body,
      boolean leftArm,
      GeoModel geo,
      Matrix4f frame,
      int proxy,
      boolean proxyLeft,
      boolean flip,
      boolean mirror,
      Matrix3f head,
      float maxOffset,
      float weight
   ) {
      Matrix3f rotation = new Matrix3f().set(frame.getNormalizedRotation(new Quaternionf()));
      if (mirror) {
         mirror(rotation);
      }

      rotation.m00 = -rotation.m00;
      rotation.m10 = -rotation.m10;
      rotation.m20 = -rotation.m20;
      rotation.m01 = -rotation.m01;
      rotation.m11 = -rotation.m11;
      rotation.m21 = -rotation.m21;
      Matrix3f target = new Matrix3f(head).mul(rotation);
      Matrix4f rest = armFrame(geo, null, proxy, proxyLeft, flip, new Matrix4f());
      Vector3f shift = frame.getTranslation(new Vector3f()).sub(rest.getTranslation(new Vector3f())).mul(16.0F);
      if (mirror) {
         shift.x = -shift.x;
      }

      shift.set(-shift.x, -shift.y, shift.z);
      head.transform(shift);
      if (shift.length() > maxOffset) {
         shift.normalize(maxOffset);
      }

      Quaternionf goal = new Quaternionf().setFromNormalized(target);
      if (weight < 1.0F) {
         Quaternionf from = new Quaternionf().rotationZYX(part.zRot, part.yRot, part.xRot);
         goal = from.slerp(goal, weight);
      }

      clearTorso(goal, body, leftArm, part.x + shift.x * weight, part.y + shift.y * weight, part.z + shift.z * weight);
      Vector3f euler = eulerZyx(new Matrix3f().set(goal));
      part.xRot = euler.x;
      part.yRot = euler.y;
      part.zRot = euler.z;
      part.x = part.x + shift.x * weight;
      part.y = part.y + shift.y * weight;
      part.z = part.z + shift.z * weight;
   }

   private static void reach(ModelPart part, boolean leftArm, Vector3f target, Vector3f rest, float maxOffset, float weight) {
      Quaternionf now = new Quaternionf().rotationZYX(part.zRot, part.yRot, part.xRot);
      Vector3f hand = now.transform(new Vector3f(leftArm ? 1.0F : -1.0F, 10.0F, 0.0F));
      Vector3f shoulder = new Vector3f(part.x, part.y, part.z);
      Vector3f want = new Vector3f(target).sub(shoulder);
      if (!(want.lengthSquared() < 1.0E-4F)) {
         Vector3f moved = new Vector3f(want).normalize(want.length() - hand.length()).add(shoulder).sub(rest);
         if (moved.length() > maxOffset) {
            moved.normalize(maxOffset);
         }

         shoulder.set(rest).add(moved);
         want.set(target).sub(shoulder);
         if (!(want.lengthSquared() < 1.0E-4F)) {
            Quaternionf aim = new Quaternionf().rotationTo(hand.normalize(), want.normalize()).mul(now);
            if (weight < 1.0F) {
               aim = new Quaternionf(now).slerp(aim, weight);
            }

            Vector3f euler = eulerZyx(new Matrix3f().set(aim));
            part.xRot = euler.x;
            part.yRot = euler.y;
            part.zRot = euler.z;
            part.x = Mth.lerp(weight, part.x, shoulder.x);
            part.y = Mth.lerp(weight, part.y, shoulder.y);
            part.z = Mth.lerp(weight, part.z, shoulder.z);
         }
      }
   }

   private static void clearTorso(Quaternionf rotation, ModelPart body, boolean leftArm, float x, float y, float z) {
      Quaternionf toBody = new Quaternionf().rotationZYX(body.zRot, body.yRot, body.xRot).conjugate();
      Vector3f shoulder = new Vector3f(x, y, z);
      Vector3f point = new Vector3f();
      Vector3f local = new Vector3f();

      for (int pass = 0; pass < 3; pass++) {
         float worst = 0.0F;
         Vector3f from = null;
         Vector3f to = null;

         for (float t = 2.0F; t <= 10.0F; t += 2.0F) {
            rotation.transform(point.set(leftArm ? 1.0F : -1.0F, t, 0.0F));
            toBody.transform(local.set(point).add(shoulder).sub(body.x, body.y, body.z));
            if (!(local.y <= 0.0F) && !(local.y >= 12.0F) && !(Math.abs(local.x) >= 5.5F)) {
               float depth = local.z + 3.5F;
               if (!(depth <= worst)) {
                  worst = depth;
                  from = new Vector3f(point);
                  to = toBody.transformInverse(new Vector3f(local.x, local.y, -3.5F)).add(body.x, body.y, body.z).sub(shoulder);
               }
            }
         }

         if (from == null) {
            return;
         }

         rotation.premul(new Quaternionf().rotationTo(from.normalize(), to.normalize()));
      }
   }

   public static BonePose unscaledArms(GeoModel geo, BonePose pose) {
      boolean[] chain = ARM_CHAINS.computeIfAbsent(geo, model -> {
         boolean[] bones = new boolean[model.boneCount()];

         for (String name : new String[]{"left_hand", "right_hand"}) {
            for (int i = model.boneIndex(name); i >= 0; i = model.bone(i).parent) {
               bones[i] = true;
            }
         }

         return bones;
      });
      return new ThirdPersonArms.ArmPose(pose, chain);
   }

   private static float gripWeight(GeoModel geo, BonePose pose, List<String> hidden, Matrix4f holding, boolean holdingLeft, Matrix4f free) {
      Vector3f a = holding.transformPosition(fist(holdingLeft), new Vector3f());
      Vector3f b = free.transformPosition(fist(!holdingLeft), new Vector3f());
      float fists = Mth.clamp((11.0F - a.distance(b) * 16.0F) / 4.0F, 0.0F, 1.0F);
      return fists >= 1.0F ? 1.0F : Math.max(fists, Mth.clamp((4.5F - itemDistance(geo, pose, hidden, b)) / 2.0F, 0.0F, 1.0F));
   }

   public static float itemDistance(GeoModel geo, BonePose pose, List<String> hidden, Vector3f point) {
      float[] best = new float[]{Float.MAX_VALUE};
      PoseStack stack = new PoseStack();

      for (int root : geo.roots()) {
         nearest(stack, geo, root, pose, hidden, point, best);
      }

      return best[0] * 16.0F;
   }

   private static void nearest(PoseStack stack, GeoModel geo, int index, BonePose pose, List<String> hidden, Vector3f point, float[] best) {
      GeoBone bone = geo.bone(index);
      if (!bone.name.equals("left_hand") && !bone.name.equals("right_hand") && !hidden.contains(bone.name)) {
         stack.pushPose();
         GeoMeshRenderer.prepMatrixForBone(stack, bone, pose);
         if (!bone.neverRender) {
            Vector3f local = new Vector3f();

            for (GeoCube cube : bone.cubes) {
               stack.pushPose();
               stack.translate(cube.pivotX / 16.0F, cube.pivotY / 16.0F, cube.pivotZ / 16.0F);
               stack.mulPose(Axis.ZP.rotation(cube.rotZ));
               stack.mulPose(Axis.YP.rotation(cube.rotY));
               stack.mulPose(Axis.XP.rotation(cube.rotX));
               stack.translate(-cube.pivotX / 16.0F, -cube.pivotY / 16.0F, -cube.pivotZ / 16.0F);
               Matrix4f matrix = new Matrix4f(stack.last().pose());
               stack.popPose();
               if (!(Math.abs(matrix.determinant()) < 1.0E-9F)) {
                  matrix.invert().transformPosition(point, local);
                  float[] box = new float[]{Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE};

                  for (GeoQuad quad : cube.quads) {
                     if (quad != null) {
                        for (int v = 0; v < 12; v++) {
                           box[v % 3] = Math.min(box[v % 3], quad.positions[v]);
                           box[3 + v % 3] = Math.max(box[3 + v % 3], quad.positions[v]);
                        }
                     }
                  }

                  float dx = Math.max(Math.max(box[0] - local.x, local.x - box[3]), 0.0F);
                  float dy = Math.max(Math.max(box[1] - local.y, local.y - box[4]), 0.0F);
                  float dz = Math.max(Math.max(box[2] - local.z, local.z - box[5]), 0.0F);
                  best[0] = Math.min(best[0], (float)Math.sqrt(dx * dx + dy * dy + dz * dz));
               }
            }
         }

         int i = 0;

         for (int n = bone.childCount(); i < n; i++) {
            nearest(stack, geo, bone.child(i), pose, hidden, point, best);
         }

         stack.popPose();
      }
   }

   public static float itemScale(GeoModel model, ItemDefinition definition, AutoThirdPerson auto, int proxy) {
      if (!auto.autoScale()) {
         return auto.itemScale() * auto.itemScaleFactor();
      }

      GeoBone bone = model.bone(proxy);
      float armLength = bone.cubes.length == 0 ? 12.0F : (float)bone.cubes[0].sizeY;
      float scale = armLength > 0.0F ? 12.0F / armLength : 1.0F;
      float length = restLength(model, definition) * scale;
      return (length > auto.maxItemLength() ? scale * auto.maxItemLength() / length : scale) * auto.itemScaleFactor();
   }

   public static Vector3f itemOffset(AutoThirdPerson auto) {
      float[] offset = auto.itemOffset();
      return new Vector3f(-offset[0], offset[1], offset[2]).div(16.0F);
   }

   public static Vector3f fist(boolean left) {
      return new Vector3f(left ? 1.0F : -1.0F, 10.0F, 0.0F).div(16.0F);
   }

   public static boolean flips(ItemDefinition definition) {
      return definition.hasCameraBone() && definition.flipArms();
   }

   public static Matrix4f armFrame(GeoModel geo, @Nullable BonePose pose, int proxy, boolean left, boolean flip, Matrix4f dest) {
      PoseStack stack = new PoseStack();
      chain(stack, geo, proxy, pose);
      GeoBone bone = geo.bone(proxy);
      float width = bone.cubes.length == 0 ? 4.0F : (float)bone.cubes[0].sizeX;
      float center = left ? -1.0F + width / 2.0F : 1.0F - width / 2.0F;
      stack.translate(-center / 16.0F, 0.078125F, 0.0F);
      stack.translate(bone.pivotX / 16.0F, (bone.pivotY + (flip ? 8.0F : 0.0F)) / 16.0F, bone.pivotZ / 16.0F);
      if (flip) {
         stack.mulPose(Axis.XP.rotation((float) Math.PI));
      }

      return dest.set(stack.last().pose());
   }

   private static void chain(PoseStack stack, GeoModel geo, int index, @Nullable BonePose pose) {
      GeoBone bone = geo.bone(index);
      if (bone.parent >= 0) {
         chain(stack, geo, bone.parent, pose);
      }

      GeoMeshRenderer.prepMatrixForBone(stack, bone, pose);
   }

   public static float restLength(GeoModel geo, ItemDefinition definition) {
      float[] bounds = BOUNDS.get(geo);
      if (bounds == null) {
         bounds = new float[]{Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE};
         List<String> hidden = definition.autoThirdPerson() == null ? List.of() : definition.autoThirdPerson().hiddenBones();
         PoseStack stack = new PoseStack();

         for (int root : geo.roots()) {
            measure(stack, geo, root, hidden, bounds);
         }

         BOUNDS.put(geo, bounds);
      }

      float length = Math.max(bounds[3] - bounds[0], Math.max(bounds[4] - bounds[1], bounds[5] - bounds[2]));
      return length > 0.0F ? length * 16.0F : 0.0F;
   }

   private static void measure(PoseStack stack, GeoModel geo, int index, List<String> hidden, float[] bounds) {
      GeoBone bone = geo.bone(index);
      if (!bone.name.equals("left_hand") && !bone.name.equals("right_hand") && !hidden.contains(bone.name)) {
         stack.pushPose();
         GeoMeshRenderer.prepMatrixForBone(stack, bone, (BonePose)null);
         if (!bone.neverRender) {
            for (GeoCube cube : bone.cubes) {
               stack.pushPose();
               stack.translate(cube.pivotX / 16.0F, cube.pivotY / 16.0F, cube.pivotZ / 16.0F);
               stack.mulPose(Axis.ZP.rotation(cube.rotZ));
               stack.mulPose(Axis.YP.rotation(cube.rotY));
               stack.mulPose(Axis.XP.rotation(cube.rotX));
               stack.translate(-cube.pivotX / 16.0F, -cube.pivotY / 16.0F, -cube.pivotZ / 16.0F);
               Matrix4f matrix = stack.last().pose();
               Vector4f point = new Vector4f();

               for (GeoQuad quad : cube.quads) {
                  if (quad != null) {
                     float[] p = quad.positions;

                     for (int v = 0; v < 4; v++) {
                        matrix.transform(p[v * 3], p[v * 3 + 1], p[v * 3 + 2], 1.0F, point);
                        bounds[0] = Math.min(bounds[0], point.x);
                        bounds[1] = Math.min(bounds[1], point.y);
                        bounds[2] = Math.min(bounds[2], point.z);
                        bounds[3] = Math.max(bounds[3], point.x);
                        bounds[4] = Math.max(bounds[4], point.y);
                        bounds[5] = Math.max(bounds[5], point.z);
                     }
                  }
               }

               stack.popPose();
            }
         }

         int i = 0;

         for (int n = bone.childCount(); i < n; i++) {
            measure(stack, geo, bone.child(i), hidden, bounds);
         }

         stack.popPose();
      }
   }

   public static void mirror(Matrix3f m) {
      m.m10 = -m.m10;
      m.m20 = -m.m20;
      m.m01 = -m.m01;
      m.m02 = -m.m02;
   }

   private static Vector3f eulerZyx(Matrix3f m) {
      float sy = Mth.clamp(-m.m02, -1.0F, 1.0F);
      float y = (float)Math.asin(sy);
      return Math.abs(m.m02) < 0.99999F
         ? new Vector3f((float)Math.atan2(m.m12, m.m22), y, (float)Math.atan2(m.m01, m.m00))
         : new Vector3f(0.0F, y, (float)Math.atan2(-m.m10, m.m11));
   }

   private record ArmPose(BonePose base, boolean[] chain) implements BonePose {
      @Override
      public float rotX(int bone) {
         return this.base.rotX(bone);
      }

      @Override
      public float rotY(int bone) {
         return this.base.rotY(bone);
      }

      @Override
      public float rotZ(int bone) {
         return this.base.rotZ(bone);
      }

      @Override
      public float posX(int bone) {
         return this.base.posX(bone);
      }

      @Override
      public float posY(int bone) {
         return this.base.posY(bone);
      }

      @Override
      public float posZ(int bone) {
         return this.base.posZ(bone);
      }

      @Override
      public float scaleX(int bone) {
         return this.chain[bone] ? 1.0F : this.base.scaleX(bone);
      }

      @Override
      public float scaleY(int bone) {
         return this.chain[bone] ? 1.0F : this.base.scaleY(bone);
      }

      @Override
      public float scaleZ(int bone) {
         return this.chain[bone] ? 1.0F : this.base.scaleZ(bone);
      }
   }

   private static final class RigPlay {
      final PackEngineItem item;
      final String rig;
      final ItemStack stack;
      final double started;
      double ending = Double.NaN;

      RigPlay(PackEngineItem item, String rig, ItemStack stack, double started) {
         this.item = item;
         this.rig = rig;
         this.stack = stack;
         this.started = started;
      }
   }
}
