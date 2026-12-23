package com.raiiiden.fracturepoint.client.render;

import com.mojang.blaze3d.Blaze3D;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.raiiiden.fracturepoint.gear.Visor;
import com.raiiiden.fracturepoint.pack.ArmorDefinition;
import com.raiiiden.fracturepoint.pack.GoggleDefinition;
import com.raiiiden.packengine.client.armor.ArmorBonePose;
import com.raiiiden.packengine.client.geo.GeoAssets;
import com.raiiiden.packengine.common.item.PackEngineItem;
import com.raiiiden.packengine.engine.anim.AnimationClip;
import com.raiiiden.packengine.engine.anim.BonePose;
import com.raiiiden.packengine.engine.anim.MutableBonePose;
import com.raiiiden.packengine.engine.geo.GeoBone;
import com.raiiiden.packengine.engine.geo.GeoModel;
import com.raiiiden.packengine.pack.definition.ExtraAnimation;
import com.raiiiden.packengine.pack.definition.ItemDefinition;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public final class WornGoggleFlip {
   private static final Map<Integer, WornGoggleFlip.Flip> FLIPS = new HashMap<>();
   private static final MutableBonePose POSE = new MutableBonePose();
   private static final double[] SAMPLE = new double[3];

   private WornGoggleFlip() {
   }

   public static void start(int entityId, String clip) {
      FLIPS.put(entityId, new WornGoggleFlip.Flip(clip, now()));
   }

   @Nullable
   public static BonePose pose(@Nullable LivingEntity entity, ItemStack helmet, GoggleDefinition goggles, ArmorDefinition.Toggle toggle, GeoModel model) {
      double[] at = new double[1];
      AnimationClip clip = current(entity, helmet, goggles, toggle, false, at);
      if (clip == null) {
         return null;
      }

      double tick = at[0];
      boolean moved = false;
      POSE.reset(model, null);

      for (int i = 0; i < model.boneCount(); i++) {
         GeoBone bone = model.bone(i);
         if (clip.sampleRotation(bone.name, tick, SAMPLE)) {
            POSE.setRotation(i, bone.rotX + (float)SAMPLE[0], bone.rotY + (float)SAMPLE[1], bone.rotZ + (float)SAMPLE[2]);
            moved = true;
         }
      }

      return moved ? POSE : null;
   }

   @Nullable
   public static AnimationClip current(
      @Nullable LivingEntity entity, ItemStack helmet, GoggleDefinition goggles, ArmorDefinition.Toggle toggle, boolean firstPerson, double[] tick
   ) {
      WornGoggleFlip.Flip flip = entity == null ? null : FLIPS.get(entity.getId());
      AnimationClip clip = flip == null ? null : clip(goggles, flip.clip(), firstPerson);
      if (clip != null) {
         tick[0] = now() - flip.start();
         if (tick[0] < clip.length()) {
            return clip;
         }

         FLIPS.remove(entity.getId());
      }

      clip = clip(goggles, Visor.isOpen(helmet) ? toggle.handOpenAnimation() : toggle.handCloseAnimation(), firstPerson);
      if (clip != null) {
         tick[0] = clip.length();
      }

      return clip;
   }

   public static @Nullable ArmorBonePose socketAtRest(ArmorBonePose socket, @Nullable GeoModel helmet, Map<String, ArmorBonePose> poses) {
      GeoBone bone = socket.bone();
      if (helmet != null && bone.parent >= 0) {
         ArmorBonePose parent = poses.get(helmet.bone(bone.parent).name);
         if (parent == null) {
            return null;
         }

         PoseStack stack = new PoseStack();
         stack.last().pose().set(parent.pose());
         stack.last().normal().set(parent.normal());
         stack.translate(bone.pivotX / 16.0F, bone.pivotY / 16.0F, bone.pivotZ / 16.0F);
         if (bone.rotZ != 0.0F) {
            stack.mulPose(Axis.ZP.rotation(bone.rotZ));
         }

         if (bone.rotY != 0.0F) {
            stack.mulPose(Axis.YP.rotation(bone.rotY));
         }

         if (bone.rotX != 0.0F) {
            stack.mulPose(Axis.XP.rotation(bone.rotX));
         }

         stack.translate(-bone.pivotX / 16.0F, -bone.pivotY / 16.0F, -bone.pivotZ / 16.0F);
         return ArmorBonePose.capture(stack, bone);
      } else {
         return null;
      }
   }

   public static boolean swinging(@Nullable LivingEntity entity) {
      return entity != null && FLIPS.containsKey(entity.getId());
   }

   @Nullable
   private static AnimationClip clip(GoggleDefinition goggles, @Nullable String name, boolean firstPerson) {
      if (goggles.handItem() != null && name != null) {
         if (BuiltInRegistries.ITEM.get(goggles.handItem()) instanceof PackEngineItem hand) {
            ItemDefinition var7 = hand.getDefinition();
            ResourceLocation file = firstPerson ? var7.animation() : var7.thirdPersonAnimation();
            if (file == null) {
               return null;
            }

            ExtraAnimation extra = var7.extraAnimation(name);
            return (AnimationClip)GeoAssets.animations(file).get(extra != null ? extra.animation() : name);
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   private static double now() {
      return Blaze3D.getTime() * 20.0;
   }

   private record Flip(String clip, double start) {
   }
}
