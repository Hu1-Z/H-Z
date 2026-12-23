package net.mehvahdjukaar.supplementaries.client.renderers.tiles;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.mehvahdjukaar.moonlight.api.platform.PlatHelper;
import net.mehvahdjukaar.moonlight.api.util.math.EntityAngles;
import net.mehvahdjukaar.moonlight.api.util.math.MthUtils;
import net.mehvahdjukaar.supplementaries.client.ModMaterials;
import net.mehvahdjukaar.supplementaries.client.cannon.CannonController;
import net.mehvahdjukaar.supplementaries.client.cannon.CannonRiderRenderer;
import net.mehvahdjukaar.supplementaries.client.cannon.CannonTrajectoryRenderer;
import net.mehvahdjukaar.supplementaries.client.renderers.VertexModels;
import net.mehvahdjukaar.supplementaries.common.block.blocks.CannonBlock;
import net.mehvahdjukaar.supplementaries.common.block.tiles.CannonBlockTile;
import net.mehvahdjukaar.supplementaries.reg.ClientRegistry;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.client.resources.model.Material;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class CannonBlockTileRenderer implements BlockEntityRenderer<CannonBlockTile> {
   private final ModelPart head;
   private final ModelPart legs;
   private final ModelPart pivot;
   private final ModelPart model;

   public CannonBlockTileRenderer(Context context) {
      ModelPart model = context.bakeLayer(ClientRegistry.CANNON_MODEL);
      this.legs = model.getChild("legs");
      this.pivot = this.legs.getChild("head_pivot");
      this.head = this.pivot.getChild("head");
      this.model = model;
   }

   public static void renderCannonModel(
      CannonBlockTileRenderer renderer,
      CannonBlockTile tile,
      float partialTick,
      PoseStack poseStack,
      MultiBufferSource bufferSource,
      int packedLight,
      int packedOverlay
   ) {
      poseStack.pushPose();
      Quaternionf cannonBaseRot = ((Direction)tile.getBlockState().getValue(CannonBlock.FACING)).getOpposite().getRotation();
      Quaternionf cannonHeadRot = tile.getLocalOrientation(partialTick);
      if (PlatHelper.isDev()) {
      }

      poseStack.mulPose(cannonBaseRot);
      Quaternionf localRot = new Quaternionf(cannonBaseRot).invert().mul(cannonHeadRot);
      if (PlatHelper.isDev()) {
      }

      EntityAngles angles = EntityAngles.fromQuaternion(localRot);
      float yaw = angles.yawRad();
      float pitch = angles.pitchRad();
      renderer.legs.yRot = -yaw;
      renderer.pivot.xRot = pitch;
      renderer.pivot.zRot = 0.0F;
      renderer.head.yRot = (float) Math.PI;
      float cooldownCounter = tile.getCooldownAnimation(partialTick);
      float fireCounter = tile.getFiringAnimation(partialTick);
      float squish = MthUtils.asymmetricTriangleWave(1.0F - cooldownCounter, 0.01F, 0.15F) * 0.2F;
      float wobble = Mth.sin(fireCounter * 20.0F * (float) Math.PI) * 0.005F;
      float scale = wobble + 1.0F + squish * 0.7F;
      renderer.head.xScale = scale;
      renderer.head.yScale = scale;
      renderer.head.zScale = 1.0F - squish;
      renderer.head.z = 1.0F - squish * 5.675F;
      Material material = tile.isFiring()
         ? ModMaterials.CANNON_LIT_MATERIAL
         : (!tile.getFuel().isEmpty() ? ModMaterials.CANNON_LOADED_MATERIAL : ModMaterials.CANNON_MATERIAL);
      VertexConsumer builder = material.buffer(bufferSource, RenderType::entityCutout);
      renderer.model.render(poseStack, builder, packedLight, packedOverlay);
      if (tile.hasRider()) {
         poseStack.pushPose();
         renderer.legs.translateAndRotate(poseStack);
         renderer.pivot.translateAndRotate(poseStack);
         CannonRiderRenderer.renderRider(tile, partialTick, poseStack, bufferSource, packedLight);
         poseStack.popPose();
      }

      poseStack.popPose();
   }

   private static void renderDebug(PoseStack poseStack, MultiBufferSource bufferSource, Quaternionf quat, int color) {
      poseStack.pushPose();
      Vector3f forward = new Vector3f(0.0F, 0.0F, 2.0F);
      forward.rotate(quat);
      VertexModels.renderDebugLine(poseStack, bufferSource, color, forward);
      poseStack.popPose();
   }

   public static LayerDefinition createMesh() {
      MeshDefinition meshdefinition = new MeshDefinition();
      PartDefinition partdefinition = meshdefinition.getRoot();
      PartDefinition legs = partdefinition.addOrReplaceChild(
         "legs",
         CubeListBuilder.create().texOffs(0, 0).addBox(6.0F, -4.0F, -3.0F, 2.0F, 10.0F, 6.0F).texOffs(48, 0).addBox(-8.0F, -4.0F, -3.0F, 2.0F, 10.0F, 6.0F),
         PartPose.ZERO
      );
      PartDefinition head = legs.addOrReplaceChild("head_pivot", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, -1.0F, 0.0F, -0.1745F, 0.0F, 0.0F));
      head.addOrReplaceChild(
         "head",
         CubeListBuilder.create()
            .texOffs(0, 46)
            .addBox(-6.0F, -6.0F, -6.5F, 12.0F, 12.0F, 6.0F)
            .texOffs(0, 18)
            .addBox(-6.0F, -6.0F, -6.5F, 12.0F, 12.0F, 13.0F, new CubeDeformation(-0.3125F)),
         PartPose.ZERO
      );
      partdefinition.addOrReplaceChild("base", CubeListBuilder.create().texOffs(0, 0).addBox(-8.0F, 6.0F, -8.0F, 16.0F, 2.0F, 16.0F), PartPose.ZERO);
      return LayerDefinition.create(meshdefinition, 64, 64);
   }

   public AABB getRenderBoundingBox(CannonBlockTile tile) {
      return new AABB(tile.getBlockPos()).inflate(0.2);
   }

   public int getViewDistance() {
      return 96;
   }

   public boolean shouldRenderOffScreen(CannonBlockTile blockEntity) {
      return true;
   }

   public void render(CannonBlockTile tile, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
      if (!CannonController.hidesCannon(tile)) {
         poseStack.pushPose();
         poseStack.translate(0.5, 0.5, 0.5);
         CannonTrajectoryRenderer.render(tile, poseStack, bufferSource, packedLight, packedOverlay, partialTick);
         renderCannonModel(this, tile, partialTick, poseStack, bufferSource, packedLight, packedOverlay);
         poseStack.popPose();
      }
   }
}
