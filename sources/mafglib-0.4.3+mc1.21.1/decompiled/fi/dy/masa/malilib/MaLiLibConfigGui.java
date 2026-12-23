package fi.dy.masa.malilib;

import com.google.common.collect.ImmutableList;
import fi.dy.masa.malilib.config.IConfigBase;
import fi.dy.masa.malilib.config.options.BooleanHotkeyGuiWrapper;
import fi.dy.masa.malilib.gui.GuiConfigsBase;
import fi.dy.masa.malilib.gui.button.ButtonBase;
import fi.dy.masa.malilib.gui.button.ButtonGeneric;
import fi.dy.masa.malilib.gui.button.IButtonActionListener;
import fi.dy.masa.malilib.test.ConfigTestEnum;
import fi.dy.masa.malilib.util.StringUtils;
import java.util.Collections;
import java.util.List;

public class MaLiLibConfigGui extends GuiConfigsBase {
   private static MaLiLibConfigGui.ConfigGuiTab tab = MaLiLibConfigGui.ConfigGuiTab.GENERIC;
   public static ImmutableList<ConfigTestEnum> TEST_ENUM_LIST = ConfigTestEnum.VALUES;

   public MaLiLibConfigGui() {
      super(10, 50, "malilib", null, "malilib.gui.title.configs", String.format("%s", MaLiLibReference.MOD_VERSION));
   }

   @Override
   public void initGui() {
      super.initGui();
      this.clearOptions();
      int x = 10;
      int y = 26;

      for (MaLiLibConfigGui.ConfigGuiTab tab : MaLiLibConfigGui.ConfigGuiTab.values()) {
         if (tab != MaLiLibConfigGui.ConfigGuiTab.TEST && tab != MaLiLibConfigGui.ConfigGuiTab.TEST_ENUM && tab != MaLiLibConfigGui.ConfigGuiTab.EXPERIMENTAL) {
            x += this.createButton(x, y, -1, tab) + 2;
         }
      }
   }

   private int createButton(int x, int y, int width, MaLiLibConfigGui.ConfigGuiTab tab) {
      ButtonGeneric button = new ButtonGeneric(x, y, width, 20, tab.getDisplayName());
      button.setEnabled(MaLiLibConfigGui.tab != tab);
      this.addButton(button, new MaLiLibConfigGui.ButtonListener(tab, this));
      return button.getWidth();
   }

   @Override
   protected int getConfigWidth() {
      MaLiLibConfigGui.ConfigGuiTab tab = MaLiLibConfigGui.tab;
      return tab == MaLiLibConfigGui.ConfigGuiTab.GENERIC ? 200 : super.getConfigWidth();
   }

   @Override
   public List<GuiConfigsBase.ConfigOptionWrapper> getConfigs() {
      MaLiLibConfigGui.ConfigGuiTab tab = MaLiLibConfigGui.tab;
      List<? extends IConfigBase> configs;
      if (tab == MaLiLibConfigGui.ConfigGuiTab.GENERIC) {
         configs = MaLiLibConfigs.Generic.OPTIONS;
      } else {
         if (tab != MaLiLibConfigGui.ConfigGuiTab.DEBUG) {
            if (tab == MaLiLibConfigGui.ConfigGuiTab.TEST) {
            }

            if (tab == MaLiLibConfigGui.ConfigGuiTab.TEST_ENUM) {
            }

            if (tab == MaLiLibConfigGui.ConfigGuiTab.EXPERIMENTAL) {
            }

            return Collections.emptyList();
         }

         configs = MaLiLibConfigs.Debug.OPTIONS;
      }

      return GuiConfigsBase.ConfigOptionWrapper.createFor(configs);
   }

   protected BooleanHotkeyGuiWrapper wrapConfig(ConfigTestEnum config) {
      return new BooleanHotkeyGuiWrapper(config.getName(), config, config.getKeybind());
   }

   private static class ButtonListener implements IButtonActionListener {
      private final MaLiLibConfigGui parent;
      private final MaLiLibConfigGui.ConfigGuiTab tab;

      public ButtonListener(MaLiLibConfigGui.ConfigGuiTab tab, MaLiLibConfigGui parent) {
         this.tab = tab;
         this.parent = parent;
      }

      @Override
      public void actionPerformedWithButton(ButtonBase button, int mouseButton) {
         tab = this.tab;
         this.parent.reCreateListWidget();
         this.parent.getListWidget().resetScrollbarPosition();
         this.parent.initGui();
      }
   }

   public enum ConfigGuiTab {
      GENERIC("malilib.gui.title.generic"),
      DEBUG("malilib.gui.title.debug"),
      TEST("malilib.gui.title.test"),
      TEST_ENUM("malilib.gui.title.test_enum"),
      EXPERIMENTAL("malilib.gui.title.experimental");

      private final String translationKey;

      ConfigGuiTab(String translationKey) {
         this.translationKey = translationKey;
      }

      public String getDisplayName() {
         return StringUtils.translate(this.translationKey);
      }
   }
}
