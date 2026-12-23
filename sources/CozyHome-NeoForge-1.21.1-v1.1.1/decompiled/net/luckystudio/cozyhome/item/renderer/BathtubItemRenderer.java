package net.luckystudio.cozyhome.item.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.luckystudio.cozyhome.block.util.ModProperties;
import net.luckystudio.cozyhome.block.util.enums.DoubleLongPart;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public class BathtubItemRenderer extends BlockEntityWithoutLevelRenderer {
   public BathtubItemRenderer() {
      super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
   }

   public void renderByItem(ItemStack stack, ItemDisplayContext mode, PoseStack matrices, MultiBufferSource vertexConsumers, int light, int overlay) {
      matrices.pushPose();
      matrices.translate(0.0F, 0.0F, 0.0F);
      Block block = Block.byItem(stack.getItem());
      BlockState frontState = (BlockState)((BlockState)block.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH))
         .setValue(ModProperties.DOUBLE_LONG_PART, DoubleLongPart.FRONT);
      BlockState backState = (BlockState)((BlockState)block.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH))
         .setValue(ModProperties.DOUBLE_LONG_PART, DoubleLongPart.BACK);
      matrices.translate(0.0F, 0.0F, 0.0F);
      Minecraft.getInstance().getBlockRenderer().renderSingleBlock(backState, matrices, vertexConsumers, light, overlay);
      matrices.translate(0.0F, 0.0F, -1.0F);
      Minecraft.getInstance().getBlockRenderer().renderSingleBlock(frontState, matrices, vertexConsumers, light, overlay);
      matrices.popPose();
   }
}
