package com.raiiiden.packengine.client.armor;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.raiiiden.packengine.api.PackEngineArmorClientApi;
import com.raiiiden.packengine.client.geo.GeoAssets;
import com.raiiiden.packengine.client.geo.GeoMeshRenderer;
import com.raiiiden.packengine.common.armor.PackEngineArmorItem;
import com.raiiiden.packengine.engine.anim.BonePose;
import com.raiiiden.packengine.engine.anim.MutableBonePose;
import com.raiiiden.packengine.engine.geo.GeoModel;
import com.raiiiden.packengine.pack.definition.ArmorDefinition;
import com.raiiiden.packengine.pack.definition.BakedIcon;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.PlayerSkin.Model;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public final class PackEngineArmorRenderer {
   public static final String[] ARMOR_BONES = new String[]{
      "armorHead", "armorBody", "armorRightArm", "armorLeftArm", "armorRightLeg", "armorLeftLeg", "armorRightBoot", "armorLeftBoot"
   };
   private static final int HEAD = 0;
   private static final int BODY = 1;
   private static final int RIGHT_ARM = 2;
   private static final int LEFT_ARM = 3;
   private static final int RIGHT_LEG = 4;
   private static final int LEFT_LEG = 5;
   private static final int RIGHT_BOOT = 6;
   private static final int LEFT_BOOT = 7;
   private static final float SLIM_ARM_SCALE = 0.75F;
   private static final float SLIM_ARM_SHIFT = 0.25F;
   private static final MutableBonePose POSE = new MutableBonePose();
   private static final int[] ARMOR_INDEX = new int[ARMOR_BONES.length];
   private static int[] flags = new int[64];
   private static int[] chain = new int[64];
   private static final int ELSEWHERE = 0;
   private static final int IN_HEAD = 1;
   private static final int ABOVE_HEAD = 2;
   private static final float BABY_HEAD_SCALE = 0.75F;
   private static final float BABY_HEAD_LIFT = 1.0F;
   private static final float BABY_BODY_SCALE = 0.5F;
   private static final float BABY_BODY_LIFT = 1.5F;
   @Nullable
   private static HumanoidModel<LivingEntity> restModel;

   private PackEngineArmorRenderer() {
   }

   public static void renderWorn(ItemStack stack, LivingEntity entity, ArmorDefinition.Part part, HumanoidModel<?> parent, PoseStack poseStack, int light) {
      MultiBufferSource buffers = ArmorLayerBuffers.current();
      renderWorn(stack, entity, part, parent, poseStack, buffers != null ? buffers : gameBuffers(entity), light);
   }

   public static void renderWorn(
      ItemStack stack, LivingEntity entity, ArmorDefinition.Part part, HumanoidModel<?> parent, PoseStack poseStack, MultiBufferSource buffers, int light
   ) {
      render(stack, entity, part, parent, poseStack, buffers, light, false);
   }

   private static MultiBufferSource gameBuffers(LivingEntity entity) {
      Minecraft mc = Minecraft.getInstance();
      boolean outlines = mc.levelRenderer.entityTarget() != null && !mc.gameRenderer.isPanoramicMode();
      return (MultiBufferSource)(outlines && mc.shouldEntityAppearGlowing(entity)
         ? mc.renderBuffers().outlineBufferSource()
         : mc.renderBuffers().bufferSource());
   }

   public static void render(
      ItemStack stack,
      @Nullable LivingEntity entity,
      ArmorDefinition.Part part,
      @Nullable HumanoidModel<?> parent,
      PoseStack poseStack,
      MultiBufferSource buffers,
      int light,
      boolean icon
   ) {
      if (stack.getItem() instanceof PackEngineArmorItem item) {
         ArmorDefinition definition = item.definition();
         GeoModel model = GeoAssets.model(definition.model());
         if (model != null) {
            BonePose animated = !icon && entity != null ? ArmorAnimations.animate(item, stack, entity, model) : null;
            MutableBonePose pose = POSE.reset(model, animated);
            HumanoidModel<?> body = !icon && parent != null ? parent : restModel();

            for (int i = 0; i < ARMOR_BONES.length; i++) {
               ARMOR_INDEX[i] = model.boneIndex(ARMOR_BONES[i]);
            }

            applyBaseTransformations(pose, body, !icon && isSlim(entity));
            int[] boneFlags = boneFlags(model, definition, stack, icon ? null : entity, part, icon);
            List<ArmorRenderHook> hooks = PackEngineArmorClientApi.renderHooks();
            Map<String, ArmorBonePose> captured = null;
            Set<String> capture = null;

            for (ArmorRenderHook hook : hooks) {
               Set<String> tracked = hook.trackedBones(definition);
               if (!tracked.isEmpty()) {
                  if (capture == null) {
                     capture = new HashSet<>();
                     captured = new HashMap<>();
                  }

                  capture.addAll(tracked);
               }
            }

            LivingEntity wearer = icon ? null : entity;
            ResourceLocation texture = definition.texture();

            for (int i = 0; i < hooks.size(); i++) {
               texture = hooks.get(i).texture(definition, stack, wearer, texture);
            }

            RenderType type = RenderType.armorCutoutNoCull(texture);
            VertexConsumer buffer = icon ? buffers.getBuffer(type) : ItemRenderer.getArmorFoilBuffer(buffers, type, stack.hasFoil());

            for (int i = 0; i < hooks.size(); i++) {
               buffer = hooks.get(i).buffer(definition, stack, wearer, buffer);
            }

            Set<String> captureBones = capture;
            Map<String, ArmorBonePose> into = captured;
            GeoMeshRenderer.BoneHook walk = (geo, bone, stackAtBone) -> {
               for (int i = 0; i < hooks.size(); i++) {
                  hooks.get(i).bone(definition, geo, bone, stackAtBone);
               }

               int flag = boneFlags[bone];
               if (captureBones != null && (flag & 1) == 0) {
                  String name = geo.bone(bone).name;
                  if (captureBones.contains(name)) {
                     into.put(name, ArmorBonePose.capture(stackAtBone, geo.bone(bone)));
                  }
               }

               return flag;
            };
            if (!icon && parent != null && parent.young && ARMOR_INDEX[0] >= 0) {
               int[] chain = headChain(model, ARMOR_INDEX[0]);
               poseStack.pushPose();
               poseStack.scale(0.75F, 0.75F, 0.75F);
               poseStack.translate(0.0F, 1.0F, 0.0F);
               drawMesh(model, pose, poseStack, buffer, light, (geo, bone, stackAtBone) -> {
                  return switch (chain[bone]) {
                     case 1 -> walk.bone(geo, bone, stackAtBone);
                     case 2 -> boneFlags[bone] | 1;
                     default -> 3;
                  };
               });
               poseStack.popPose();
               poseStack.pushPose();
               poseStack.scale(0.5F, 0.5F, 0.5F);
               poseStack.translate(0.0F, 1.5F, 0.0F);
               drawMesh(model, pose, poseStack, buffer, light, (geo, bone, stackAtBone) -> chain[bone] == 1 ? 3 : walk.bone(geo, bone, stackAtBone));
               poseStack.popPose();
            } else {
               drawMesh(model, pose, poseStack, buffer, light, walk);
            }

            if (captured != null && !captured.isEmpty()) {
               for (ArmorRenderHook hook : hooks) {
                  hook.afterRender(definition, stack, wearer, captured, buffers, light);
               }
            }
         }
      }
   }

   private static void drawMesh(GeoModel model, MutableBonePose pose, PoseStack poseStack, VertexConsumer buffer, int light, GeoMeshRenderer.BoneHook hook) {
      poseStack.pushPose();
      poseStack.translate(0.0F, 1.5F, 0.0F);
      poseStack.scale(-1.0F, -1.0F, 1.0F);
      GeoMeshRenderer.render(model, pose, poseStack, buffer, light, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F, hook);
      poseStack.popPose();
   }

   private static int[] headChain(GeoModel model, int head) {
      int count = model.boneCount();
      if (chain.length < count) {
         chain = new int[Math.max(count, chain.length * 2)];
      }

      int[] out = chain;

      for (int i = 0; i < count; i++) {
         int kind = 0;

         for (int b = i; b >= 0; b = model.bone(b).parent) {
            if (b == head) {
               kind = 1;
               break;
            }
         }

         out[i] = kind;
      }

      for (int b = model.bone(head).parent; b >= 0; b = model.bone(b).parent) {
         out[b] = 2;
      }

      return out;
   }

   public static boolean isSlim(@Nullable Entity entity) {
      return entity instanceof AbstractClientPlayer player && player.getSkin().model() == Model.SLIM;
   }

   public static HumanoidModel<LivingEntity> restModel() {
      if (restModel == null) {
         restModel = new HumanoidModel(Minecraft.getInstance().getEntityModels().bakeLayer(ModelLayers.PLAYER_INNER_ARMOR));
      }

      return restModel;
   }

   private static void applyBaseTransformations(MutableBonePose pose, HumanoidModel<?> body, boolean slim) {
      copyPart(pose, ARMOR_INDEX[0], body.head, 0.0F, 0.0F);
      copyPart(pose, ARMOR_INDEX[1], body.body, 0.0F, 0.0F);
      copyPart(pose, ARMOR_INDEX[2], body.rightArm, 5.0F, 2.0F);
      copyPart(pose, ARMOR_INDEX[3], body.leftArm, -5.0F, 2.0F);
      copyPart(pose, ARMOR_INDEX[4], body.rightLeg, 2.0F, 12.0F);
      copyPart(pose, ARMOR_INDEX[5], body.leftLeg, -2.0F, 12.0F);
      copyPart(pose, ARMOR_INDEX[6], body.rightLeg, 2.0F, 12.0F);
      copyPart(pose, ARMOR_INDEX[7], body.leftLeg, -2.0F, 12.0F);
      fitArm(pose, ARMOR_INDEX[2], slim, 0.25F);
      fitArm(pose, ARMOR_INDEX[3], slim, -0.25F);
   }

   private static void copyPart(MutableBonePose pose, int bone, ModelPart part, float offsetX, float offsetY) {
      if (bone >= 0) {
         pose.setRotation(bone, -part.xRot, -part.yRot, part.zRot);
         pose.setPosition(bone, part.x + offsetX, offsetY - part.y, part.z);
         pose.setScale(bone, pose.scaleX(bone) * part.xScale, pose.scaleY(bone) * part.yScale, pose.scaleZ(bone) * part.zScale);
      }
   }

   private static void fitArm(MutableBonePose pose, int bone, boolean slim, float shift) {
      if (bone >= 0 && slim) {
         pose.setScale(bone, pose.scaleX(bone) * 0.75F, pose.scaleY(bone), pose.scaleZ(bone));
         pose.setPosition(bone, pose.posX(bone) + shift, pose.posY(bone), pose.posZ(bone));
      }
   }

   private static int[] boneFlags(
      GeoModel model, ArmorDefinition definition, ItemStack stack, @Nullable LivingEntity entity, ArmorDefinition.Part part, boolean icon
   ) {
      int count = model.boneCount();
      if (flags.length < count) {
         flags = new int[Math.max(count, flags.length * 2)];
      }

      int[] out = flags;

      for (int i = 0; i < count; i++) {
         out[i] = model.bone(i).neverRender ? 1 : 0;
      }

      for (int index : ARMOR_INDEX) {
         if (index >= 0) {
            out[index] = 3;
         }
      }

      if (!icon && part == ArmorDefinition.Part.BODY) {
         for (int i = 1; i < ARMOR_INDEX.length; i++) {
            show(out, ARMOR_INDEX[i]);
         }
      } else {
         EquipmentSlot slot = part.slot;
         switch (slot) {
            case HEAD:
               show(out, ARMOR_INDEX[0]);
               break;
            case CHEST:
               show(out, ARMOR_INDEX[1]);
               show(out, ARMOR_INDEX[2]);
               show(out, ARMOR_INDEX[3]);
               break;
            case LEGS:
               show(out, ARMOR_INDEX[4]);
               show(out, ARMOR_INDEX[5]);
               break;
            case FEET:
               show(out, ARMOR_INDEX[6]);
               show(out, ARMOR_INDEX[7]);
         }
      }

      for (String name : definition.hiddenBones()) {
         int index = model.boneIndex(name);
         if (index >= 0) {
            out[index] = 3;
         }
      }

      for (ArmorRenderHook hook : PackEngineArmorClientApi.renderHooks()) {
         for (String name : hook.trackedBones(definition)) {
            int index = model.boneIndex(name);
            if (index >= 0) {
               Boolean hidden = hook.hidden(definition, stack, entity, name);
               if (hidden != null) {
                  out[index] = hidden ? 3 : 0;
               }
            }
         }
      }

      if (icon) {
         BakedIcon baked = definition.bakedIcon();
         if (baked.hideArms()) {
            hide(out, ARMOR_INDEX[2]);
            hide(out, ARMOR_INDEX[3]);
         }

         for (String name : baked.hiddenBones()) {
            hide(out, model.boneIndex(name));
         }
      }

      return out;
   }

   private static void hide(int[] flags, int index) {
      if (index >= 0) {
         flags[index] = 3;
      }
   }

   private static void show(int[] flags, int index) {
      if (index >= 0) {
         flags[index] = 0;
      }
   }
}
