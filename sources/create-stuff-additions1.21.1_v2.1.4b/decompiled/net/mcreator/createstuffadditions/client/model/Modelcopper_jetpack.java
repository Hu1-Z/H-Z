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

public class Modelcopper_jetpack<T extends Entity> extends EntityModel<T> {
   public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
      ResourceLocation.fromNamespaceAndPath("create_sa", "modelcopper_jetpack"), "main"
   );
   public final ModelPart body;
   public final ModelPart rightarm;
   public final ModelPart leftarm;

   public Modelcopper_jetpack(ModelPart root) {
      this.body = root.getChild("body");
      this.rightarm = root.getChild("rightarm");
      this.leftarm = root.getChild("leftarm");
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition meshdefinition = new MeshDefinition();
      PartDefinition partdefinition = meshdefinition.getRoot();
      PartDefinition body = partdefinition.addOrReplaceChild(
         "body",
         CubeListBuilder.create()
            .texOffs(0, 16)
            .addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(1.0F))
            .texOffs(0, 0)
            .addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(0.505F))
            .texOffs(48, 0)
            .mirror()
            .addBox(-6.0F, 0.0F, 3.5F, 4.0F, 10.0F, 4.0F, new CubeDeformation(0.5F))
            .mirror(false)
            .texOffs(48, 0)
            .mirror()
            .addBox(2.0F, 0.0F, 3.5F, 4.0F, 10.0F, 4.0F, new CubeDeformation(0.5F))
            .mirror(false),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      PartDefinition cube_r6_r1 = body.addOrReplaceChild(
         "cube_r6_r1",
         CubeListBuilder.create().texOffs(42, 14).addBox(-2.5F, -4.5F, -3.0F, 5.0F, 6.0F, 6.0F, new CubeDeformation(0.5F)),
         PartPose.offsetAndRotation(0.0F, 7.0F, 5.5F, 0.0F, 3.1416F, 0.0F)
      );
      PartDefinition rightarm = partdefinition.addOrReplaceChild(
         "rightarm",
         CubeListBuilder.create()
            .texOffs(24, 16)
            .addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(1.0F))
            .texOffs(24, 0)
            .addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.505F)),
         PartPose.offset(-5.0F, 2.0F, 0.0F)
      );
      PartDefinition leftarm = partdefinition.addOrReplaceChild(
         "leftarm",
         CubeListBuilder.create()
            .texOffs(24, 16)
            .mirror()
            .addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(1.0F))
            .mirror(false)
            .texOffs(24, 0)
            .mirror()
            .addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.505F))
            .mirror(false),
         PartPose.offset(5.0F, 2.0F, 0.0F)
      );
      return LayerDefinition.create(meshdefinition, 64, 64);
   }

   public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int rgb) {
      this.body.render(poseStack, vertexConsumer, packedLight, packedOverlay, rgb);
      this.rightarm.render(poseStack, vertexConsumer, packedLight, packedOverlay, rgb);
      this.leftarm.render(poseStack, vertexConsumer, packedLight, packedOverlay, rgb);
   }

   public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
      this.rightarm.xRot = Mth.cos(limbSwing * 0.6662F + (float) Math.PI) * limbSwingAmount;
      this.leftarm.xRot = Mth.cos(limbSwing * 0.6662F) * limbSwingAmount;
   }
}
