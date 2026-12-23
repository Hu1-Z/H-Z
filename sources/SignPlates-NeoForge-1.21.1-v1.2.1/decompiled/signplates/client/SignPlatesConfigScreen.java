package signplates.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import signplates.SignPlatesConfig;

public final class SignPlatesConfigScreen extends Screen {
   private final Screen parent;
   private Button tooltips;
   private Button theme;

   public SignPlatesConfigScreen(Screen parent) {
      super(Component.literal("Sign Plates Configuration"));
      this.parent = parent;
   }

   protected void init() {
      int x = this.width / 2 - 110;
      int y = Math.max(55, this.height / 2 - 30);
      this.tooltips = (Button)this.addRenderableWidget(Button.builder(this.tooltipLabel(), b -> {
         SignPlatesConfig.setShowTooltips(!SignPlatesConfig.showTooltips());
         b.setMessage(this.tooltipLabel());
      }).bounds(x, y, 220, 20).build());
      this.tooltips.setTooltip(Tooltip.create(Component.literal("Show the Shift hint and extra plate instructions.")));
      this.theme = (Button)this.addRenderableWidget(Button.builder(this.themeLabel(), b -> {
         SignPlatesConfig.setVanillaGui(!SignPlatesConfig.vanillaGui());
         b.setMessage(this.themeLabel());
      }).bounds(x, y + 26, 220, 20).build());
      this.theme
         .setTooltip(
            Tooltip.create(
               Component.literal("Vanilla uses classic Minecraft panels. Dark keeps the original designer appearance. This setting only affects your client.")
            )
         );
      this.addRenderableWidget(Button.builder(Component.literal("Reset to Defaults"), b -> {
         SignPlatesConfig.setShowTooltips(true);
         SignPlatesConfig.setVanillaGui(true);
         this.tooltips.setMessage(this.tooltipLabel());
         this.theme.setMessage(this.themeLabel());
      }).bounds(x, y + 56, 108, 20).build());
      this.addRenderableWidget(Button.builder(Component.literal("Done"), b -> this.onClose()).bounds(x + 112, y + 56, 108, 20).build());
   }

   private Component tooltipLabel() {
      return Component.literal("Item Tooltips: " + (SignPlatesConfig.showTooltips() ? "ON" : "OFF"));
   }

   private Component themeLabel() {
      return Component.literal("Designer Theme: " + (SignPlatesConfig.vanillaGui() ? "Vanilla" : "Dark"));
   }

   public void onClose() {
      SignPlatesConfig.save();
      this.minecraft.setScreen(this.parent);
   }

   public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
      this.renderBackground(g, mouseX, mouseY, delta);
      super.render(g, mouseX, mouseY, delta);
      g.drawCenteredString(this.font, this.title, this.width / 2, Math.max(20, this.height / 2 - 77), -1);
      g.drawCenteredString(this.font, "Client-side settings", this.width / 2, Math.max(36, this.height / 2 - 57), -5197648);
   }
}
