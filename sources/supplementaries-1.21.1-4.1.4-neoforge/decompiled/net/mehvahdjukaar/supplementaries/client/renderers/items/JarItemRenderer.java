package net.mehvahdjukaar.supplementaries.client.renderers.items;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Iterator;
import net.mehvahdjukaar.supplementaries.client.renderers.tiles.JarBlockTileRenderer;
import net.mehvahdjukaar.supplementaries.common.items.components.SoftFluidTankView;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.mehvahdjukaar.supplementaries.reg.ModComponents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

public class JarItemRenderer extends CageItemRenderer {
   private static final RandomSource RAND = RandomSource.createNewThreadLocalInstance();

   private static float getVisualHeight(float count, float maxHeight) {
      return maxHeight * count / CommonConfigs.Functional.JAR_CAPACITY.get().intValue();
   }

   @Override
   public void renderContent(ItemStack stack, ItemDisplayContext transformType, PoseStack poseStack, MultiBufferSource buffer, int light, int overlay) {
      super.renderContent(stack, transformType, poseStack, buffer, light, overlay);
      SoftFluidTankView fluidContent = (SoftFluidTankView)stack.get(ModComponents.SOFT_FLUID_CONTENT.get());
      if (fluidContent != null && !fluidContent.isEmpty()) {
         int count = fluidContent.getCount();
         if (count != 0) {
            int color = fluidContent.getFlowingColor(Minecraft.getInstance().level);
            JarBlockTileRenderer.renderFluid(
               getVisualHeight(count, 1.0F), color, 0, fluidContent.getFluid().getStillTexture(), poseStack, buffer, light, overlay
            );
         }
      }

      ItemContainerContents content = (ItemContainerContents)stack.get(DataComponents.CONTAINER);
      if (content != null) {
         RAND.setSeed(420L);
         Iterator<ItemStack> items = content.nonEmptyItems().iterator();
         JarBlockTileRenderer.renderCookies(
            Minecraft.getInstance().getItemRenderer(), poseStack, buffer, RAND, light, overlay, () -> items.hasNext() ? items.next() : ItemStack.EMPTY
         );
      }
   }
}
