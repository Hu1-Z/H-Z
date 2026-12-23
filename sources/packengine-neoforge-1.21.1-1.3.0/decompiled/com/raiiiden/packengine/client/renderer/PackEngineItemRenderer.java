package com.raiiiden.packengine.client.renderer;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.raiiiden.packengine.client.CameraAnimationState;
import com.raiiiden.packengine.client.anim.ItemAnimations;
import com.raiiiden.packengine.client.anim.ThirdPersonArms;
import com.raiiiden.packengine.client.geo.GeoAssets;
import com.raiiiden.packengine.client.geo.GeoMeshRenderer;
import com.raiiiden.packengine.common.item.PackEngineItem;
import com.raiiiden.packengine.engine.anim.AnimInstance;
import com.raiiiden.packengine.engine.anim.BonePose;
import com.raiiiden.packengine.engine.geo.GeoBone;
import com.raiiiden.packengine.engine.geo.GeoModel;
import com.raiiiden.packengine.pack.definition.AutoThirdPerson;
import com.raiiiden.packengine.pack.definition.BakedIcon;
import com.raiiiden.packengine.pack.definition.ItemDefinition;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.SequencedMap;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.PlayerSkin.Model;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor.ARGB32;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class PackEngineItemRenderer {
   public static final String LEFT_BONE = "left_hand";
   public static final String RIGHT_BONE = "right_hand";
   private static final float BEDROCK_TO_BLOCKS = 0.0625F;
   private static final Map<PackEngineItem, PackEngineItemRenderer> RENDERERS = new IdentityHashMap<>();
   private static final ByteBufferBuilder ARM_MEMORY = new ByteBufferBuilder(786432);
   private static final ByteBufferBuilder SLEEVE_MEMORY = new ByteBufferBuilder(786432);
   private static final ByteBufferBuilder SPARE_MEMORY = new ByteBufferBuilder(786432);
   private final PackEngineItem item;
   private final Set<String> hiddenBones = new HashSet<>();
   private final GeoMeshRenderer.BoneHook hook = this::onBone;
   private ItemDisplayContext transformType;
   private MultiBufferSource currentBuffer;
   private RenderType renderType;
   private AnimInstance anim;
   private int packedLight;
   @Nullable
   private AutoThirdPerson handAuto;

   private PackEngineItemRenderer(PackEngineItem item) {
      this.item = item;
   }

   public static PackEngineItemRenderer of(PackEngineItem item) {
      return RENDERERS.computeIfAbsent(item, PackEngineItemRenderer::new);
   }

   public PackEngineItem item() {
      return this.item;
   }

   public void renderByItem(ItemStack stack, ItemDisplayContext ctx, PoseStack pose, MultiBufferSource buf, int light, int overlay) {
      ItemDefinition definition = this.item.getDefinition();
      GeoModel model = GeoAssets.model(definition.model());
      if (model != null) {
         this.transformType = ctx;
         if (ctx.firstPerson()) {
            if (definition.hasFirstPersonOffset()) {
               float[] off = definition.firstPersonOffset();
               pose.translate(off[0] * 0.0625F, off[1] * 0.0625F, off[2] * 0.0625F);
            }

            if (definition.hasCameraBone()) {
               GeoBone bone = model.bone(definition.cameraBone());
               if (bone != null) {
                  pose.translate(-bone.pivotX * 0.0625F, -bone.pivotY * 0.0625F, -bone.pivotZ * 0.0625F);
                  pose.translate(-0.56F, 0.52F, 0.66F);
               }
            }
         }

         AutoThirdPerson auto = definition.autoThirdPerson();
         boolean inHand = ctx == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND || ctx == ItemDisplayContext.THIRD_PERSON_LEFT_HAND;
         if (auto != null && inHand) {
            int proxy = model.boneIndex(auto.leftHand() ? "left_hand" : "right_hand");
            if (proxy >= 0) {
               this.renderInHand(stack, model, definition, auto, proxy, ctx == ItemDisplayContext.THIRD_PERSON_LEFT_HAND, pose, buf, light);
               return;
            }
         }

         RenderType type = RenderType.entityTranslucent(definition.texture());
         if (ctx == ItemDisplayContext.GUI) {
            this.renderInGui(stack, model, type, pose, buf, light);
         } else {
            VertexConsumer buffer = ItemRenderer.getFoilBufferDirect(buf, type, false, stack.hasFoil());
            this.defaultRender(stack, model, type, pose, buf, buffer, light);
         }
      }
   }

   private void renderInGui(ItemStack stack, GeoModel model, RenderType type, PoseStack pose, MultiBufferSource buf, int light) {
      Lighting.setupForFlatItems();
      BufferSource source = buf instanceof BufferSource bufferSource ? bufferSource : Minecraft.getInstance().renderBuffers().bufferSource();
      VertexConsumer buffer = ItemRenderer.getFoilBufferDirect(source, type, true, stack.hasFoil());
      pose.pushPose();
      this.defaultRender(stack, model, type, pose, source, buffer, light);
      source.endBatch();
      RenderSystem.enableDepthTest();
      Lighting.setupFor3DItems();
      pose.popPose();
   }

   private void defaultRender(ItemStack stack, GeoModel model, RenderType type, PoseStack pose, MultiBufferSource buf, VertexConsumer buffer, int light) {
      pose.pushPose();
      pose.translate(0.5F, 0.51F, 0.5F);
      if (this.transformType != null && this.transformType.firstPerson()) {
         FirstPersonCamera.capture(pose.last().pose());
      }

      this.currentBuffer = buf;
      this.renderType = type;
      this.packedLight = light;
      this.anim = ItemAnimations.forRender(this.item, stack).animate(stack);
      GeoMeshRenderer.render(model, this.anim, pose, buffer, light, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F, this.hook);
      this.currentBuffer = null;
      this.anim = null;
      pose.popPose();
   }

   private void renderInHand(
      ItemStack stack,
      GeoModel model,
      ItemDefinition definition,
      AutoThirdPerson auto,
      int proxy,
      boolean left,
      PoseStack pose,
      MultiBufferSource buf,
      int light
   ) {
      RenderType type = RenderType.entityTranslucent(definition.texture());
      VertexConsumer buffer = ItemRenderer.getFoilBufferDirect(buf, type, false, stack.hasFoil());
      AnimInstance animation = ItemAnimations.forRender(this.item, stack).animate(stack);
      BonePose shown = ThirdPersonArms.unscaledArms(model, animation);
      Matrix4f grip = ThirdPersonArms.armFrame(model, shown, proxy, auto.leftHand(), ThirdPersonArms.flips(definition), new Matrix4f());
      float scale = ThirdPersonArms.itemScale(model, definition, auto, proxy);
      Vector3f fist = ThirdPersonArms.fist(left);
      Matrix4f place = new Matrix4f()
         .translate(0.5F, 0.5F, 0.5F)
         .translate(left ? 0.0625F : -0.0625F, -0.125F, 0.625F)
         .rotateY((float) -Math.PI)
         .rotateX((float) (Math.PI / 2))
         .translate(fist)
         .scale(scale)
         .translate(-fist.x, -fist.y, -fist.z)
         .scale(left != auto.leftHand() ? -1.0F : 1.0F, 1.0F, 1.0F)
         .mul(grip.invert())
         .translate(ThirdPersonArms.itemOffset(auto));
      pose.pushPose();
      Pose last = pose.last();
      last.pose().mul(place);
      Matrix3f turn = new Matrix3f().set(place);
      last.normal().mul(turn.scale(1.0F / (float)Math.cbrt(Math.abs(turn.determinant()))));
      this.handAuto = auto;
      this.currentBuffer = buf;
      this.renderType = type;
      this.packedLight = light;
      this.anim = animation;
      GeoMeshRenderer.render(model, shown, pose, buffer, light, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F, this.hook);
      this.handAuto = null;
      this.currentBuffer = null;
      this.anim = null;
      pose.popPose();
   }

   public void renderIcon(PoseStack pose, MultiBufferSource buf) {
      ItemDefinition definition = this.item.getDefinition();
      BakedIcon baked = definition.bakedIcon();
      GeoModel model = GeoAssets.model(definition.model());
      if (model != null && baked != null) {
         VertexConsumer buffer = buf.getBuffer(RenderType.entityTranslucent(definition.texture()));
         GeoMeshRenderer.render(model, (BonePose)null, pose, buffer, 15728880, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F, (geo, index, stack) -> {
            GeoBone bone = geo.bone(index);
            String name = bone.name;
            if (!name.equals("left_hand") && !name.equals("right_hand") && !baked.hiddenBones().contains(name)) {
               return bone.neverRender ? 1 : 0;
            } else {
               return 3;
            }
         });
      }
   }

   private int onBone(GeoModel model, int index, PoseStack pose) {
      GeoBone bone = model.bone(index);
      String name = bone.name;
      boolean isArmProxy = name.equals("left_hand") || name.equals("right_hand");
      boolean firstPerson = this.transformType != null && this.transformType.firstPerson();
      ItemDefinition definition = this.item.getDefinition();
      if (firstPerson && this.anim != null && definition.hasCameraBone() && name.equals(definition.cameraBone())) {
         CameraAnimationState.update(this.anim.animRotX(index), this.anim.animRotY(index), this.anim.animRotZ(index));
      }

      if (firstPerson && isArmProxy) {
         this.renderArmAtBone(name, bone, pose);
      }

      if (this.handAuto != null) {
         if (this.handAuto.hiddenBones().contains(name)) {
            return 3;
         }

         if (name.equals(definition.cameraBone()) && !isArmProxy) {
            return 1;
         }
      }

      return !isArmProxy && !this.hiddenBones.contains(name) ? 0 : 3;
   }

   private void renderArmAtBone(String boneName, GeoBone bone, PoseStack stack) {
      Minecraft mc = Minecraft.getInstance();
      AbstractClientPlayer player = mc.player;
      if (player != null) {
         float alpha = player.isInvisible() ? 0.15F : 1.0F;
         stack.pushPose();
         boolean left = boneName.equals("left_hand");
         ResourceLocation skin = player.getSkin().texture();
         boolean hideSleeve = this.item.getDefinition().hideSecondSkinLayer()
            || !player.isModelPartShown(left ? PlayerModelPart.LEFT_SLEEVE : PlayerModelPart.RIGHT_SLEEVE);
         RenderType armType = RenderType.entitySolid(skin);
         RenderType sleeveType = RenderType.entityTranslucent(skin);
         SequencedMap<RenderType, ByteBufferBuilder> fixed = new LinkedHashMap<>();
         fixed.put(armType, ARM_MEMORY);
         fixed.put(sleeveType, SLEEVE_MEMORY);
         BufferSource armSource = MultiBufferSource.immediateWithBuffers(fixed, SPARE_MEMORY);
         VertexConsumer armVC = armSource.getBuffer(armType);
         VertexConsumer sleeveVC = hideSleeve ? null : armSource.getBuffer(sleeveType);
         float authoredWidth = readCubeWidthX(bone);
         boolean isSlim = player.getSkin().model() == Model.SLIM;
         float nativeWidth = isSlim ? 3.0F : 4.0F;
         float stretchX = authoredWidth / nativeWidth;
         stack.translate(bone.pivotX * 0.0625F, bone.pivotY * 0.0625F, bone.pivotZ * 0.0625F);
         stack.scale(stretchX, 1.0F, 1.0F);
         stack.translate(-bone.pivotX * 0.0625F, -bone.pivotY * 0.0625F, -bone.pivotZ * 0.0625F);
         float armCubeCenterLocalX = left ? -1.0F + nativeWidth / 2.0F : 1.0F - nativeWidth / 2.0F;
         stack.translate(-armCubeCenterLocalX * 0.0625F, 0.078125F, 0.0F);
         ModelPart root = PackEngineItemRenderer.ArmMesh.root(isSlim);
         ModelPart arm = root.getChild(left ? "left_arm" : "right_arm");
         ModelPart sleeve = root.getChild(left ? "left_sleeve" : "right_sleeve");
         setupModelFromBone(arm, bone);
         setupModelFromBone(sleeve, bone);
         if (this.item.getDefinition().hasCameraBone() && this.item.getDefinition().flipArms()) {
            arm.xRot = (float) Math.PI;
            sleeve.xRot = (float) Math.PI;
            arm.setPos(arm.x, arm.y + 8.0F, arm.z);
            sleeve.setPos(sleeve.x, sleeve.y + 8.0F, sleeve.z);
         }

         int armColor = ARGB32.colorFromFloat(alpha, 1.0F, 1.0F, 1.0F);
         arm.render(stack, armVC, this.packedLight, OverlayTexture.NO_OVERLAY, armColor);
         if (!hideSleeve) {
            sleeve.render(stack, sleeveVC, this.packedLight, OverlayTexture.NO_OVERLAY, armColor);
         }

         armSource.endBatch();
         stack.popPose();
      }
   }

   public static void renderPartOverBone(ModelPart part, GeoBone bone, PoseStack stack, VertexConsumer vc, int light, int overlay, float alpha) {
      renderPartOverBone(part, bone, stack, vc, light, overlay, 1.0F, 1.0F, 1.0F, alpha);
   }

   public static void renderPartOverBone(
      ModelPart part, GeoBone bone, PoseStack stack, VertexConsumer vc, int light, int overlay, float r, float g, float b, float a
   ) {
      setupModelFromBone(part, bone);
      part.render(stack, vc, light, overlay, ARGB32.colorFromFloat(a, r, g, b));
   }

   private static float readCubeWidthX(GeoBone bone) {
      return bone.cubes.length == 0 ? 4.0F : (float)bone.cubes[0].sizeX;
   }

   public static void setupModelFromBone(ModelPart part, GeoBone bone) {
      part.setPos(bone.pivotX, bone.pivotY, bone.pivotZ);
      part.xRot = 0.0F;
      part.yRot = 0.0F;
      part.zRot = 0.0F;
   }

   public void hideBone(String name) {
      this.hiddenBones.add(name);
   }

   public void showBone(String name) {
      this.hiddenBones.remove(name);
   }

   @Nullable
   public AnimInstance currentPose() {
      return this.anim;
   }

   private static final class ArmMesh {
      private static ModelPart wide;
      private static ModelPart slim;

      static ModelPart root(boolean isSlim) {
         if (isSlim) {
            if (slim == null) {
               slim = build(3.0F, -2.0F);
            }

            return slim;
         } else {
            if (wide == null) {
               wide = build(4.0F, -3.0F);
            }

            return wide;
         }
      }

      private static ModelPart build(float width, float rightX) {
         MeshDefinition mesh = new MeshDefinition();
         PartDefinition root = mesh.getRoot();
         CubeDeformation none = CubeDeformation.NONE;
         CubeDeformation sleeve = none.extend(0.25F);
         root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(32, 48).addBox(-1.0F, -2.0F, -2.0F, width, 12.0F, 4.0F, none), PartPose.ZERO);
         root.addOrReplaceChild("left_sleeve", CubeListBuilder.create().texOffs(48, 48).addBox(-1.0F, -2.0F, -2.0F, width, 12.0F, 4.0F, sleeve), PartPose.ZERO);
         root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(40, 16).addBox(rightX, -2.0F, -2.0F, width, 12.0F, 4.0F, none), PartPose.ZERO);
         root.addOrReplaceChild(
            "right_sleeve", CubeListBuilder.create().texOffs(40, 32).addBox(rightX, -2.0F, -2.0F, width, 12.0F, 4.0F, sleeve), PartPose.ZERO
         );
         return LayerDefinition.create(mesh, 64, 64).bakeRoot();
      }
   }
}
