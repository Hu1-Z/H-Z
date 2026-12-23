package com.tacz.guns.client.renderer.block;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.tacz.guns.block.TargetBlock;
import com.tacz.guns.block.entity.StatueBlockEntity;
import com.tacz.guns.client.model.bedrock.BedrockModel;
import com.tacz.guns.client.resource.InternalAssetLoader;
import com.tacz.guns.config.client.RenderConfig;
import com.tacz.guns.util.time.GunTime;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public class StatueRenderer implements BlockEntityRenderer<StatueBlockEntity> {
   public StatueRenderer(Context context) {
   }

   public static Optional<BedrockModel> getModel() {
      return InternalAssetLoader.getBedrockModel(InternalAssetLoader.STATUE_MODEL_LOCATION);
   }

   public void render(
      StatueBlockEntity blockEntity, float partialTick, PoseStack poseStack, MultiBufferSource bufferIn, int combinedLightIn, int combinedOverlayIn
   ) {
      getModel()
         .ifPresent(
            model -> {
               Level level = blockEntity.getLevel();
               if (level != null) {
                  poseStack.pushPose();
                  BlockState blockState = blockEntity.getBlockState();
                  Direction facing = (Direction)blockState.getValue(TargetBlock.FACING);
                  poseStack.translate(0.5, 1.5, 0.5);
                  poseStack.mulPose(Axis.YN.rotationDegrees((facing.get2DDataValue() + 2) % 4 * 90));
                  poseStack.mulPose(Axis.ZN.rotationDegrees(180.0F));
                  RenderType renderType = RenderConfig.BLOCK_ENTITY_TRANSLUCENT.get()
                     ? RenderType.entityTranslucent(getTextureLocation())
                     : RenderType.entityCutout(getTextureLocation());
                  model.render(poseStack, ItemDisplayContext.NONE, renderType, combinedLightIn, combinedOverlayIn);
                  poseStack.scale(0.5F, 0.5F, 0.5F);
                  poseStack.translate(0.0, -0.875, -1.2);
                  poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F));
                  double offset = Math.sin(GunTime.nowMillis() / 500.0) * 0.1;
                  poseStack.translate(0.0, offset, 0.0);
                  ItemStack stack = blockEntity.getGunItem();
                  Minecraft.getInstance()
                     .getItemRenderer()
                     .renderStatic(stack, ItemDisplayContext.FIXED, LightTexture.pack(15, 15), OverlayTexture.NO_OVERLAY, poseStack, bufferIn, level, 0);
                  poseStack.popPose();
               }
            }
         );
   }

   public static ResourceLocation getTextureLocation() {
      return InternalAssetLoader.STATUE_TEXTURE_LOCATION;
   }

   public int getViewDistance() {
      return (Integer)RenderConfig.TARGET_RENDER_DISTANCE.get();
   }

   public boolean shouldRenderOffScreen(StatueBlockEntity blockEntity) {
      return true;
   }

   public boolean shouldRender(StatueBlockEntity pBlockEntity, Vec3 pCameraPos) {
      return Vec3.atCenterOf(pBlockEntity.getBlockPos().above()).closerThan(pCameraPos, this.getViewDistance());
   }

   @NotNull
   public AABB getRenderBoundingBox(StatueBlockEntity blockEntity) {
      Vec3 pos = Vec3.atLowerCornerOf(blockEntity.getBlockPos());
      return new AABB(pos.add(-2.0, 0.0, -2.0), pos.add(2.0, 2.0, 2.0));
   }
}
