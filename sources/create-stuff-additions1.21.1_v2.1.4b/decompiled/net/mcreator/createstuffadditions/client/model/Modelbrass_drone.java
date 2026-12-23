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

public class Modelbrass_drone<T extends Entity> extends EntityModel<T> {
   public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
      ResourceLocation.fromNamespaceAndPath("create_sa", "modelbrass_drone"), "main"
   );
   public final ModelPart drone;

   public Modelbrass_drone(ModelPart root) {
      this.drone = root.getChild("drone");
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition meshdefinition = new MeshDefinition();
      PartDefinition partdefinition = meshdefinition.getRoot();
      PartDefinition drone = partdefinition.addOrReplaceChild(
         "drone",
         CubeListBuilder.create()
            .texOffs(0, 0)
            .addBox(-3.0F, -2.5F, -4.0F, 6.0F, 5.0F, 8.0F, new CubeDeformation(0.0F))
            .texOffs(0, 0)
            .addBox(-1.0F, -6.5F, 1.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F))
            .texOffs(4, 3)
            .addBox(-1.0F, -7.5F, 1.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
            .texOffs(4, 0)
            .addBox(-2.0F, -6.5F, 2.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
            .texOffs(0, 13)
            .addBox(3.0F, -2.5F, -8.0F, 6.0F, 3.0F, 6.0F, new CubeDeformation(0.0F))
            .texOffs(0, 22)
            .addBox(3.5F, -2.0F, -7.5F, 5.0F, 2.0F, 5.0F, new CubeDeformation(0.0F))
            .texOffs(0, 13)
            .addBox(3.0F, -2.5F, 2.0F, 6.0F, 3.0F, 6.0F, new CubeDeformation(0.0F))
            .texOffs(0, 22)
            .addBox(3.5F, -2.0F, 2.5F, 5.0F, 2.0F, 5.0F, new CubeDeformation(0.0F))
            .texOffs(0, 13)
            .addBox(-9.0F, -2.5F, -8.0F, 6.0F, 3.0F, 6.0F, new CubeDeformation(0.0F))
            .texOffs(0, 22)
            .addBox(-8.5F, -2.0F, -7.5F, 5.0F, 2.0F, 5.0F, new CubeDeformation(0.0F))
            .texOffs(0, 22)
            .addBox(-8.5F, -2.0F, 2.5F, 5.0F, 2.0F, 5.0F, new CubeDeformation(0.0F))
            .texOffs(0, 13)
            .addBox(-9.0F, -2.5F, 2.0F, 6.0F, 3.0F, 6.0F, new CubeDeformation(0.0F)),
         PartPose.offset(0.0F, 21.5F, 0.0F)
      );
      PartDefinition cube_r1 = drone.addOrReplaceChild(
         "cube_r1",
         CubeListBuilder.create().texOffs(4, 0).addBox(-1.5F, -1.0F, 0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
         PartPose.offsetAndRotation(-0.5F, -5.5F, 1.5F, 0.0F, -1.5708F, 0.0F)
      );
      PartDefinition cube_r2 = drone.addOrReplaceChild(
         "cube_r2",
         CubeListBuilder.create().texOffs(4, 0).addBox(-1.5F, -1.0F, 0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
         PartPose.offsetAndRotation(-0.5F, -5.5F, 1.5F, 0.0F, 3.1416F, 0.0F)
      );
      PartDefinition cube_r3 = drone.addOrReplaceChild(
         "cube_r3",
         CubeListBuilder.create().texOffs(4, 0).addBox(-1.5F, -1.0F, 0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
         PartPose.offsetAndRotation(-0.5F, -5.5F, 1.5F, 0.0F, 1.5708F, 0.0F)
      );
      return LayerDefinition.create(meshdefinition, 32, 32);
   }

   public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int rgb) {
      this.drone.render(poseStack, vertexConsumer, packedLight, packedOverlay, rgb);
   }

   public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
      this.drone.yRot = netHeadYaw / (180.0F / (float)Math.PI);
      this.drone.xRot = headPitch / (180.0F / (float)Math.PI);
   }
}
