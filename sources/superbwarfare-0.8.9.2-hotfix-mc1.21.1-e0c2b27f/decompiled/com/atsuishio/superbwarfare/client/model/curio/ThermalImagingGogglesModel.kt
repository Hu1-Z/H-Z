package com.atsuishio.superbwarfare.client.model.curio

import com.google.common.collect.ImmutableList
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import net.minecraft.client.model.HumanoidModel
import net.minecraft.client.model.geom.ModelLayerLocation
import net.minecraft.client.model.geom.ModelPart
import net.minecraft.client.model.geom.PartPose
import net.minecraft.client.model.geom.builders.CubeDeformation
import net.minecraft.client.model.geom.builders.CubeListBuilder
import net.minecraft.client.model.geom.builders.LayerDefinition
import net.minecraft.client.model.geom.builders.MeshDefinition
import net.minecraft.client.model.geom.builders.PartDefinition

public class ThermalImagingGogglesModel(root: ModelPart) : HumanoidModel(root) {
   public final val bone: ModelPart

   init {
      val var10001: ModelPart = root.getChild("bone")
      this.bone = var10001
   }

   public open fun renderToBuffer(poseStack: PoseStack, vertexConsumer: VertexConsumer, packedLight: Int, packedOverlay: Int, color: Int) {
      this.bone.render(poseStack, vertexConsumer, packedLight, packedOverlay, color)
   }

   protected open fun headParts(): Iterable<ModelPart> {
      val var10000: ImmutableList = ImmutableList.of(this.head)
      return var10000 as MutableIterable<ModelPart>
   }

   protected open fun bodyParts(): Iterable<ModelPart> {
      val var10000: ImmutableList = ImmutableList.of()
      return var10000 as MutableIterable<ModelPart>
   }

   public companion object {
      public final val LAYER_LOCATION: ModelLayerLocation

      public fun createBodyLayer(): LayerDefinition {
         val meshdefinition: MeshDefinition = HumanoidModel.createMesh(CubeDeformation(0.0F), 0.0F)
         val partdefinition: PartDefinition = meshdefinition.getRoot()
         val bone: PartDefinition = partdefinition.addOrReplaceChild(
            "bone",
            CubeListBuilder.create()
               .texOffs(0, 8)
               .addBox(-5.0F, -6.5F, -6.0F, 10.0F, 3.0F, 5.0F, CubeDeformation(0.0F))
               .texOffs(24, 16)
               .addBox(-5.0F, -7.0F, -7.0F, 10.0F, 1.0F, 4.0F, CubeDeformation(0.0F))
               .texOffs(24, 21)
               .addBox(-4.0F, -7.5F, -6.0F, 8.0F, 1.0F, 2.0F, CubeDeformation(0.0F))
               .texOffs(24, 24)
               .addBox(-4.0F, -4.0F, -6.0F, 8.0F, 1.0F, 2.0F, CubeDeformation(0.0F))
               .texOffs(0, 16)
               .addBox(-1.0F, -8.75F, -5.0F, 2.0F, 4.0F, 10.0F, CubeDeformation(0.0F))
               .texOffs(0, 0)
               .addBox(-5.0F, -6.0F, -1.0F, 10.0F, 2.0F, 6.0F, CubeDeformation(0.0F)),
            PartPose.offset(0.0F, 24.0F, 0.0F)
         )
         val cube_r1: PartDefinition = bone.addOrReplaceChild(
            "cube_r1",
            CubeListBuilder.create().texOffs(0, 30).addBox(-1.0F, -1.0F, -3.0F, 2.0F, 2.0F, 5.0F, CubeDeformation(0.0F)),
            PartPose.offsetAndRotation(-1.3587F, -5.25F, -7.9322F, 0.1872F, 0.1841F, 0.8027F)
         )
         val cube_r2: PartDefinition = bone.addOrReplaceChild(
            "cube_r2",
            CubeListBuilder.create().texOffs(24, 27).addBox(-1.0F, -1.0F, -3.0F, 2.0F, 2.0F, 5.0F, CubeDeformation(0.0F)),
            PartPose.offsetAndRotation(1.3587F, -5.25F, -7.9322F, 0.1872F, -0.1841F, -0.8027F)
         )
         val cube_r3: PartDefinition = bone.addOrReplaceChild(
            "cube_r3",
            CubeListBuilder.create().texOffs(26, 34).addBox(-1.0F, -1.0F, -2.0F, 2.0F, 2.0F, 4.0F, CubeDeformation(0.0F)),
            PartPose.offsetAndRotation(4.1599F, -5.25F, -7.1816F, 0.4971F, -0.445F, -0.9001F)
         )
         val cube_r4: PartDefinition = bone.addOrReplaceChild(
            "cube_r4",
            CubeListBuilder.create().texOffs(14, 34).addBox(-1.0F, -1.0F, -2.0F, 2.0F, 2.0F, 4.0F, CubeDeformation(0.0F)),
            PartPose.offsetAndRotation(-4.1599F, -5.25F, -7.1816F, 0.4971F, 0.445F, 0.9001F)
         )
         val cube_r5: PartDefinition = bone.addOrReplaceChild(
            "cube_r5",
            CubeListBuilder.create().texOffs(32, 0).addBox(-5.0F, -2.0F, -2.0F, 5.0F, 3.0F, 2.0F, CubeDeformation(0.0F)),
            PartPose.offsetAndRotation(0.3473F, -4.5F, -5.3622F, 0.0F, 0.2618F, 0.0F)
         )
         val cube_r6: PartDefinition = bone.addOrReplaceChild(
            "cube_r6",
            CubeListBuilder.create().texOffs(30, 8).addBox(0.0F, -2.0F, -2.0F, 5.0F, 3.0F, 2.0F, CubeDeformation(0.0F)),
            PartPose.offsetAndRotation(-0.3473F, -4.5F, -5.3622F, 0.0F, -0.2618F, 0.0F)
         )
         val cube_r7: PartDefinition = bone.addOrReplaceChild(
            "cube_r7",
            CubeListBuilder.create()
               .texOffs(0, 37)
               .addBox(4.25F, -1.5F, -1.5F, 1.0F, 2.0F, 2.0F, CubeDeformation(0.0F))
               .texOffs(14, 30)
               .addBox(-5.25F, -1.5F, -1.5F, 1.0F, 2.0F, 2.0F, CubeDeformation(0.0F)),
            PartPose.offsetAndRotation(0.0F, -5.0F, -3.5F, 0.7854F, 0.0F, 0.0F)
         )
         val Head: PartDefinition = partdefinition.addOrReplaceChild(
            "Head",
            CubeListBuilder.create()
               .texOffs(0, 0)
               .addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, CubeDeformation(0.0F))
               .texOffs(32, 0)
               .addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, CubeDeformation(0.5F)),
            PartPose.offset(0.0F, 24.0F, 0.0F)
         )
         val var10000: LayerDefinition = LayerDefinition.create(meshdefinition, 64, 64)
         return var10000
      }
   }
}
