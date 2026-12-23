package com.concorddeco.client;

import com.concorddeco.block.PaintableBlock;
import com.concorddeco.block.PeriscopePartBlock;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.RenderTypeHelper;
import net.neoforged.neoforge.client.model.data.ModelData;

public final class PaintedBlocks {
   private static final Direction[] SIDES = new Direction[]{
      null, Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST
   };

   private PaintedBlocks() {
   }

   public static int blockColor(BlockState state, int tintIndex) {
      PaintableBlock.Part part = PaintableBlock.Part.byIndex(tintIndex);
      return part != null && state.hasProperty(part.property()) ? PaintableBlock.tint((DyeColor)state.getValue(part.property())) : -1;
   }

   public static int itemColor(ItemStack stack, int tintIndex) {
      PaintableBlock.Part part = PaintableBlock.Part.byIndex(tintIndex);
      return part == null ? -1 : PaintableBlock.tint(PaintableBlock.colorOf(stack, part));
   }

   public static void renderSingleBlock(BlockState state, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
      Minecraft minecraft = Minecraft.getInstance();
      if (state.getBlock() instanceof PeriscopePartBlock) {
         PeriscopeRenderer.renderModel(state, pose, buffers, light, overlay, RandomSource.create());
      } else if (!(state.getBlock() instanceof PaintableBlock)) {
         minecraft.getBlockRenderer().renderSingleBlock(state, pose, buffers, light, overlay, ModelData.EMPTY, null);
      } else {
         BakedModel model = minecraft.getBlockRenderer().getBlockModel(state);
         RandomSource random = RandomSource.create();
         random.setSeed(42L);

         for (RenderType type : model.getRenderTypes(state, random, ModelData.EMPTY)) {
            VertexConsumer consumer = buffers.getBuffer(RenderTypeHelper.getEntityRenderType(type, false));

            for (Direction side : SIDES) {
               random.setSeed(42L);

               for (BakedQuad quad : model.getQuads(state, side, random, ModelData.EMPTY, type)) {
                  int color = quad.isTinted() ? blockColor(state, quad.getTintIndex()) : -1;
                  float red = color == -1 ? 1.0F : (color >> 16 & 0xFF) / 255.0F;
                  float green = color == -1 ? 1.0F : (color >> 8 & 0xFF) / 255.0F;
                  float blue = color == -1 ? 1.0F : (color & 0xFF) / 255.0F;
                  consumer.putBulkData(pose.last(), quad, red, green, blue, 1.0F, light, overlay);
               }
            }
         }
      }
   }
}
