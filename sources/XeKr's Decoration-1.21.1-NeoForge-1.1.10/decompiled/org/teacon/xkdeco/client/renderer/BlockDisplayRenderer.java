package org.teacon.xkdeco.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.teacon.xkdeco.blockentity.BlockDisplayBlockEntity;
import snownee.kiwi.util.NotNullByDefault;

@NotNullByDefault
public final class BlockDisplayRenderer implements BlockEntityRenderer<BlockDisplayBlockEntity> {
   private final BlockRenderDispatcher blockRenderer = Minecraft.getInstance().getBlockRenderer();
   private static final float BLOCK_SCALE = 0.99F;

   public BlockDisplayRenderer(Context context) {
   }

   public AABB getRenderBoundingBox(BlockDisplayBlockEntity be) {
      return AABB.unitCubeFromLowerCorner(Vec3.atLowerCornerOf(be.getBlockPos().above()));
   }

   public void render(
      BlockDisplayBlockEntity pBlockEntity, float pPartialTick, PoseStack pPoseStack, MultiBufferSource pBufferSource, int pPackedLight, int pPackedOverlay
   ) {
      BlockState state = pBlockEntity.getStoredBlockState();
      if (!state.isAir()) {
         BlockPos pos = pBlockEntity.getBlockPos();
         BlockPos above = pos.above();
         Level level = Objects.requireNonNull(pBlockEntity.getLevel());
         int packedLight = LightTexture.pack(level.getBrightness(LightLayer.BLOCK, above), level.getBrightness(LightLayer.SKY, above));
         pPoseStack.pushPose();
         pPoseStack.scale(0.99F, 0.99F, 0.99F);
         float delta = 0.004999995F;
         pPoseStack.translate(delta, 1.0F, delta);
         this.blockRenderer.renderSingleBlock(state, pPoseStack, pBufferSource, packedLight, pPackedOverlay);
         pPoseStack.popPose();
      }
   }
}
