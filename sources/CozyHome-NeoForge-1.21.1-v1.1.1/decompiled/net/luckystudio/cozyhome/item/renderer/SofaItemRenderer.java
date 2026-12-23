package net.luckystudio.cozyhome.item.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.luckystudio.cozyhome.block.custom.seatable.sofas.SofaBlock;
import net.luckystudio.cozyhome.block.custom.seatable.sofas.SofaBlockEntityRenderer;
import net.luckystudio.cozyhome.block.custom.seatable.sofas.SofaModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class SofaItemRenderer extends BlockEntityWithoutLevelRenderer {
   private final ModelPart sofa = SofaModel.getTexturedModelData().bakeRoot();

   public SofaItemRenderer() {
      super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
   }

   public void renderByItem(ItemStack stack, ItemDisplayContext mode, PoseStack matrices, MultiBufferSource vertexConsumers, int light, int overlay) {
      matrices.pushPose();
      int color = DyedItemColor.getOrDefault(stack, -17170434);
      matrices.translate(0.5, 1.125, 0.5);
      matrices.mulPose(Axis.XP.rotationDegrees(180.0F));
      matrices.scale(0.85F, 0.85F, 0.85F);
      Block block = Block.byItem(stack.getItem());
      BlockState blockState = block.defaultBlockState();
      SofaBlock.SofaType sofaType = ((SofaBlock)blockState.getBlock()).getSofaType();
      RenderType chairRenderLayer = SofaBlockEntityRenderer.getSofaRenderLayer(sofaType);
      VertexConsumer chairVertexConsumer = vertexConsumers.getBuffer(chairRenderLayer);
      this.sofa.render(matrices, chairVertexConsumer, light, overlay, color);
      matrices.popPose();
   }
}
