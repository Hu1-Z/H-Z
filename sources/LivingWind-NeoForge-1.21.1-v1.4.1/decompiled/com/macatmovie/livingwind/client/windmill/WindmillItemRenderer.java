package com.macatmovie.livingwind.client.windmill;

import com.macatmovie.livingwind.block.WindmillBlock;
import com.macatmovie.livingwind.registry.ModBlocks;
import com.macatmovie.livingwind.registry.ModItems;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public final class WindmillItemRenderer extends BlockEntityWithoutLevelRenderer {
   public WindmillItemRenderer() {
      super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
   }

   public void renderByItem(ItemStack item, ItemDisplayContext context, PoseStack stack, MultiBufferSource buffers, int light, int overlay) {
      boolean redstone = item.is((Item)ModItems.REDSTONE_WINDMILL.get());
      stack.pushPose();
      float scale;
      float centerY;
      switch (context) {
         case GUI:
            scale = 0.48F;
            centerY = 0.56F;
            break;
         case FIRST_PERSON_LEFT_HAND:
         case FIRST_PERSON_RIGHT_HAND:
            scale = 0.56F;
            centerY = 0.65F;
            break;
         case THIRD_PERSON_LEFT_HAND:
         case THIRD_PERSON_RIGHT_HAND:
            scale = 0.53F;
            centerY = 0.56F;
            break;
         case GROUND:
            scale = 0.4F;
            centerY = 0.48F;
            break;
         case FIXED:
            scale = 0.55F;
            centerY = 0.53F;
            break;
         default:
            scale = 0.53F;
            centerY = 0.54F;
      }

      stack.translate(0.5F, centerY, 0.5F);
      stack.scale(scale, scale, scale);
      stack.translate(-0.5F, -1.1F, -0.5F);
      Minecraft.getInstance()
         .getBlockRenderer()
         .renderSingleBlock(
            redstone ? ((WindmillBlock)ModBlocks.REDSTONE_WINDMILL.get()).defaultBlockState() : ((WindmillBlock)ModBlocks.WINDMILL.get()).defaultBlockState(),
            stack,
            buffers,
            light,
            overlay
         );
      WindmillRenderer.renderHead(stack, buffers, light, overlay, 25.0F, 0.0F);
      stack.popPose();
   }
}
