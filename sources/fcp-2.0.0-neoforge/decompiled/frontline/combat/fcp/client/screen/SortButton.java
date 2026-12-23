package frontline.combat.fcp.client.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class SortButton extends AbstractButton {
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("fcp", "textures/gui/vehicle_inventory.png");
   private static final int TEX_W = 512;
   private static final int TEX_H = 512;
   private static final int SPRITE = 14;
   private static final int U_NORMAL = 430;
   private static final int U_HOVER = 446;
   private static final int V = 0;
   private final Runnable onPress;

   public SortButton(int x, int y, Runnable onPress) {
      super(x, y, 14, 14, Component.translatable("gui.fcp.sort"));
      this.onPress = onPress;
   }

   public void onPress() {
      this.onPress.run();
   }

   protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      int u = this.isHoveredOrFocused() ? 446 : 430;
      graphics.blit(TEXTURE, this.getX(), this.getY(), u, 0.0F, 14, 14, 512, 512);
   }

   protected void updateWidgetNarration(NarrationElementOutput output) {
      this.defaultButtonNarrationText(output);
   }
}
