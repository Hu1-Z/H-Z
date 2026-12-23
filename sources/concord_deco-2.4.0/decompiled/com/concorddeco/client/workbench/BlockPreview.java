package com.concorddeco.client.workbench;

import com.concorddeco.block.DecoStructureBlock;
import com.concorddeco.block.entity.AnimatedBlockEntity;
import com.concorddeco.client.PaintedBlocks;
import com.concorddeco.init.DecoBlock;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.logging.LogUtils;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.slf4j.Logger;

public final class BlockPreview {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final float DEFAULT_YAW = (float)Math.toRadians(225.0);
   private static final float DEFAULT_PITCH = (float)Math.toRadians(25.0);
   private static final float SPIN_PER_MILLI = 4.0E-4F;
   private static final long IDLE_BEFORE_SPIN = 3000L;
   private float yaw = DEFAULT_YAW;
   private float pitch = DEFAULT_PITCH;
   private long lastTouched = -4611686018427387904L;
   private long lastFrame = Util.getMillis();
   @Nullable
   private DecoBlock animatedFor;
   @Nullable
   private AnimatedBlockEntity animated;
   private boolean animatedFailed;

   public void drag(double dx, double dy) {
      this.yaw += (float)dx * 0.02F;
      this.pitch = Mth.clamp(this.pitch + (float)dy * 0.02F, -1.2F, 1.5F);
      this.lastTouched = Util.getMillis();
   }

   public void reset() {
      this.yaw = DEFAULT_YAW;
      this.pitch = DEFAULT_PITCH;
   }

   public void render(GuiGraphics graphics, DecoBlock block, int left, int top, int right, int bottom) {
      this.spin();
      List<BlockState> states = new ArrayList<>();
      List<BlockPos> offsets = new ArrayList<>();
      AABB bounds = layout(block.get(), states, offsets);
      double size = Math.max(
         0.5, Math.sqrt(bounds.getXsize() * bounds.getXsize() + bounds.getYsize() * bounds.getYsize() + bounds.getZsize() * bounds.getZsize())
      );
      float scale = (float)(Math.min(right - left, bottom - top) / size) * 0.95F;
      PoseStack pose = graphics.pose();
      graphics.enableScissor(left, top, right, bottom);
      pose.pushPose();
      pose.translate((left + right) / 2.0F, (top + bottom) / 2.0F, 150.0F);
      pose.scale(scale, -scale, scale);
      pose.mulPose(Axis.XP.rotation(this.pitch));
      pose.mulPose(Axis.YP.rotation(this.yaw));
      pose.translate(-bounds.getCenter().x, -bounds.getCenter().y, -bounds.getCenter().z);
      Lighting.setupFor3DItems();
      BufferSource buffers = graphics.bufferSource();
      if (block.isAnimated()) {
         this.renderAnimated(block, states.get(0), pose, buffers);
      } else {
         for (int i = 0; i < states.size(); i++) {
            pose.pushPose();
            pose.translate(offsets.get(i).getX(), offsets.get(i).getY(), offsets.get(i).getZ());
            PaintedBlocks.renderSingleBlock(states.get(i), pose, buffers, 15728880, OverlayTexture.NO_OVERLAY);
            pose.popPose();
         }
      }

      graphics.flush();
      pose.popPose();
      graphics.disableScissor();
   }

   public void render(GuiGraphics graphics, ItemStack stack, int left, int top, int right, int bottom) {
      this.spin();
      ItemRenderer items = Minecraft.getInstance().getItemRenderer();
      BakedModel model = items.getModel(stack, null, null, 0);
      float scale = Math.min(right - left, bottom - top) * 0.75F;
      PoseStack pose = graphics.pose();
      graphics.enableScissor(left, top, right, bottom);
      pose.pushPose();
      pose.translate((left + right) / 2.0F, (top + bottom) / 2.0F, 150.0F);
      pose.scale(scale, -scale, scale);
      pose.mulPose(Axis.XP.rotation(this.pitch - DEFAULT_PITCH));
      pose.mulPose(Axis.YP.rotation(this.yaw - DEFAULT_YAW));
      Lighting.setupFor3DItems();
      items.render(stack, ItemDisplayContext.GUI, false, pose, graphics.bufferSource(), 15728880, OverlayTexture.NO_OVERLAY, model);
      graphics.flush();
      pose.popPose();
      graphics.disableScissor();
   }

   private void spin() {
      long now = Util.getMillis();
      if (now - this.lastTouched > 3000L) {
         this.yaw = this.yaw + (float)(now - this.lastFrame) * 4.0E-4F;
      }

      this.lastFrame = now;
   }

   private static AABB layout(Block block, List<BlockState> states, List<BlockPos> offsets) {
      if (!(block instanceof DecoStructureBlock structure)) {
         states.add(block.defaultBlockState());
         offsets.add(BlockPos.ZERO);
         return new AABB(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
      } else {
         for (int cell = 0; cell < structure.decoShape().cellCount(); cell++) {
            states.add(structure.stateFor(Direction.NORTH, cell));
            offsets.add(structure.decoShape().offset(Direction.NORTH, cell));
         }

         return structure.decoShape().bounds(Direction.NORTH);
      }
   }

   private void renderAnimated(DecoBlock block, BlockState state, PoseStack pose, MultiBufferSource buffers) {
      if (this.animatedFor != block) {
         this.animatedFor = block;
         this.animatedFailed = false;
         this.animated = new AnimatedBlockEntity(block, BlockPos.ZERO, state);
      }

      if (!this.animatedFailed && this.animated != null) {
         try {
            Minecraft.getInstance().getBlockEntityRenderDispatcher().renderItem(this.animated, pose, buffers, 15728880, OverlayTexture.NO_OVERLAY);
         } catch (RuntimeException e) {
            LOGGER.warn("Could not preview {} in the workbench", block.name(), e);
            this.animatedFailed = true;
         }
      }
   }
}
