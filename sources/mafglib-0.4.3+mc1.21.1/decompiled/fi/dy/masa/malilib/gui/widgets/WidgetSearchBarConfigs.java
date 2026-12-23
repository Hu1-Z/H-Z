package fi.dy.masa.malilib.gui.widgets;

import fi.dy.masa.malilib.gui.LeftRight;
import fi.dy.masa.malilib.gui.button.ConfigButtonKeybind;
import fi.dy.masa.malilib.gui.interfaces.IGuiIcon;
import fi.dy.masa.malilib.hotkeys.IKeybind;
import fi.dy.masa.malilib.hotkeys.KeyAction;
import fi.dy.masa.malilib.hotkeys.KeybindMulti;
import fi.dy.masa.malilib.hotkeys.KeybindSettings;
import net.minecraft.client.gui.GuiGraphics;

public class WidgetSearchBarConfigs extends WidgetSearchBar {
   protected final KeybindMulti searchKey;
   protected final ConfigButtonKeybind button;

   public WidgetSearchBarConfigs(int x, int y, int width, int height, int searchBarOffsetX, IGuiIcon iconSearch, LeftRight iconAlignment) {
      super(x, y + 3, width - 160, 14, searchBarOffsetX, iconSearch, iconAlignment);
      KeybindSettings settings = KeybindSettings.create(KeybindSettings.Context.ANY, KeyAction.BOTH, true, true, false, false, false);
      this.searchKey = KeybindMulti.fromStorageString("", settings);
      this.button = new ConfigButtonKeybind(x + width - 150, y, 140, 20, this.searchKey, null);
   }

   public IKeybind getKeybind() {
      return this.searchKey;
   }

   @Override
   public boolean hasFilter() {
      return super.hasFilter() || this.searchOpen && this.searchKey.getKeys().size() > 0;
   }

   @Override
   protected boolean onMouseClickedImpl(int mouseX, int mouseY, int mouseButton) {
      if (this.searchOpen) {
         if (this.button.isMouseOver(mouseX, mouseY)) {
            boolean selectedPre = this.button.isSelected();
            this.button.onMouseClicked(mouseX, mouseY, mouseButton);
            if (!selectedPre) {
               this.button.onSelected();
            }

            return true;
         }

         if (this.button.isSelected()) {
            this.button.onClearSelection();
            return true;
         }
      }

      return super.onMouseClickedImpl(mouseX, mouseY, mouseButton);
   }

   @Override
   protected boolean onKeyTypedImpl(int keyCode, int scanCode, int modifiers) {
      if (this.searchOpen && this.button.isSelected()) {
         this.button.onKeyPressed(keyCode);
         if (keyCode == 256) {
            this.button.onClearSelection();
         }

         return true;
      } else {
         return super.onKeyTypedImpl(keyCode, scanCode, modifiers);
      }
   }

   @Override
   public void render(int mouseX, int mouseY, boolean selected, GuiGraphics drawContext) {
      super.render(mouseX, mouseY, selected, drawContext);
      if (this.searchOpen) {
         this.button.render(mouseX, mouseY, false, drawContext);
      }
   }
}
