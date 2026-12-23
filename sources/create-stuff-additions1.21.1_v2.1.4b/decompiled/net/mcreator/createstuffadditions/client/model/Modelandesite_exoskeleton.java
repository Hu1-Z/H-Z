package net.mcreator.createstuffadditions.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;

public class Modelandesite_exoskeleton<T extends Entity> extends EntityModel<T> {
   public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
      ResourceLocation.fromNamespaceAndPath("create_sa", "modelandesite_exoskeleton"), "main"
   );
   public final ModelPart body;
   public final ModelPart bone;
   public final ModelPart rightArm;
   public final ModelPart leftArm;

   public Modelandesite_exoskeleton(ModelPart root) {
      this.body = root.getChild("body");
      this.bone = this.body.getChild("bone");
      this.rightArm = root.getChild("rightArm");
      this.leftArm = root.getChild("leftArm");
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition meshdefinition = new MeshDefinition();
      PartDefinition partdefinition = meshdefinition.getRoot();
      PartDefinition body = partdefinition.addOrReplaceChild(
         "body",
         CubeListBuilder.create()
            .texOffs(0, 16)
            .mirror()
            .addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(0.501F))
            .mirror(false)
            .texOffs(24, 16)
            .addBox(-4.0F, -1.0F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(1.025F))
            .texOffs(46, 0)
            .addBox(1.0F, -0.5F, 3.75F, 4.0F, 8.0F, 5.0F, new CubeDeformation(0.5F))
            .texOffs(46, 0)
            .addBox(-5.0F, -0.5F, 3.75F, 4.0F, 8.0F, 5.0F, new CubeDeformation(0.5F))
            .texOffs(0, 0)
            .addBox(-2.5F, 0.5F, 3.0F, 5.0F, 6.0F, 8.0F, new CubeDeformation(0.5F)),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      PartDefinition bone = body.addOrReplaceChild(
         "bone",
         CubeListBuilder.create().texOffs(0, 53).addBox(-1.0F, -1.5F, -4.0F, 2.0F, 3.0F, 8.0F, new CubeDeformation(0.075F)),
         PartPose.offsetAndRotation(0.0F, -2.75F, 6.25F, 0.0F, -1.5708F, 0.0F)
      );
      PartDefinition rightArm = partdefinition.addOrReplaceChild(
         "rightArm",
         CubeListBuilder.create()
            .texOffs(30, 0)
            .addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.502F))
            .texOffs(48, 15)
            .addBox(-3.0F, -3.0F, -2.0F, 4.0F, 13.0F, 4.0F, new CubeDeformation(1.0F)),
         PartPose.offset(-5.0F, 2.0F, 0.0F)
      );
      PartDefinition leftArm = partdefinition.addOrReplaceChild(
         "leftArm",
         CubeListBuilder.create()
            .texOffs(30, 0)
            .mirror()
            .addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.502F))
            .mirror(false)
            .texOffs(48, 15)
            .mirror()
            .addBox(-1.0F, -3.0F, -2.0F, 4.0F, 13.0F, 4.0F, new CubeDeformation(1.0F))
            .mirror(false),
         PartPose.offset(5.0F, 2.0F, 0.0F)
      );
      return LayerDefinition.create(meshdefinition, 64, 64);
   }

   public void translateToHand(HumanoidArm arm, PoseStack pose) {
      if (arm == HumanoidArm.RIGHT) {
         this.rightArm.translateAndRotate(pose);
      } else {
         this.leftArm.translateAndRotate(pose);
      }
   }

   public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int rgb) {
      this.body.render(poseStack, vertexConsumer, packedLight, packedOverlay, rgb);
      this.rightArm.render(poseStack, vertexConsumer, packedLight, packedOverlay, rgb);
      this.leftArm.render(poseStack, vertexConsumer, packedLight, packedOverlay, rgb);
   }

   public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
      this.rightArm.xRot = Mth.cos(limbSwing * 0.6662F + (float) Math.PI) * limbSwingAmount;
      this.leftArm.xRot = Mth.cos(limbSwing * 0.6662F) * limbSwingAmount;
   }
}
