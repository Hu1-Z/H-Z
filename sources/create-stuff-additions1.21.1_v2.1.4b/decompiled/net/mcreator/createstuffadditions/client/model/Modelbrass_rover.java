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
import net.minecraft.world.entity.Entity;

public class Modelbrass_rover<T extends Entity> extends EntityModel<T> {
   public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
      ResourceLocation.fromNamespaceAndPath("create_sa", "modelbrass_rover"), "main"
   );
   public final ModelPart head;
   public final ModelPart body;
   public final ModelPart belt;
   public final ModelPart belt2;
   public final ModelPart shaft;
   public final ModelPart shaft2;

   public Modelbrass_rover(ModelPart root) {
      this.head = root.getChild("head");
      this.body = root.getChild("body");
      this.belt = root.getChild("belt");
      this.belt2 = root.getChild("belt2");
      this.shaft = root.getChild("shaft");
      this.shaft2 = root.getChild("shaft2");
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition meshdefinition = new MeshDefinition();
      PartDefinition partdefinition = meshdefinition.getRoot();
      PartDefinition head = partdefinition.addOrReplaceChild(
         "head",
         CubeListBuilder.create()
            .texOffs(0, 0)
            .addBox(-4.0F, -4.0F, -4.0F, 8.0F, 4.0F, 8.0F, new CubeDeformation(0.0F))
            .texOffs(0, 0)
            .addBox(-2.0F, -8.0F, 1.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
            .texOffs(4, 0)
            .addBox(-3.0F, -8.0F, 2.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
            .texOffs(4, 3)
            .addBox(-2.0F, -9.0F, 1.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
         PartPose.offset(0.0F, 19.0F, 0.0F)
      );
      PartDefinition cube_r1 = head.addOrReplaceChild(
         "cube_r1",
         CubeListBuilder.create().texOffs(4, 0).addBox(-1.5F, -0.5F, 0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
         PartPose.offsetAndRotation(-1.5F, -7.5F, 1.5F, 0.0F, 3.1416F, 0.0F)
      );
      PartDefinition cube_r2 = head.addOrReplaceChild(
         "cube_r2",
         CubeListBuilder.create().texOffs(4, 0).addBox(-1.5F, -0.5F, 0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
         PartPose.offsetAndRotation(-1.5F, -7.5F, 1.5F, 0.0F, 1.5708F, 0.0F)
      );
      PartDefinition cube_r3 = head.addOrReplaceChild(
         "cube_r3",
         CubeListBuilder.create().texOffs(4, 0).addBox(-1.5F, -0.5F, 0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
         PartPose.offsetAndRotation(-1.5F, -7.5F, 1.5F, 0.0F, -1.5708F, 0.0F)
      );
      PartDefinition body = partdefinition.addOrReplaceChild(
         "body",
         CubeListBuilder.create().texOffs(24, 0).addBox(-3.0F, -5.0F, -2.0F, 6.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)),
         PartPose.offset(0.0F, 24.0F, 0.0F)
      );
      PartDefinition belt = partdefinition.addOrReplaceChild(
         "belt",
         CubeListBuilder.create()
            .texOffs(0, 12)
            .addBox(3.0F, -4.01F, -4.0F, 3.0F, 4.0F, 8.0F, new CubeDeformation(0.0F))
            .texOffs(22, 12)
            .addBox(4.0F, -4.01F, -4.0F, 1.0F, 4.0F, 8.0F, new CubeDeformation(-0.25F))
            .texOffs(38, 8)
            .addBox(4.5F, -3.01F, -3.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
            .texOffs(38, 8)
            .addBox(4.5F, -3.01F, 1.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
         PartPose.offset(0.0F, 24.0F, 0.0F)
      );
      PartDefinition belt2 = partdefinition.addOrReplaceChild(
         "belt2",
         CubeListBuilder.create()
            .texOffs(0, 12)
            .mirror()
            .addBox(-6.0F, -4.01F, -4.0F, 3.0F, 4.0F, 8.0F, new CubeDeformation(0.0F))
            .mirror(false)
            .texOffs(22, 12)
            .mirror()
            .addBox(-5.0F, -4.01F, -4.0F, 1.0F, 4.0F, 8.0F, new CubeDeformation(-0.25F))
            .mirror(false)
            .texOffs(38, 8)
            .addBox(-5.5F, -3.01F, -3.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
            .texOffs(38, 8)
            .addBox(-5.5F, -3.01F, 1.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
         PartPose.offset(0.0F, 24.0F, 0.0F)
      );
      PartDefinition shaft = partdefinition.addOrReplaceChild(
         "shaft",
         CubeListBuilder.create()
            .texOffs(32, 8)
            .addBox(0.0F, -1.0F, -1.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
            .texOffs(32, 8)
            .addBox(-10.0F, -1.0F, -1.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
         PartPose.offset(4.5F, 21.99F, -2.0F)
      );
      PartDefinition shaft2 = partdefinition.addOrReplaceChild(
         "shaft2",
         CubeListBuilder.create()
            .texOffs(32, 8)
            .addBox(0.0F, -1.0F, -1.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
            .texOffs(32, 8)
            .addBox(-10.0F, -1.0F, -1.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
         PartPose.offset(4.5F, 21.99F, 2.0F)
      );
      return LayerDefinition.create(meshdefinition, 64, 64);
   }

   public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int rgb) {
      this.head.render(poseStack, vertexConsumer, packedLight, packedOverlay, rgb);
      this.body.render(poseStack, vertexConsumer, packedLight, packedOverlay, rgb);
      this.belt.render(poseStack, vertexConsumer, packedLight, packedOverlay, rgb);
      this.belt2.render(poseStack, vertexConsumer, packedLight, packedOverlay, rgb);
      this.shaft.render(poseStack, vertexConsumer, packedLight, packedOverlay, rgb);
      this.shaft2.render(poseStack, vertexConsumer, packedLight, packedOverlay, rgb);
   }

   public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
      this.head.yRot = netHeadYaw / (180.0F / (float)Math.PI);
      this.head.xRot = headPitch / (180.0F / (float)Math.PI);
      this.shaft2.xRot = ageInTicks;
      this.shaft.xRot = ageInTicks;
   }
}
