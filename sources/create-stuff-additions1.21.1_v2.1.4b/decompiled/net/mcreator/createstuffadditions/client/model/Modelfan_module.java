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

public class Modelfan_module<T extends Entity> extends EntityModel<T> {
   public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("create_sa", "modelfan_module"), "main");
   public final ModelPart body;
   public final ModelPart bone5;
   public final ModelPart bone6;
   public final ModelPart bone;
   public final ModelPart bone2;

   public Modelfan_module(ModelPart root) {
      this.body = root.getChild("body");
      this.bone5 = root.getChild("bone5");
      this.bone6 = root.getChild("bone6");
      this.bone = root.getChild("bone");
      this.bone2 = root.getChild("bone2");
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition meshdefinition = new MeshDefinition();
      PartDefinition partdefinition = meshdefinition.getRoot();
      PartDefinition body = partdefinition.addOrReplaceChild(
         "body",
         CubeListBuilder.create()
            .texOffs(0, 0)
            .addBox(-4.0F, -6.0F, -1.0F, 8.0F, 7.0F, 2.0F, new CubeDeformation(0.0F))
            .texOffs(0, 9)
            .addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F))
            .texOffs(12, 22)
            .addBox(-2.5F, 2.0F, -2.5F, 5.0F, 5.0F, 5.0F, new CubeDeformation(0.0F)),
         PartPose.offset(0.0F, 24.0F, 0.0F)
      );
      PartDefinition bone5 = partdefinition.addOrReplaceChild(
         "bone5",
         CubeListBuilder.create()
            .texOffs(0, 17)
            .addBox(-1.0F, -1.0F, -3.0F, 2.0F, 2.0F, 6.0F, new CubeDeformation(0.0F))
            .texOffs(17, 17)
            .addBox(-2.5F, -2.5F, -3.025F, 5.0F, 5.0F, 0.0F, new CubeDeformation(0.0F))
            .texOffs(17, 17)
            .addBox(-2.5F, -2.5F, 3.025F, 5.0F, 5.0F, 0.0F, new CubeDeformation(0.0F)),
         PartPose.offsetAndRotation(0.0F, 28.5F, 0.0F, 0.0F, 0.0F, 0.7854F)
      );
      PartDefinition bone6 = partdefinition.addOrReplaceChild(
         "bone6",
         CubeListBuilder.create()
            .texOffs(0, 17)
            .addBox(-1.0F, -1.0F, -3.0F, 2.0F, 2.0F, 6.0F, new CubeDeformation(0.0F))
            .texOffs(17, 17)
            .addBox(-2.5F, -2.5F, -3.025F, 5.0F, 5.0F, 0.0F, new CubeDeformation(0.0F))
            .texOffs(17, 17)
            .addBox(-2.5F, -2.5F, 3.025F, 5.0F, 5.0F, 0.0F, new CubeDeformation(0.0F)),
         PartPose.offsetAndRotation(0.0F, 28.5F, 0.0F, 1.5708F, -0.7854F, -1.5708F)
      );
      PartDefinition bone = partdefinition.addOrReplaceChild("bone", CubeListBuilder.create(), PartPose.offset(0.0F, 28.5F, 0.0F));
      PartDefinition bone4 = bone.addOrReplaceChild(
         "bone4",
         CubeListBuilder.create()
            .texOffs(16, 3)
            .addBox(-1.0F, -1.0F, -3.0F, 2.0F, 2.0F, 6.0F, new CubeDeformation(0.0F))
            .texOffs(17, 12)
            .addBox(-2.5F, -2.5F, -3.025F, 5.0F, 5.0F, 0.0F, new CubeDeformation(0.0F))
            .texOffs(17, 12)
            .addBox(-2.5F, -2.5F, 3.025F, 5.0F, 5.0F, 0.0F, new CubeDeformation(0.0F)),
         PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -1.5708F, 0.0F)
      );
      PartDefinition bone2 = partdefinition.addOrReplaceChild(
         "bone2",
         CubeListBuilder.create()
            .texOffs(16, 3)
            .addBox(-1.0F, -1.0F, -3.0F, 2.0F, 2.0F, 6.0F, new CubeDeformation(0.0F))
            .texOffs(17, 12)
            .addBox(-2.5F, -2.5F, -3.025F, 5.0F, 5.0F, 0.0F, new CubeDeformation(0.0F))
            .texOffs(17, 12)
            .addBox(-2.5F, -2.5F, 3.025F, 5.0F, 5.0F, 0.0F, new CubeDeformation(0.0F)),
         PartPose.offset(0.0F, 28.5F, 0.0F)
      );
      return LayerDefinition.create(meshdefinition, 32, 32);
   }

   public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int rgb) {
      this.body.render(poseStack, vertexConsumer, packedLight, packedOverlay, rgb);
      this.bone5.render(poseStack, vertexConsumer, packedLight, packedOverlay, rgb);
      this.bone6.render(poseStack, vertexConsumer, packedLight, packedOverlay, rgb);
      this.bone.render(poseStack, vertexConsumer, packedLight, packedOverlay, rgb);
      this.bone2.render(poseStack, vertexConsumer, packedLight, packedOverlay, rgb);
   }

   public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
      this.bone2.zRot = ageInTicks;
      this.bone.xRot = ageInTicks;
   }
}
