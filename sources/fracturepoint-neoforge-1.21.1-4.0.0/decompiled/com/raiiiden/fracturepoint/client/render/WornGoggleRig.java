package com.raiiiden.fracturepoint.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.raiiiden.fracturepoint.pack.ArmorDefinition;
import com.raiiiden.fracturepoint.pack.GoggleDefinition;
import com.raiiiden.fracturepoint.pack.TubeGlow;
import com.raiiiden.packengine.client.armor.ArmorBonePose;
import com.raiiiden.packengine.client.geo.GeoAssets;
import com.raiiiden.packengine.client.geo.GeoMeshRenderer;
import com.raiiiden.packengine.common.item.PackEngineItem;
import com.raiiiden.packengine.engine.anim.AnimationClip;
import com.raiiiden.packengine.engine.anim.MutableBonePose;
import com.raiiiden.packengine.engine.geo.GeoBone;
import com.raiiiden.packengine.engine.geo.GeoModel;
import com.raiiiden.packengine.pack.definition.ItemDefinition;
import java.util.List;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public final class WornGoggleRig {
   private static final String GOGGLES = "nvg";
   private static final MutableBonePose POSE = new MutableBonePose();
   private static final double[] SAMPLE = new double[3];

   private WornGoggleRig() {
   }

   @Nullable
   public static ItemDefinition rig(GoggleDefinition goggles) {
      if (goggles.wornRig() != null && goggles.handItem() != null) {
         if (!(BuiltInRegistries.ITEM.get(goggles.handItem()) instanceof PackEngineItem hand)) {
            return null;
         } else {
            ItemDefinition definition = hand.getDefinition();
            return definition.cameraBone() != null && !definition.cameraBone().isBlank() ? definition : null;
         }
      } else {
         return null;
      }
   }

   public static List<float[]> draw(
      @Nullable LivingEntity entity,
      ItemStack helmet,
      GoggleDefinition goggles,
      ItemDefinition hand,
      ArmorDefinition.@Nullable Toggle toggle,
      ArmorBonePose head,
      @Nullable TubeGlow glow,
      int rgb,
      MultiBufferSource buffers,
      int light
   ) {
      GeoModel model = GeoAssets.model(hand.model());
      GeoBone camera = model == null ? null : model.bone(hand.cameraBone());
      int root = model == null ? -1 : model.boneIndex("nvg");
      if (camera != null && root >= 0 && hand.texture() != null) {
         POSE.reset(model, null);
         double[] tick = new double[1];
         AnimationClip clip = toggle == null ? null : WornGoggleFlip.current(entity, helmet, goggles, toggle, true, tick);
         if (clip != null) {
            for (int i = 0; i < model.boneCount(); i++) {
               GeoBone bone = model.bone(i);
               if (i != root && under(model, bone, root)) {
                  if (clip.sampleRotation(bone.name, tick[0], SAMPLE)) {
                     POSE.setRotation(i, bone.rotX + (float)SAMPLE[0], bone.rotY + (float)SAMPLE[1], bone.rotZ + (float)SAMPLE[2]);
                  }

                  if (clip.samplePosition(bone.name, tick[0], SAMPLE)) {
                     POSE.setPosition(i, (float)SAMPLE[0], (float)SAMPLE[1], (float)SAMPLE[2]);
                  }
               }
            }
         }

         GoggleDefinition.WornRig spec = goggles.wornRig();
         PoseStack stack = new PoseStack();
         stack.last().pose().set(head.pose());
         stack.last().normal().set(head.normal());
         stack.translate(-spec.eye()[0] / 16.0F, spec.eye()[1] / 16.0F, spec.eye()[2] / 16.0F);
         stack.scale(spec.scale(), spec.scale(), spec.scale());
         stack.translate(-camera.pivotX / 16.0F, -camera.pivotY / 16.0F, -camera.pivotZ / 16.0F);
         PoseStack[] at = new PoseStack[1];
         GeoMeshRenderer.render(
            model,
            POSE,
            stack,
            buffers.getBuffer(RenderType.armorCutoutNoCull(hand.texture())),
            light,
            OverlayTexture.NO_OVERLAY,
            1.0F,
            1.0F,
            1.0F,
            1.0F,
            (geo, bone, pose) -> {
               if (bone == root) {
                  PoseStack copy = new PoseStack();
                  copy.last().pose().set(pose.last().pose());
                  copy.last().normal().set(pose.last().normal());
                  at[0] = copy;
                  return 0;
               } else {
                  return under(geo, geo.bone(bone), root) ? 0 : 3;
               }
            }
         );
         if (glow != null && at[0] != null && spec.glow() != null && !WornGoggleFlip.swinging(entity)) {
            TubeGlow lens = new TubeGlow(glow.bone(), spec.glow().lenses(), spec.glow().size(), glow.color(), glow.intensity());
            return Attachments.drawGlowAt(at[0], model, root, POSE, lens, rgb, buffers);
         } else {
            return List.of();
         }
      } else {
         return List.of();
      }
   }

   private static boolean under(GeoModel model, GeoBone bone, int root) {
      GeoBone b = bone;

      while (b.index != root) {
         if (b.parent < 0) {
            return false;
         }

         b = model.bone(b.parent);
      }

      return true;
   }
}
