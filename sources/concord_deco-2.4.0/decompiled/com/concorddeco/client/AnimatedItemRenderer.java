package com.concorddeco.client;

import com.concorddeco.block.entity.AnimatedBlockEntity;
import com.concorddeco.init.DecoBlock;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class AnimatedItemRenderer extends BlockEntityWithoutLevelRenderer {
   private final DecoBlock definition;
   private AnimatedBlockEntity entity;

   public AnimatedItemRenderer(DecoBlock definition) {
      super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
      this.definition = definition;
   }

   public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
      if (this.entity == null) {
         this.entity = this.definition.newAnimatedEntity(BlockPos.ZERO, this.definition.get().defaultBlockState());
      }

      Minecraft.getInstance().getBlockEntityRenderDispatcher().renderItem(this.entity, pose, buffers, light, overlay);
   }
}
