package net.mehvahdjukaar.supplementaries.integration.platform;

import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.mehvahdjukaar.supplementaries.common.inventories.VariableSizeContainerMenu;
import net.mehvahdjukaar.supplementaries.common.items.tooltip_components.InventoryViewTooltip;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import org.violetmoon.quark.base.Quark;
import org.violetmoon.quark.content.client.module.ChestSearchingModule;
import org.violetmoon.quark.content.client.module.ImprovedTooltipsModule;
import org.violetmoon.quark.content.client.tooltip.ShulkerBoxTooltips.ShulkerComponent;

public class InventoryTooltipComponent implements ClientTooltipComponent {
   private static final int CORNER = 5;
   private static final int BUFFER = 1;
   private static final int EDGE = 18;
   private final NonNullList<ItemStack> items;
   private final int[] dimensions;
   private final int size;
   private final int color;
   protected ChestSearchingModule module = (ChestSearchingModule)Quark.ZETA.modules.get(ChestSearchingModule.class);

   public InventoryTooltipComponent(InventoryViewTooltip tooltip) {
      ItemContainerContents contents = tooltip.contents();
      this.size = tooltip.size();
      this.color = ImprovedTooltipsModule.shulkerBoxUseColors && tooltip.color() != null ? tooltip.color().getTextureDiffuseColor() : -1;
      this.dimensions = VariableSizeContainerMenu.getRatio(this.size);
      this.items = NonNullList.withSize(this.size, ItemStack.EMPTY);
      contents.copyInto(this.items);
   }

   public void renderImage(Font font, int tooltipX, int tooltipY, GuiGraphics graphics) {
      Minecraft mc = Minecraft.getInstance();
      int currentX = tooltipX;
      int texWidth = 10 + 18 * this.dimensions[0];
      int right = currentX + texWidth;
      Window window = mc.getWindow();
      if (right > window.getGuiScaledWidth()) {
         currentX -= right - window.getGuiScaledWidth();
      }

      PoseStack pose = graphics.pose();
      pose.pushPose();
      pose.translate(0.0, 0.0, 700.0);
      ShulkerComponent.renderTooltipBackground(graphics, mc, pose, currentX, tooltipY, this.dimensions[0], this.dimensions[1], this.color);

      for (int i = 0; i < this.size; i++) {
         ItemStack itemstack = (ItemStack)this.items.get(i);
         int xp = currentX + 6 + i % this.dimensions[0] * 18;
         int yp = tooltipY + 6 + i / this.dimensions[0] * 18;
         if (!itemstack.isEmpty()) {
            graphics.renderFakeItem(itemstack, xp, yp);
            graphics.renderItemDecorations(mc.font, itemstack, xp, yp);
         }

         if (!this.module.namesMatch(itemstack)) {
            RenderSystem.disableDepthTest();
            graphics.fill(xp, yp, xp + 16, yp + 16, -1442840576);
         }
      }

      pose.popPose();
   }

   public int getHeight() {
      return 10 + 18 * this.dimensions[1] + 1;
   }

   public int getWidth(Font font) {
      return 10 + 18 * this.dimensions[0];
   }
}
