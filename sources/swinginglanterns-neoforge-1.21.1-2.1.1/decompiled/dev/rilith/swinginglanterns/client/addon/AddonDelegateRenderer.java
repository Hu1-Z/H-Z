package dev.rilith.swinginglanterns.client.addon;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.rilith.swinginglanterns.api.SwingingType;
import dev.rilith.swinginglanterns.client.render.AssemblyRenderBounds;
import dev.rilith.swinginglanterns.client.render.SwingingLanternRenderer;
import dev.rilith.swinginglanterns.client.util.AddonSwingPose;
import dev.rilith.swinginglanterns.client.util.ClientLanternChainCache;
import dev.rilith.swinginglanterns.client.util.LanternBodyProfile;
import dev.rilith.swinginglanterns.registry.AddonHookCalls;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

public final class AddonDelegateRenderer implements BlockEntityRenderer<BlockEntity> {
   private final BlockEntityRenderer<BlockEntity> delegate;
   private final boolean offScreen;
   private final AddonSwingPose pose = new AddonSwingPose();
   private final Quaternionf rotation = new Quaternionf();

   AddonDelegateRenderer(BlockEntityRenderer<BlockEntity> delegate, boolean offScreen) {
      this.delegate = delegate;
      this.offScreen = offScreen;
   }

   BlockEntityRenderer<BlockEntity> delegate() {
      return this.delegate;
   }

   public void render(BlockEntity entity, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int light, int overlay) {
      BlockState state = entity.getBlockState();
      SwingingType<?> type = AddonBodies.activeType(state);
      int links = type == null ? 0 : ClientLanternChainCache.hungBodyLinks(entity.getBlockPos().asLong());
      LanternBodyProfile body = links > 0 ? AddonBodies.hungProfile(type, state) : null;
      if (body == null) {
         links = 0;
         body = type == null ? null : AddonBodies.profile(type, state);
      }

      if (body != null && SwingingLanternRenderer.driveAddonBody(entity, body, AddonHookCalls.listener(type), tickDelta, this.pose, links)) {
         BlockRenderDispatcher blocks = this.pose.hangsFromLinks() ? Minecraft.getInstance().getBlockRenderer() : null;
         if (blocks != null) {
            for (int index = 0; index < this.pose.linkCount; index++) {
               BlockState link = this.pose.linkState[index] instanceof BlockState chain ? chain : null;
               boolean frame = index == this.pose.linkCount - 1;
               if (link != null || frame) {
                  int at = index * 3;
                  matrices.pushPose();

                  try {
                     matrices.translate(this.pose.linkStart[at], this.pose.linkStart[at + 1], this.pose.linkStart[at + 2]);
                     matrices.mulPose(
                        this.rotation
                           .identity()
                           .rotationTo(0.0F, -1.0F, 0.0F, this.pose.linkDirection[at], this.pose.linkDirection[at + 1], this.pose.linkDirection[at + 2])
                     );
                     matrices.translate(-0.5F, -1.0F, -0.5F);
                     if (link != null) {
                        blocks.renderSingleBlock(link, matrices, vertexConsumers, this.pose.linkLight[index], overlay);
                     }

                     if (frame) {
                        matrices.translate(0.0F, -1.0F, 0.0F);
                        blocks.renderSingleBlock(state, matrices, vertexConsumers, light, overlay);
                     }
                  } finally {
                     matrices.popPose();
                  }
               }
            }
         }

         matrices.pushPose();

         try {
            if (!this.pose.hangsStraight()) {
               matrices.translate(this.pose.attachX, this.pose.attachY, this.pose.attachZ);
               matrices.mulPose(
                  this.rotation
                     .identity()
                     .rotationTo(0.0F, -1.0F, 0.0F, this.pose.directionX, this.pose.directionY, this.pose.directionZ)
                     .rotateY(this.pose.twistRadians)
               );
               matrices.translate(-this.pose.pivotX, -this.pose.pivotY, -this.pose.pivotZ);
            }

            AddonHookCalls.beforeImmediateDraw(type, entity);

            try {
               this.delegate.render(entity, tickDelta, matrices, vertexConsumers, light, overlay);
            } finally {
               AddonHookCalls.afterImmediateDraw(type, entity);
            }
         } finally {
            matrices.popPose();
         }
      } else {
         this.delegate.render(entity, tickDelta, matrices, vertexConsumers, light, overlay);
      }
   }

   public boolean shouldRenderOffScreen(BlockEntity blockEntity) {
      return this.offScreen || this.delegate.shouldRenderOffScreen(blockEntity);
   }

   public AABB getRenderBoundingBox(BlockEntity blockEntity) {
      return AssemblyRenderBounds.forAddonDelegate(this.delegate, blockEntity);
   }

   public int getViewDistance() {
      return this.delegate.getViewDistance();
   }

   public boolean shouldRender(BlockEntity blockEntity, Vec3 pos) {
      return this.delegate.shouldRender(blockEntity, pos);
   }
}
