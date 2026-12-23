package net.mcreator.createstuffadditions.item.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.simibubi.create.foundation.item.render.CustomRenderedItemModel;
import com.simibubi.create.foundation.item.render.CustomRenderedItemModelRenderer;
import com.simibubi.create.foundation.item.render.PartialItemModelRenderer;
import net.mcreator.createstuffadditions.network.CreateSaModVariables;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities.FluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;
import org.joml.Matrix4f;

public class SteamBarItemRenderer extends CustomRenderedItemModelRenderer {
   public void renderItem(
      ItemStack stack,
      CustomRenderedItemModel model,
      PartialItemModelRenderer renderer,
      ItemDisplayContext transformType,
      PoseStack ms,
      MultiBufferSource buffer,
      int light,
      int overlay
   ) {
      this.render(stack, model, renderer, transformType, ms, buffer, light, overlay);
   }

   public static void renderBars(ItemStack stack, PoseStack ms, MultiBufferSource buffer, int light) {
      Minecraft mc = Minecraft.getInstance();
      LocalPlayer player = mc.player;
      float fuel = 0.0F;
      float water = 0.0F;
      IFluidHandlerItem handler = (IFluidHandlerItem)stack.getCapability(FluidHandler.ITEM);
      if (handler != null) {
         fuel = Math.round(handler.getFluidInTank(0).getAmount() * 0.1F);
         water = Math.round(handler.getFluidInTank(1).getAmount() * 0.1F);
      }

      float max = (float)CreateSaModVariables.MapVariables.get(player.level()).gadgetCapacity;
      float fuelRatio = Mth.clamp(fuel / max, 0.0F, 1.0F);
      float waterRatio = Mth.clamp(water / max, 0.0F, 1.0F);
      ms.pushPose();
      ms.translate(0.0F, 0.0F, 1.0F);
      ms.scale(0.0625F, 0.0625F, -0.0625F);
      drawVanillaBar(ms, buffer, -6.0F, -5.0F, fuelRatio, 16099696);
      drawVanillaBar(ms, buffer, -6.0F, -7.0F, waterRatio, 8361684);
      ms.popPose();
   }

   protected void render(
      ItemStack stack,
      CustomRenderedItemModel model,
      PartialItemModelRenderer renderer,
      ItemDisplayContext transformType,
      PoseStack ms,
      MultiBufferSource buffer,
      int light,
      int overlay
   ) {
      Minecraft mc = Minecraft.getInstance();
      ItemRenderer itemRenderer = mc.getItemRenderer();
      renderer.render(model.getOriginalModel(), light);
      if (transformType == ItemDisplayContext.GUI) {
         renderBars(stack, ms, buffer, light);
      }
   }

   private static void drawVanillaBar(PoseStack poseStack, MultiBufferSource buffer, float x, float y, float ratio, int color) {
      ratio = Mth.clamp(ratio, 0.0F, 1.0F);
      float width = 13.0F;
      float height = 2.0F;
      float filled = Mth.floor(width * ratio);
      Matrix4f matrix = poseStack.last().pose();
      VertexConsumer vc = buffer.getBuffer(RenderType.debugQuads());
      addQuad(vc, matrix, x, y, x + width, y + height, 0.0F, 0, 0, 0, 255);
      int r = color >> 16 & 0xFF;
      int g = color >> 8 & 0xFF;
      int b = color & 0xFF;
      addQuad(vc, matrix, x, y + height * 0.5F, x + filled, y + height, -0.5F, r, g, b, 255);
   }

   private static void addQuad(VertexConsumer vc, Matrix4f matrix, float x1, float y1, float x2, float y2, float z, int r, int g, int b, int a) {
      vc.addVertex(matrix, x1, y1, z).setColor(r, g, b, a);
      vc.addVertex(matrix, x2, y1, z).setColor(r, g, b, a);
      vc.addVertex(matrix, x2, y2, z).setColor(r, g, b, a);
      vc.addVertex(matrix, x1, y2, z).setColor(r, g, b, a);
   }
}
