package com.concorddeco.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent.Init.Post;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.ModConfigSpec.BooleanValue;

@EventBusSubscriber(modid = "concord_deco", value = Dist.CLIENT)
public class ModSettingsScreen extends Screen {
   private final Screen parent;

   public ModSettingsScreen(Screen parent) {
      super(Component.translatable("options.concord_deco.title"));
      this.parent = parent;
   }

   public static void register(ModContainer container) {
      container.registerExtensionPoint(IConfigScreenFactory.class, (IConfigScreenFactory)(modContainer, parent) -> new ModSettingsScreen(parent));
   }

   @SubscribeEvent
   public static void onScreenInit(Post event) {
      if (event.getScreen() instanceof OptionsScreen options) {
         Button var6 = null;

         for (GuiEventListener listener : event.getListenersList()) {
            if (listener instanceof Button button && button.getMessage().equals(CommonComponents.GUI_DONE)) {
               var6 = button;
            }
         }

         Button open = Button.builder(
               Component.translatable("options.concord_deco.button"), buttonx -> Minecraft.getInstance().setScreen(new ModSettingsScreen(options))
            )
            .width(150)
            .build();
         if (var6 != null) {
            int middle = var6.getX() + var6.getWidth() / 2;
            open.setPosition(middle - 155, var6.getY());
            var6.setWidth(150);
            var6.setX(middle + 5);
         } else {
            open.setPosition(5, 5);
         }

         event.addListener(open);
      }
   }

   protected void init() {
      int left = this.width / 2 - 155;
      int top = this.height / 6;
      this.addRenderableWidget(
         (CycleButton)withTooltip(
            CycleButton.onOffBuilder((Boolean)ClientConfig.SHADERS.get())
               .create(left, top, 310, 20, Component.translatable("options.concord_deco.shaders"), (button, on) -> {
                  ClientConfig.SHADERS.set(on);
                  ClientConfig.SHADERS.save();
               }),
            "options.concord_deco.shaders.tooltip"
         )
      );
      this.addRenderableWidget(toggle(ClientConfig.IMPACT_CRACKS, left, top + 24, "options.concord_deco.impact_cracks"));
      this.addRenderableWidget(toggle(ClientConfig.IMPACT_SMOKE, left, top + 48, "options.concord_deco.impact_smoke"));
      this.addRenderableWidget(
         Button.builder(CommonComponents.GUI_DONE, button -> this.onClose()).bounds(this.width / 2 - 100, this.height / 6 + 168, 200, 20).build()
      );
   }

   private static CycleButton<Boolean> toggle(BooleanValue value, int left, int top, String key) {
      return withTooltip(CycleButton.onOffBuilder((Boolean)value.get()).create(left, top, 310, 20, Component.translatable(key), (button, on) -> {
         value.set(on);
         value.save();
      }), key + ".tooltip");
   }

   private static <T extends AbstractWidget> T withTooltip(T widget, String key) {
      widget.setTooltip(Tooltip.create(Component.translatable(key)));
      return widget;
   }

   public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
   }

   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      super.renderBackground(graphics, mouseX, mouseY, partialTick);
      graphics.drawCenteredString(this.font, this.title, this.width / 2, 15, 16777215);
      super.render(graphics, mouseX, mouseY, partialTick);
   }

   public void onClose() {
      if (this.minecraft != null) {
         this.minecraft.setScreen(this.parent);
      }
   }
}
