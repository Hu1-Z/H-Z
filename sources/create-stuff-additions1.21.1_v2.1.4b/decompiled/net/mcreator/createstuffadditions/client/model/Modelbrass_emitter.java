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

public class Modelbrass_emitter<T extends Entity> extends EntityModel<T> {
   public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
      ResourceLocation.fromNamespaceAndPath("create_sa", "modelbrass_emitter"), "main"
   );
   public final ModelPart head;

   public Modelbrass_emitter(ModelPart root) {
      this.head = root.getChild("head");
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition meshdefinition = new MeshDefinition();
      PartDefinition partdefinition = meshdefinition.getRoot();
      PartDefinition head = partdefinition.addOrReplaceChild(
         "head",
         CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(1.0F)),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      PartDefinition head2 = head.addOrReplaceChild(
         "head2",
         CubeListBuilder.create()
            .texOffs(32, 0)
            .mirror()
            .addBox(-2.0F, -8.0F, 0.25F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.125F))
            .mirror(false)
            .texOffs(36, 3)
            .mirror()
            .addBox(-2.0F, -9.05F, 0.25F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.125F))
            .mirror(false)
            .texOffs(36, 0)
            .mirror()
            .addBox(-0.75F, -8.0F, 1.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.125F))
            .mirror(false),
         PartPose.offset(-1.65F, -5.125F, 0.0F)
      );
      PartDefinition head6_r1 = head2.addOrReplaceChild(
         "head6_r1",
         CubeListBuilder.create().texOffs(36, 0).mirror().addBox(0.75F, -1.5F, 0.75F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.125F)).mirror(false),
         PartPose.offsetAndRotation(-1.5F, -6.5F, 0.75F, 0.0F, 1.5708F, 0.0F)
      );
      PartDefinition head5_r1 = head2.addOrReplaceChild(
         "head5_r1",
         CubeListBuilder.create().texOffs(36, 0).mirror().addBox(0.75F, -1.5F, 0.75F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.125F)).mirror(false),
         PartPose.offsetAndRotation(-1.5F, -6.5F, 0.75F, 0.0F, 3.1416F, 0.0F)
      );
      PartDefinition head4_r1 = head2.addOrReplaceChild(
         "head4_r1",
         CubeListBuilder.create().texOffs(36, 0).mirror().addBox(0.75F, -1.5F, 0.75F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.125F)).mirror(false),
         PartPose.offsetAndRotation(-1.5F, -6.5F, 0.75F, 0.0F, -1.5708F, 0.0F)
      );
      return LayerDefinition.create(meshdefinition, 64, 32);
   }

   public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int rgb) {
      this.head.render(poseStack, vertexConsumer, packedLight, packedOverlay, rgb);
   }

   public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
      this.head.yRot = netHeadYaw / (180.0F / (float)Math.PI);
      this.head.xRot = headPitch / (180.0F / (float)Math.PI);
   }
}
