package com.raiiiden.packengine.client.anim;

import com.mojang.blaze3d.Blaze3D;
import com.raiiiden.packengine.client.geo.GeoAssets;
import com.raiiiden.packengine.common.item.PackEngineItem;
import com.raiiiden.packengine.engine.anim.AnimController;
import com.raiiiden.packengine.engine.anim.AnimationClip;
import com.raiiiden.packengine.engine.anim.LoopType;
import com.raiiiden.packengine.pack.definition.ExtraAnimation;
import com.raiiiden.packengine.pack.definition.ItemDefinition;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public final class ThirdPersonAnimations {
   private static final double FADE = 3.0;
   private static final String[] BONES = new String[]{"head", "body", "right_arm", "left_arm", "right_leg", "left_leg"};
   private static final Map<ThirdPersonAnimations.Key, ThirdPersonAnimations.Pairing> PAIRED = new HashMap<>();
   private static final Map<Integer, ThirdPersonAnimations.Play> FORCED = new HashMap<>();
   private static final double[] SAMPLE = new double[3];

   private ThirdPersonAnimations() {
   }

   public static boolean play(int entityId, PackEngineItem item, String clipOrExtra) {
      ItemDefinition definition = item.getDefinition();
      if (definition.thirdPersonAnimation() != null && clipOrExtra != null) {
         ExtraAnimation extra = definition.extraAnimation(clipOrExtra);
         String clip = extra != null ? extra.animation() : clipOrExtra;
         double now = now();
         FORCED.put(entityId, new ThirdPersonAnimations.Play(definition.thirdPersonAnimation(), clip, definition.followHead(), now, now));
         return true;
      } else {
         return false;
      }
   }

   public static void stop(int entityId) {
      ThirdPersonAnimations.Play play = FORCED.get(entityId);
      if (play != null) {
         play.end(now());
      }
   }

   public static void apply(PlayerModel<?> model, LivingEntity entity) {
      double now = now();
      float headX = model.head.xRot;
      float headY = model.head.yRot;
      boolean posed = ThirdPersonArms.apply(model, entity, headX, headY);

      for (InteractionHand hand : new InteractionHand[]{InteractionHand.OFF_HAND, InteractionHand.MAIN_HAND}) {
         ItemStack stack = entity.getItemInHand(hand);
         if (stack.getItem() instanceof PackEngineItem item) {
            ItemDefinition definition = item.getDefinition();
            if (definition.thirdPersonAnimation() != null) {
               ThirdPersonAnimations.Pairing pairing = follow(entity.getId(), item, stack, definition, now);
               posed |= pose(model, pairing.fading, now, headX, headY);
               posed |= pose(model, pairing.play, now, headX, headY);
            }
         }
      }

      ThirdPersonAnimations.Play forced = FORCED.get(entity.getId());
      if (forced != null) {
         if (forced.over(now)) {
            FORCED.remove(entity.getId());
         } else {
            posed |= pose(model, forced, now, headX, headY);
         }
      }

      if (posed) {
         model.hat.copyFrom(model.head);
         model.jacket.copyFrom(model.body);
         model.leftSleeve.copyFrom(model.leftArm);
         model.rightSleeve.copyFrom(model.rightArm);
         model.leftPants.copyFrom(model.leftLeg);
         model.rightPants.copyFrom(model.rightLeg);
      }
   }

   private static ThirdPersonAnimations.Pairing follow(int entityId, PackEngineItem item, ItemStack stack, ItemDefinition definition, double now) {
      ThirdPersonAnimations.Pairing pairing = PAIRED.computeIfAbsent(new ThirdPersonAnimations.Key(entityId, item), key -> new ThirdPersonAnimations.Pairing());
      ItemAnimations.Entry entry = ItemAnimations.holder(item, entityId);
      entry.animate(stack);
      AnimController controller = entry.controller();
      String clip = controller.state() == AnimController.State.STOPPED ? null : controller.currentClipName();
      if (Objects.equals(clip, pairing.lastClip)) {
         return pairing;
      }

      pairing.lastClip = clip;
      if (pairing.fading != null) {
         pairing.fading.end(now);
      }

      pairing.fading = pairing.play;
      if (pairing.fading != null) {
         pairing.fading.end(now);
      }

      pairing.play = null;
      if (clip != null) {
         double lead = controller.state() == AnimController.State.TRANSITIONING ? controller.transitionLength() : 0.0;
         pairing.play = new ThirdPersonAnimations.Play(definition.thirdPersonAnimation(), clip, definition.followHead(), now, now + lead);
      }

      return pairing;
   }

   private static boolean pose(PlayerModel<?> model, @Nullable ThirdPersonAnimations.Play play, double now, float headX, float headY) {
      if (play != null && !play.over(now)) {
         AnimationClip clip = GeoAssets.animations(play.file).get(play.clip);
         if (clip == null) {
            return false;
         }

         double time = Math.max(0.0, now - play.start);
         double length = clip.length();
         LoopType loop = clip.loop();
         if (loop == LoopType.LOOP && length > 0.0) {
            time %= length;
         } else if (time >= length) {
            time = length;
            if (loop != LoopType.HOLD_ON_LAST_FRAME) {
               play.end(play.start + length);
            }
         }

         double fadeIn = Math.max(play.start - play.created, 3.0);
         double weight = Math.min(1.0, (now - play.created) / fadeIn);
         if (!Double.isNaN(play.endAt)) {
            weight *= 1.0 - Math.min(1.0, Math.max(0.0, (now - play.endAt) / 3.0));
         }

         if (weight <= 0.0) {
            return false;
         }

         boolean posed = false;

         for (String bone : BONES) {
            if (clip.sampleRotation(bone, time, SAMPLE)) {
               float x = (float)(-SAMPLE[0]);
               float y = (float)(-SAMPLE[1]);
               float z = (float)SAMPLE[2];
               if (play.followHead.contains(bone)) {
                  x += headX;
                  y += headY;
               }

               ModelPart part = part(model, bone);
               float w = (float)weight;
               part.xRot = part.xRot + (x - part.xRot) * w;
               part.yRot = part.yRot + (y - part.yRot) * w;
               part.zRot = part.zRot + (z - part.zRot) * w;
               posed = true;
            }
         }

         return posed;
      } else {
         return false;
      }
   }

   private static ModelPart part(PlayerModel<?> model, String bone) {
      return switch (bone) {
         case "head" -> model.head;
         case "body" -> model.body;
         case "right_arm" -> model.rightArm;
         case "left_arm" -> model.leftArm;
         case "right_leg" -> model.rightLeg;
         default -> model.leftLeg;
      };
   }

   private static double now() {
      return Blaze3D.getTime() * 20.0;
   }

   static void prune(ClientLevel level) {
      PAIRED.keySet().removeIf(key -> level.getEntity(key.entity()) == null);
      FORCED.keySet().removeIf(id -> level.getEntity(id) == null);
   }

   static void clear() {
      PAIRED.clear();
      FORCED.clear();
   }

   private record Key(int entity, PackEngineItem item) {
   }

   private static final class Pairing {
      String lastClip;
      ThirdPersonAnimations.Play play;
      ThirdPersonAnimations.Play fading;
   }

   private static final class Play {
      final ResourceLocation file;
      final String clip;
      final List<String> followHead;
      final double created;
      final double start;
      double endAt = Double.NaN;

      Play(ResourceLocation file, String clip, List<String> followHead, double created, double start) {
         this.file = file;
         this.clip = clip;
         this.followHead = followHead;
         this.created = created;
         this.start = start;
      }

      void end(double now) {
         if (Double.isNaN(this.endAt)) {
            this.endAt = now;
         }
      }

      boolean over(double now) {
         return !Double.isNaN(this.endAt) && now - this.endAt >= 3.0;
      }
   }
}
