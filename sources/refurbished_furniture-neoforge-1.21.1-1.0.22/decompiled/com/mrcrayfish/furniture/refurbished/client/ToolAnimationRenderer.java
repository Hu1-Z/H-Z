package com.mrcrayfish.furniture.refurbished.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mrcrayfish.furniture.refurbished.core.ModItems;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;

public class ToolAnimationRenderer {
   private static ToolAnimationRenderer instance;
   private final Map<BlockPos, ToolAnimationRenderer.Animation> animationMap = new HashMap<>();

   public static ToolAnimationRenderer get() {
      if (instance == null) {
         instance = new ToolAnimationRenderer();
      }

      return instance;
   }

   private ToolAnimationRenderer() {
   }

   public void tick() {
      this.animationMap.entrySet().removeIf(entry -> {
         entry.getValue().tick();
         return entry.getValue().isFinished();
      });
   }

   public void render(Level level, PoseStack poseStack, BufferSource source, float partialTick) {
      this.animationMap.forEach((pos, animation) -> {
         int light = LevelRenderer.getLightColor(level, animation.pos);
         animation.render(level, poseStack, source, light, partialTick);
      });
   }

   public void playSpatulaAnimation(BlockPos dispenserPos, Direction direction) {
      this.animationMap.put(dispenserPos, new ToolAnimationRenderer.Animation(ToolAnimationRenderer.Tool.SPATULA, dispenserPos.relative(direction), direction));
   }

   public void playKnifeAnimation(BlockPos dispenserPos, Direction direction) {
      this.animationMap.put(dispenserPos, new ToolAnimationRenderer.Animation(ToolAnimationRenderer.Tool.KNIFE, dispenserPos.relative(direction), direction));
   }

   private static class Animation {
      private final ItemStack stack;
      private final ToolAnimationRenderer.Tool tool;
      private final BlockPos pos;
      private final Direction direction;
      private int time;

      public Animation(ToolAnimationRenderer.Tool tool, BlockPos pos, Direction direction) {
         this.stack = tool.stack.get();
         this.tool = tool;
         this.pos = pos;
         this.direction = direction;
      }

      private boolean isFinished() {
         return this.time >= this.tool.animationTime;
      }

      private void tick() {
         if (this.time < this.tool.animationTime) {
            this.time++;
         }
      }

      public void render(Level level, PoseStack poseStack, BufferSource source, int light, float partialTick) {
         poseStack.pushPose();
         poseStack.translate(this.pos.getX() + 0.5, this.pos.getY(), this.pos.getZ() + 0.5);
         poseStack.mulPose(Axis.YP.rotation((float) (-Math.PI / 2) * this.direction.get2DDataValue()));
         this.tool.transform.accept(poseStack, this.time + partialTick);
         Minecraft.getInstance()
            .getItemRenderer()
            .renderStatic(this.stack, ItemDisplayContext.NONE, light, OverlayTexture.NO_OVERLAY, poseStack, source, level, 0);
         poseStack.popPose();
      }
   }

   private enum Tool {
      SPATULA(() -> new ItemStack((ItemLike)ModItems.SPATULA.get()), 6, (poseStack, time) -> {
         poseStack.translate(0.0, 0.375, 0.0);
         poseStack.translate(-0.5, 0.0, -0.5);
         poseStack.mulPose(Axis.XP.rotation((float) (Math.PI / 4)));
         if (time >= 2.0F) {
            poseStack.mulPose(Axis.XN.rotation((float) (Math.PI / 4) * ((time - 2.0F) / 2.0F)));
         }

         poseStack.translate(0.5, 0.0, 0.5);
         poseStack.translate(0.0, 0.0, -0.5 + Mth.sin(time / 6.0F) * 0.375);
         poseStack.mulPose(Axis.XP.rotation((float) (Math.PI / 2)));
         poseStack.mulPose(Axis.ZP.rotation((float) (Math.PI / 4)));
         poseStack.scale(0.75F, 0.75F, 0.75F);
      }),
      KNIFE(() -> new ItemStack((ItemLike)ModItems.KNIFE.get()), 4, (poseStack, time) -> {
         poseStack.translate(0.0, 0.375, 0.0);
         poseStack.translate(-0.5, 0.0, -0.5);
         if (time >= 2.0F) {
            poseStack.mulPose(Axis.XP.rotation((float) (Math.PI / 4) * ((time - 2.0F) / 2.0F)));
         }

         poseStack.translate(0.5, 0.0, 0.5);
         poseStack.translate(0.0, 0.0, -0.5 + time / 4.0F * 0.375);
         poseStack.mulPose(Axis.XP.rotation((float) (Math.PI / 2)));
         poseStack.mulPose(Axis.YN.rotation((float) (Math.PI / 2)));
         poseStack.mulPose(Axis.ZP.rotation((float) (Math.PI / 4)));
         poseStack.scale(0.75F, 0.75F, 0.75F);
      });

      private final Supplier<ItemStack> stack;
      private final int animationTime;
      private final BiConsumer<PoseStack, Float> transform;

      Tool(Supplier<ItemStack> stack, int animationTime, BiConsumer<PoseStack, Float> transform) {
         this.stack = stack;
         this.animationTime = animationTime;
         this.transform = transform;
      }
   }
}
