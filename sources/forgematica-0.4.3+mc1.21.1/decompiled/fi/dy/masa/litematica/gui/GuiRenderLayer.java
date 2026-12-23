package fi.dy.masa.litematica.gui;

import fi.dy.masa.litematica.data.DataManager;
import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.gui.GuiRenderLayerEditBase;
import fi.dy.masa.malilib.gui.GuiRenderLayerEditBase.RangeHotkeyListener;
import fi.dy.masa.malilib.gui.button.ButtonBase;
import fi.dy.masa.malilib.gui.button.ButtonGeneric;
import fi.dy.masa.malilib.gui.button.IButtonActionListener;
import fi.dy.masa.malilib.gui.interfaces.IGuiIcon;
import fi.dy.masa.malilib.gui.widgets.WidgetCheckBox;
import fi.dy.masa.malilib.util.LayerRange;
import fi.dy.masa.malilib.util.StringUtils;

public class GuiRenderLayer extends GuiRenderLayerEditBase {
   public void initGui() {
      super.initGui();
      int x = 10;
      int y = 26;
      x += this.createTabButton(x, y, -1, GuiConfigs.ConfigGuiTab.GENERIC);
      x += this.createTabButton(x, y, -1, GuiConfigs.ConfigGuiTab.INFO_OVERLAYS);
      x += this.createTabButton(x, y, -1, GuiConfigs.ConfigGuiTab.VISUALS);
      x += this.createTabButton(x, y, -1, GuiConfigs.ConfigGuiTab.COLORS);
      x += this.createTabButton(x, y, -1, GuiConfigs.ConfigGuiTab.HOTKEYS);
      x += this.createTabButton(x, y, -1, GuiConfigs.ConfigGuiTab.RENDER_LAYERS);
      int var9 = 10;
      int var10 = 60;
      this.createLayerEditControls(var9, var10, this.getLayerRange());
   }

   protected LayerRange getLayerRange() {
      return DataManager.getRenderLayerRange();
   }

   protected IGuiIcon getValueAdjustButtonIcon() {
      return Icons.BUTTON_PLUS_MINUS_16;
   }

   private int createTabButton(int x, int y, int width, GuiConfigs.ConfigGuiTab tab) {
      GuiRenderLayer.ButtonListenerTab listener = new GuiRenderLayer.ButtonListenerTab(tab);
      boolean enabled = DataManager.getConfigGuiTab() != tab;
      String label = tab.getDisplayName();
      if (width < 0) {
         width = this.getStringWidth(label) + 10;
      }

      ButtonGeneric button = new ButtonGeneric(x, y, width, 20, label, new String[0]);
      button.setEnabled(enabled);
      this.addButton(button, listener);
      return width + 2;
   }

   protected int createHotkeyCheckBoxes(int x, int y, LayerRange layerRange) {
      String label = StringUtils.translate("litematica.gui.label.render_layers.hotkey", new Object[0]);
      String hover = StringUtils.translate("litematica.gui.label.render_layers.hover.hotkey", new Object[0]);
      WidgetCheckBox cb = new WidgetCheckBox(x, y + 4, Icons.CHECKBOX_UNSELECTED, Icons.CHECKBOX_SELECTED, label, hover);
      cb.setChecked(layerRange.getMoveLayerRangeMax(), false);
      cb.setListener(new RangeHotkeyListener(layerRange, true));
      this.addWidget(cb);
      y += 23;
      cb = new WidgetCheckBox(x, y + 4, Icons.CHECKBOX_UNSELECTED, Icons.CHECKBOX_SELECTED, label, hover);
      cb.setChecked(layerRange.getMoveLayerRangeMin(), false);
      cb.setListener(new RangeHotkeyListener(layerRange, false));
      this.addWidget(cb);
      return y;
   }

   private static class ButtonListenerTab implements IButtonActionListener {
      private final GuiConfigs.ConfigGuiTab tab;

      public ButtonListenerTab(GuiConfigs.ConfigGuiTab tab) {
         this.tab = tab;
      }

      public void actionPerformedWithButton(ButtonBase button, int mouseButton) {
         DataManager.setConfigGuiTab(this.tab);
         GuiBase.openGui(new GuiConfigs());
      }
   }
}
