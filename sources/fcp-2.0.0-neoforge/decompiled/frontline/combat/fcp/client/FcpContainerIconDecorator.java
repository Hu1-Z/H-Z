package frontline.combat.fcp.client;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.IItemDecorator;

public class FcpContainerIconDecorator implements IItemDecorator {
   public boolean render(GuiGraphics guiGraphics, Font font, ItemStack stack, int xOffset, int yOffset) {
      ResourceLocation icon = FcpContainerIcon.getIcon(stack);
      if (icon == null) {
         return false;
      }

      guiGraphics.pose().pushPose();
      guiGraphics.pose().translate(0.0, 0.0, 200.0);
      guiGraphics.blit(icon, xOffset, yOffset, 0.0F, 0.0F, 16, 16, 16, 16);
      guiGraphics.pose().popPose();
      return true;
   }
}
