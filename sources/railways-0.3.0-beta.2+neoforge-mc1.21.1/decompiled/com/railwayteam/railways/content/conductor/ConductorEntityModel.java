package com.railwayteam.railways.content.conductor;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.railwayteam.railways.Railways;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import org.jetbrains.annotations.NotNull;

public class ConductorEntityModel<T extends ConductorEntity> extends HumanoidModel<T> {
   public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Railways.asResource("conductor"), "main");

   public ConductorEntityModel(ModelPart root) {
      super(root);
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition meshdefinition = new MeshDefinition();
      PartDefinition partdefinition = meshdefinition.getRoot();
      PartDefinition hat = partdefinition.addOrReplaceChild(
         "hat",
         CubeListBuilder.create().texOffs(0, 48).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.5F)),
         PartPose.offsetAndRotation(0.0F, 10.0F, 0.0F, 0.1745F, 0.0F, 0.0F)
      );
      PartDefinition head = partdefinition.addOrReplaceChild(
         "head",
         CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.0F)),
         PartPose.offset(0.0F, 10.0F, 0.0F)
      );
      PartDefinition left_arm = partdefinition.addOrReplaceChild(
         "left_arm",
         CubeListBuilder.create().texOffs(50, 0).addBox(0.0F, -2.0F, -2.0F, 3.0F, 9.0F, 4.0F, new CubeDeformation(0.0F)),
         PartPose.offset(4.0F, 12.0F, 0.0F)
      );
      PartDefinition right_arm = partdefinition.addOrReplaceChild(
         "right_arm",
         CubeListBuilder.create().texOffs(34, 0).addBox(-3.0F, -2.0F, -2.0F, 3.0F, 9.0F, 4.0F, new CubeDeformation(0.0F)),
         PartPose.offset(-4.0F, 12.0F, 0.0F)
      );
      PartDefinition body = partdefinition.addOrReplaceChild(
         "body",
         CubeListBuilder.create()
            .texOffs(0, 17)
            .addBox(-4.0F, -9.0F, -3.0F, 8.0F, 5.0F, 6.0F, new CubeDeformation(0.0F))
            .texOffs(0, 29)
            .addBox(-3.0F, -4.0F, -2.0F, 6.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)),
         PartPose.offset(0.0F, 19.0F, 0.0F)
      );
      PartDefinition right_leg = partdefinition.addOrReplaceChild(
         "right_leg",
         CubeListBuilder.create().texOffs(34, 15).addBox(-1.5F, 0.0F, -2.0F, 3.0F, 5.0F, 4.0F, new CubeDeformation(0.0F)),
         PartPose.offset(1.5F, 19.0F, 0.0F)
      );
      PartDefinition left_leg = partdefinition.addOrReplaceChild(
         "left_leg",
         CubeListBuilder.create().texOffs(50, 15).addBox(-1.5F, 0.0F, -2.0F, 3.0F, 5.0F, 4.0F, new CubeDeformation(0.0F)),
         PartPose.offset(-1.5F, 19.0F, 0.0F)
      );
      return LayerDefinition.create(meshdefinition, 64, 64);
   }

   private float quadraticArmUpdate(float limbSwing) {
      return limbSwing;
   }

   public void setupAnim(@NotNull T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
      boolean fallFlying = entity.visualBaseEntity != null && entity.visualBaseEntity.getFallFlyingTicks() > 4;
      boolean visuallySwimming = entity.visualBaseEntity != null && entity.visualBaseEntity.isVisuallySwimming();
      float swimAmount = entity.visualBaseModel != null ? entity.visualBaseModel.swimAmount : this.swimAmount;
      this.head.xRot = fallFlying
         ? (float) (-Math.PI / 4)
         : (
            swimAmount > 0.0F
               ? (
                  visuallySwimming
                     ? this.rotlerpRad(swimAmount, this.head.xRot, (float) (-Math.PI / 4))
                     : this.rotlerpRad(swimAmount, this.head.xRot, headPitch * (float) (Math.PI / 180.0))
               )
               : headPitch * (float) (Math.PI / 180.0)
         );
      this.head.yRot = netHeadYaw * (float) (Math.PI / 180.0);
      this.hat.xRot = (float)(this.head.xRot + (-Math.PI / 18));
      this.hat.yRot = this.head.yRot;
      float amt = -1.6F;
      this.hat.x = (float)(Math.cos(this.head.xRot) * amt * Math.sin(this.head.yRot));
      this.hat.z = (float)(Math.cos(this.head.xRot) * amt * Math.cos(this.head.yRot));
      this.hat.y = (entity.visualBaseModel != null && entity.visualBaseModel.crouching ? 14.2F : 10.0F) - (float)(Math.sin(this.head.xRot) * amt);
      this.rightArm.xRot = Mth.cos(limbSwing * 0.6662F * 2.0F + (float) Math.PI) * 2.0F * limbSwingAmount * 0.5F;
      this.leftArm.xRot = Mth.cos(limbSwing * 0.6662F * 2.0F) * 2.0F * limbSwingAmount * 0.5F;
      this.rightArm.zRot = 0.0F;
      this.leftArm.zRot = 0.0F;
      this.rightLeg.xRot = Mth.cos(limbSwing * 0.6662F * 3.0F) * 1.4F * limbSwingAmount;
      this.leftLeg.xRot = Mth.cos(limbSwing * 0.6662F * 3.0F + (float) Math.PI) * 1.4F * limbSwingAmount;
      this.rightLeg.yRot = 0.0F;
      this.leftLeg.yRot = 0.0F;
      this.rightLeg.zRot = 0.0F;
      this.leftLeg.zRot = 0.0F;
      if (this.riding) {
         this.rightArm.xRot += (float) (-Math.PI / 2);
         this.leftArm.xRot += (float) (-Math.PI / 2);
         this.rightLeg.xRot = -1.4137167F;
         this.rightLeg.yRot = (float) (-Math.PI / 20);
         this.rightLeg.zRot = 0.07853982F;
         this.leftLeg.xRot = -1.4137167F;
         this.leftLeg.yRot = (float) (Math.PI / 20);
         this.leftLeg.zRot = -0.07853982F;
      }

      this.rightArm.yRot = 0.0F;
      this.leftArm.yRot = 0.0F;
      if (entity.visualBaseModel != null && entity.visualBaseModel.crouching) {
         this.body.xRot = 0.5F;
         this.rightArm.xRot += 0.4F;
         this.leftArm.xRot += 0.4F;
         this.rightLeg.z = 3.9F;
         this.leftLeg.z = 3.9F;
         this.rightLeg.y = 19.2F;
         this.leftLeg.y = 19.2F;
         this.head.y = 14.2F;
         this.body.z = 4.0F;
         this.body.y = 20.2F;
         this.leftArm.y = 15.2F;
         this.rightArm.y = 15.2F;
      } else {
         this.body.xRot = 0.0F;
         this.rightLeg.z = 0.0F;
         this.leftLeg.z = 0.0F;
         this.rightLeg.y = 19.0F;
         this.leftLeg.y = 19.0F;
         this.head.y = 10.0F;
         this.body.z = 0.0F;
         this.body.y = 19.0F;
         this.leftArm.y = 12.0F;
         this.rightArm.y = 12.0F;
      }

      if (swimAmount > 0.0F) {
         float g = limbSwing % 26.0F;
         float h = swimAmount;
         float i = swimAmount;
         if (g < 14.0F) {
            this.leftArm.xRot = this.rotlerpRad(i, this.leftArm.xRot, 0.0F);
            this.rightArm.xRot = Mth.lerp(h, this.rightArm.xRot, 0.0F);
            this.leftArm.yRot = this.rotlerpRad(i, this.leftArm.yRot, (float) Math.PI);
            this.rightArm.yRot = Mth.lerp(h, this.rightArm.yRot, (float) Math.PI);
            this.leftArm.zRot = this.rotlerpRad(
               i, this.leftArm.zRot, (float) Math.PI + 1.8707964F * this.quadraticArmUpdate(g) / this.quadraticArmUpdate(14.0F)
            );
            this.rightArm.zRot = Mth.lerp(h, this.rightArm.zRot, (float) Math.PI - 1.8707964F * this.quadraticArmUpdate(g) / this.quadraticArmUpdate(14.0F));
         } else if (g >= 14.0F && g < 22.0F) {
            float j = (g - 14.0F) / 8.0F;
            this.leftArm.xRot = this.rotlerpRad(i, this.leftArm.xRot, (float) (Math.PI / 2) * j);
            this.rightArm.xRot = Mth.lerp(h, this.rightArm.xRot, (float) (Math.PI / 2) * j);
            this.leftArm.yRot = this.rotlerpRad(i, this.leftArm.yRot, (float) Math.PI);
            this.rightArm.yRot = Mth.lerp(h, this.rightArm.yRot, (float) Math.PI);
            this.leftArm.zRot = this.rotlerpRad(i, this.leftArm.zRot, 5.012389F - 1.8707964F * j);
            this.rightArm.zRot = Mth.lerp(h, this.rightArm.zRot, 1.2707963F + 1.8707964F * j);
         } else if (g >= 22.0F && g < 26.0F) {
            float j = (g - 22.0F) / 4.0F;
            this.leftArm.xRot = this.rotlerpRad(i, this.leftArm.xRot, (float) (Math.PI / 2) - (float) (Math.PI / 2) * j);
            this.rightArm.xRot = Mth.lerp(h, this.rightArm.xRot, (float) (Math.PI / 2) - (float) (Math.PI / 2) * j);
            this.leftArm.yRot = this.rotlerpRad(i, this.leftArm.yRot, (float) Math.PI);
            this.rightArm.yRot = Mth.lerp(h, this.rightArm.yRot, (float) Math.PI);
            this.leftArm.zRot = this.rotlerpRad(i, this.leftArm.zRot, (float) Math.PI);
            this.rightArm.zRot = Mth.lerp(h, this.rightArm.zRot, (float) Math.PI);
         }

         this.leftLeg.xRot = Mth.lerp(swimAmount, this.leftLeg.xRot, 0.3F * Mth.cos(limbSwing * 0.33333334F + (float) Math.PI));
         this.rightLeg.xRot = Mth.lerp(swimAmount, this.rightLeg.xRot, 0.3F * Mth.cos(limbSwing * 0.33333334F));
      }
   }

   public void translateToHand(@NotNull HumanoidArm arm, @NotNull PoseStack stack) {
      (arm == HumanoidArm.LEFT ? this.leftArm : this.rightArm).translateAndRotate(stack);
   }

   @NotNull
   public ModelPart getHead() {
      return this.head;
   }

   public void renderToBuffer(@NotNull PoseStack poseStack, @NotNull VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int packedColor) {
      this.head.render(poseStack, vertexConsumer, packedLight, packedOverlay, packedColor);
      this.body.render(poseStack, vertexConsumer, packedLight, packedOverlay, packedColor);
      this.rightArm.render(poseStack, vertexConsumer, packedLight, packedOverlay, packedColor);
      this.leftArm.render(poseStack, vertexConsumer, packedLight, packedOverlay, packedColor);
      this.rightLeg.render(poseStack, vertexConsumer, packedLight, packedOverlay, packedColor);
      this.leftLeg.render(poseStack, vertexConsumer, packedLight, packedOverlay, packedColor);
   }
}
