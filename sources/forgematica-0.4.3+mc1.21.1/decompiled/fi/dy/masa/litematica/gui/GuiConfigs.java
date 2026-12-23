package fi.dy.masa.litematica.gui;

import fi.dy.masa.litematica.Reference;
import fi.dy.masa.litematica.config.Configs;
import fi.dy.masa.litematica.config.Hotkeys;
import fi.dy.masa.litematica.data.DataManager;
import fi.dy.masa.litematica.util.SchematicWorldRefresher;
import fi.dy.masa.malilib.config.IConfigBase;
import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.gui.GuiConfigsBase;
import fi.dy.masa.malilib.gui.GuiConfigsBase.ConfigOptionWrapper;
import fi.dy.masa.malilib.gui.button.ButtonBase;
import fi.dy.masa.malilib.gui.button.ButtonGeneric;
import fi.dy.masa.malilib.gui.button.IButtonActionListener;
import fi.dy.masa.malilib.gui.widgets.WidgetListConfigOptions;
import fi.dy.masa.malilib.util.StringUtils;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class GuiConfigs extends GuiConfigsBase {
   public GuiConfigs() {
      super(10, 50, "litematica", null, "litematica.gui.title.configs", new Object[]{String.format("%s", Reference.MOD_VERSION)});
   }

   public void initGui() {
      super.initGui();
      this.clearOptions();
      if (DataManager.getConfigGuiTab() == GuiConfigs.ConfigGuiTab.RENDER_LAYERS) {
         GuiBase.openGui(new GuiRenderLayer());
      } else {
         int x = 10;
         int y = 26;
         x += this.createButton(x, y, -1, GuiConfigs.ConfigGuiTab.GENERIC);
         x += this.createButton(x, y, -1, GuiConfigs.ConfigGuiTab.INFO_OVERLAYS);
         x += this.createButton(x, y, -1, GuiConfigs.ConfigGuiTab.VISUALS);
         x += this.createButton(x, y, -1, GuiConfigs.ConfigGuiTab.COLORS);
         x += this.createButton(x, y, -1, GuiConfigs.ConfigGuiTab.HOTKEYS);
         x += this.createButton(x, y, -1, GuiConfigs.ConfigGuiTab.RENDER_LAYERS);
      }
   }

   private int createButton(int x, int y, int width, GuiConfigs.ConfigGuiTab tab) {
      ButtonGeneric button = new ButtonGeneric(x, y, width, 20, tab.getDisplayName(), new String[0]);
      button.setEnabled(DataManager.getConfigGuiTab() != tab);
      this.addButton(button, new GuiConfigs.ButtonListener(tab, this));
      return button.getWidth() + 2;
   }

   protected int getConfigWidth() {
      GuiConfigs.ConfigGuiTab tab = DataManager.getConfigGuiTab();
      if (tab == GuiConfigs.ConfigGuiTab.GENERIC || tab == GuiConfigs.ConfigGuiTab.INFO_OVERLAYS || tab == GuiConfigs.ConfigGuiTab.VISUALS) {
         return 140;
      } else {
         return tab == GuiConfigs.ConfigGuiTab.COLORS ? 100 : super.getConfigWidth();
      }
   }

   protected boolean useKeybindSearch() {
      return DataManager.getConfigGuiTab() == GuiConfigs.ConfigGuiTab.HOTKEYS;
   }

   public List<ConfigOptionWrapper> getConfigs() {
      GuiConfigs.ConfigGuiTab tab = DataManager.getConfigGuiTab();

      List<? extends IConfigBase> configs = (List<? extends IConfigBase>)(switch (tab) {
         case GENERIC -> Configs.Generic.OPTIONS;
         case INFO_OVERLAYS -> Configs.InfoOverlays.OPTIONS;
         case VISUALS -> Configs.Visuals.OPTIONS;
         case COLORS -> Configs.Colors.OPTIONS;
         case HOTKEYS -> Hotkeys.HOTKEY_LIST;
         case RENDER_LAYERS -> Collections.emptyList();
      });
      return ConfigOptionWrapper.createFor(configs);
   }

   protected void onSettingsChanged() {
      super.onSettingsChanged();
      SchematicWorldRefresher.INSTANCE.updateAll();
   }

   private record ButtonListener(GuiConfigs.ConfigGuiTab tab, GuiConfigs parent) implements IButtonActionListener {
      public void actionPerformedWithButton(ButtonBase button, int mouseButton) {
         DataManager.setConfigGuiTab(this.tab);
         if (this.tab != GuiConfigs.ConfigGuiTab.RENDER_LAYERS) {
            this.parent.reCreateListWidget();
            ((WidgetListConfigOptions)Objects.requireNonNull((WidgetListConfigOptions)this.parent.getListWidget())).resetScrollbarPosition();
            this.parent.initGui();
         } else {
            GuiBase.openGui(new GuiRenderLayer());
         }
      }
   }

   public enum ConfigGuiTab {
      GENERIC("litematica.gui.button.config_gui.generic"),
      INFO_OVERLAYS("litematica.gui.button.config_gui.info_overlays"),
      VISUALS("litematica.gui.button.config_gui.visuals"),
      COLORS("litematica.gui.button.config_gui.colors"),
      HOTKEYS("litematica.gui.button.config_gui.hotkeys"),
      RENDER_LAYERS("litematica.gui.button.config_gui.render_layers");

      private final String translationKey;

      ConfigGuiTab(String translationKey) {
         this.translationKey = translationKey;
      }

      public String getDisplayName() {
         return StringUtils.translate(this.translationKey, new Object[0]);
      }
   }
}
