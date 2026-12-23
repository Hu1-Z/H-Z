package com.railwayteam.railways.content.conductor;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.railwayteam.railways.Railways;
import com.railwayteam.railways.registry.CRBlockPartials;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import java.util.HashMap;
import java.util.Map;
import net.createmod.catnip.data.Pair;
import net.createmod.catnip.render.CachedBuffers;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HeadedModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

public class ConductorCapModel<T extends LivingEntity> extends Model implements HeadedModel {
   public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Railways.asResource("conductor_cap"), "main");
   private final ModelPart cap;
   @Nullable
   private final PartialModel override;
   private final boolean doNotTilt;
   private static ConductorCapModel<?> defaultModel = null;
   private static final Map<Pair<String, Boolean>, ConductorCapModel<?>> customModels = new HashMap<>();

   public ConductorCapModel(ModelPart root, @Nullable PartialModel override, boolean doNotTilt) {
      super(override == null ? RenderType::armorCutoutNoCull : rl -> RenderType.cutout());
      this.cap = root.getChild("cap");
      this.override = override;
      this.doNotTilt = doNotTilt;
   }

   public static void clearModelCache() {
      defaultModel = null;
      customModels.clear();
   }

   public static ConductorCapModel<?> of(ItemStack stack, HumanoidModel<?> base, LivingEntity entity) {
      if (defaultModel == null) {
         EntityModelSet set = Minecraft.getInstance().getEntityModels();
         ModelPart root = set.bakeLayer(LAYER_LOCATION);
         CRBlockPartials.CUSTOM_CONDUCTOR_CAPS.forEach((namex, partial) -> {
            String normalizedName = CRBlockPartials.normalizeCustomCapName(namex);
            ConductorCapModel<?> modelx = new ConductorCapModel(root, partial, CRBlockPartials.shouldPreventTiltingCap(namex));
            customModels.put(Pair.of(normalizedName, false), modelx);
            customModels.put(Pair.of(normalizedName, true), modelx);
         });
         CRBlockPartials.CUSTOM_CONDUCTOR_ONLY_CAPS.forEach((namex, partial) -> {
            String normalizedName = CRBlockPartials.normalizeCustomCapName(namex);
            ConductorCapModel<?> modelx = new ConductorCapModel(root, partial, CRBlockPartials.shouldPreventTiltingCap(namex));
            Pair<String, Boolean> key = Pair.of(normalizedName, true);
            customModels.put(key, modelx);
         });
         defaultModel = new ConductorCapModel(root, null, false);
      }

      String name = CRBlockPartials.normalizeCustomCapName(stack.getHoverName().getString());
      ConductorCapModel<?> model = customModels.getOrDefault(Pair.of(name, entity instanceof ConductorEntity), defaultModel);
      model.setProperties(base);
      return model;
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition meshdefinition = new MeshDefinition();
      PartDefinition partdefinition = meshdefinition.getRoot();
      PartDefinition hat = partdefinition.addOrReplaceChild(
         "cap",
         CubeListBuilder.create().texOffs(0, 0).addBox(-4.5F, -9.0F, -4.0F, 9.0F, 3.0F, 9.0F, new CubeDeformation(0.0F)),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      hat.addOrReplaceChild(
         "brim",
         CubeListBuilder.create().texOffs(6, 12).addBox(-4.5F, 3.8F, -3.0F, 9.0F, 0.02F, 3.0F, new CubeDeformation(0.0F)),
         PartPose.offsetAndRotation(0.0F, -10.0F, -4.0F, 0.2618F, 0.0F, 0.0F)
      );
      return LayerDefinition.create(meshdefinition, 64, 64);
   }

   public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int color) {
      float a = (color >> 24 & 0xFF) / 255.0F;
      float r = (color >> 16 & 0xFF) / 255.0F;
      float g = (color >> 8 & 0xFF) / 255.0F;
      float b = (color & 0xFF) / 255.0F;
      this.renderToBufferRGBA(poseStack, vertexConsumer, packedLight, packedOverlay, r, g, b, a);
   }

   private void renderToBufferRGBA(
      PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha
   ) {
      if (this.override != null) {
         poseStack.pushPose();
         this.cap.translateAndRotate(poseStack);
         poseStack.translate(0.0, -0.25, 0.0);
         poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
         poseStack.scale(0.625F, -0.625F, -0.625F);
         this.override.get().getTransforms().head.apply(false, poseStack);
         poseStack.translate(-0.5, -0.5, -0.5);
         CachedBuffers.partial(this.override, Blocks.AIR.defaultBlockState())
            .light(packedLight)
            .overlay(packedOverlay)
            .renderInto(poseStack, Minecraft.getInstance().renderBuffers().bufferSource().getBuffer(RenderType.translucent()));
         poseStack.popPose();
      } else {
         int ri = (int)(red * 255.0F) & 0xFF;
         int gi = (int)(green * 255.0F) & 0xFF;
         int bi = (int)(blue * 255.0F) & 0xFF;
         int ai = (int)(alpha * 255.0F) & 0xFF;
         int argb = ai << 24 | ri << 16 | gi << 8 | bi;
         this.cap.render(poseStack, vertexConsumer, packedLight, packedOverlay, argb);
      }
   }

   public ModelPart getHead() {
      return this.cap;
   }

   public void setProperties(HumanoidModel<?> base) {
      this.cap.copyFrom(this.doNotTilt ? base.head : base.hat);
      if (base instanceof PlayerModel && this.override == null) {
         float s = 0.0625F;
         this.cap.offsetScale(new Vector3f(s, s, s));
         this.cap.offsetPos(new Vector3f(0.0F, 0.0F, -0.625F));
      }
   }
}
