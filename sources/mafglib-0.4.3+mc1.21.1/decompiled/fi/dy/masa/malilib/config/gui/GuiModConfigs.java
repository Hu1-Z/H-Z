package fi.dy.masa.malilib.config.gui;

import fi.dy.masa.malilib.config.IConfigBase;
import fi.dy.masa.malilib.gui.GuiConfigsBase;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;

public class GuiModConfigs extends GuiConfigsBase {
   protected final List<GuiConfigsBase.ConfigOptionWrapper> configs;

   public GuiModConfigs(String modId, List<? extends IConfigBase> configs, String titleKey, Object... args) {
      this(modId, GuiConfigsBase.ConfigOptionWrapper.createFor(configs), false, titleKey, args);
   }

   public GuiModConfigs(String modId, List<GuiConfigsBase.ConfigOptionWrapper> wrappers, boolean unused, String titleKey, Object... args) {
      super(10, 0, modId, null, titleKey, args);
      this.configs = wrappers;
   }

   @Override
   protected int getBrowserHeight() {
      return this.height - 70;
   }

   @Override
   public List<GuiConfigsBase.ConfigOptionWrapper> getConfigs() {
      return this.configs;
   }

   @Override
   protected void drawTitle(GuiGraphics drawContext, int mouseX, int mouseY, float partialTicks) {
   }
}
