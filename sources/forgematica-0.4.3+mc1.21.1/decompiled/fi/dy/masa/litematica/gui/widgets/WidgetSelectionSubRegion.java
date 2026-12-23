package fi.dy.masa.litematica.gui.widgets;

import fi.dy.masa.litematica.gui.GuiAreaSelectionEditorSubRegion;
import fi.dy.masa.litematica.selection.AreaSelection;
import fi.dy.masa.litematica.selection.Box;
import fi.dy.masa.litematica.util.PositionUtils;
import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.gui.GuiTextInputFeedback;
import fi.dy.masa.malilib.gui.button.ButtonBase;
import fi.dy.masa.malilib.gui.button.ButtonGeneric;
import fi.dy.masa.malilib.gui.button.IButtonActionListener;
import fi.dy.masa.malilib.gui.widgets.WidgetListEntryBase;
import fi.dy.masa.malilib.interfaces.IStringConsumerFeedback;
import fi.dy.masa.malilib.render.RenderUtils;
import fi.dy.masa.malilib.util.GuiUtils;
import fi.dy.masa.malilib.util.StringUtils;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;

public class WidgetSelectionSubRegion extends WidgetListEntryBase<String> {
   private final WidgetListSelectionSubRegions parent;
   private final AreaSelection selection;
   private final Box box;
   private final boolean isOdd;
   private final int buttonsStartX;

   public WidgetSelectionSubRegion(
      int x, int y, int width, int height, boolean isOdd, String entry, int listIndex, AreaSelection selection, WidgetListSelectionSubRegions parent
   ) {
      super(x, y, width, height, entry, listIndex);
      this.selection = selection;
      this.box = selection.getSubRegionBox(entry);
      this.isOdd = isOdd;
      this.parent = parent;
      int posX = x + width - 2;
      int posY = y + 1;
      posX = this.createButton(posX, posY, WidgetSelectionSubRegion.ButtonListener.ButtonType.REMOVE);
      posX = this.createButton(posX, posY, WidgetSelectionSubRegion.ButtonListener.ButtonType.RENAME);
      posX = this.createButton(posX, posY, WidgetSelectionSubRegion.ButtonListener.ButtonType.CONFIGURE);
      this.buttonsStartX = posX;
   }

   private int createButton(int x, int y, WidgetSelectionSubRegion.ButtonListener.ButtonType type) {
      return ((ButtonGeneric)this.addButton(
               new ButtonGeneric(x, y, -1, true, type.getDisplayName(), new Object[0]), new WidgetSelectionSubRegion.ButtonListener(type, this)
            ))
            .getX()
         - 1;
   }

   public boolean canSelectAt(int mouseX, int mouseY, int mouseButton) {
      return mouseX < this.buttonsStartX && super.canSelectAt(mouseX, mouseY, mouseButton);
   }

   public void render(int mouseX, int mouseY, boolean selected, GuiGraphics drawContext) {
      RenderUtils.color(1.0F, 1.0F, 1.0F, 1.0F);
      selected = ((String)this.entry).equals(this.selection.getCurrentSubRegionBoxName());
      if (selected || this.isMouseOver(mouseX, mouseY)) {
         RenderUtils.drawRect(this.x, this.y, this.width, this.height, -1603243920);
      } else if (this.isOdd) {
         RenderUtils.drawRect(this.x, this.y, this.width, this.height, -1609560048);
      } else {
         RenderUtils.drawRect(this.x, this.y, this.width, this.height, -1607454672);
      }

      if (selected) {
         RenderUtils.drawOutline(this.x, this.y, this.width, this.height, -2039584, 0.001F);
      }

      this.drawString(this.x + 2, this.y + 7, -1, (String)this.entry, drawContext);
      super.render(mouseX, mouseY, selected, drawContext);
   }

   public void postRenderHovered(int mouseX, int mouseY, boolean selected, GuiGraphics drawContext) {
      List<String> text = new ArrayList<>();
      if (this.box != null) {
         BlockPos pos1 = this.box.getPos1();
         BlockPos pos2 = this.box.getPos2();
         if (pos1 != null) {
            String str = StringUtils.translate("litematica.gui.label.area_editor.pos1", new Object[0]);
            text.add(String.format("%s: x: %d, y: %d, z: %d", str, pos1.getX(), pos1.getY(), pos1.getZ()));
         }

         if (pos2 != null) {
            String str = StringUtils.translate("litematica.gui.label.area_editor.pos2", new Object[0]);
            text.add(String.format("%s: x: %d, y: %d, z: %d", str, pos2.getX(), pos2.getY(), pos2.getZ()));
         }

         if (pos1 != null && pos2 != null) {
            String str = StringUtils.translate("litematica.gui.label.area_editor.dimensions", new Object[0]);
            BlockPos size = PositionUtils.getAreaSizeFromRelativeEndPosition(pos2.subtract(pos1));
            text.add(String.format("%s: %d x %d x %d", str, Math.abs(size.getX()), Math.abs(size.getY()), Math.abs(size.getZ())));
         }
      }

      int offset = 12;
      if (GuiBase.isMouseOver(mouseX, mouseY, this.x, this.y, this.buttonsStartX - offset, this.height)) {
         RenderUtils.drawHoverText(mouseX, mouseY, text, drawContext);
      }
   }

   private static class BoxRenamer implements IStringConsumerFeedback {
      private final WidgetSelectionSubRegion widget;
      private final AreaSelection selection;

      public BoxRenamer(AreaSelection selection, WidgetSelectionSubRegion widget) {
         this.widget = widget;
         this.selection = selection;
      }

      public boolean setString(String string) {
         String oldName = (String)this.widget.entry;
         return this.selection.renameSubRegionBox(oldName, string, this.widget.parent.getEditorGui());
      }
   }

   private static class ButtonListener implements IButtonActionListener {
      private final WidgetSelectionSubRegion widget;
      private final WidgetSelectionSubRegion.ButtonListener.ButtonType type;

      public ButtonListener(WidgetSelectionSubRegion.ButtonListener.ButtonType type, WidgetSelectionSubRegion widget) {
         this.type = type;
         this.widget = widget;
      }

      public void actionPerformedWithButton(ButtonBase button, int mouseButton) {
         if (this.type == WidgetSelectionSubRegion.ButtonListener.ButtonType.RENAME) {
            String title = "litematica.gui.title.rename_area_sub_region";
            String name = this.widget.box != null ? this.widget.box.getName() : "<error>";
            WidgetSelectionSubRegion.BoxRenamer renamer = new WidgetSelectionSubRegion.BoxRenamer(this.widget.selection, this.widget);
            GuiBase.openGui(new GuiTextInputFeedback(160, title, name, this.widget.parent.getEditorGui(), renamer));
         } else if (this.type == WidgetSelectionSubRegion.ButtonListener.ButtonType.REMOVE) {
            this.widget.selection.removeSubRegionBox((String)this.widget.entry);
            this.widget.parent.refreshEntries();
         } else if (this.type == WidgetSelectionSubRegion.ButtonListener.ButtonType.CONFIGURE) {
            GuiAreaSelectionEditorSubRegion gui = new GuiAreaSelectionEditorSubRegion(this.widget.selection, this.widget.box);
            gui.setParent(GuiUtils.getCurrentScreen());
            GuiBase.openGui(gui);
         }
      }

      public enum ButtonType {
         RENAME("litematica.gui.button.rename"),
         CONFIGURE("litematica.gui.button.configure"),
         REMOVE(GuiBase.TXT_RED + "-");

         private final String labelKey;

         ButtonType(String labelKey) {
            this.labelKey = labelKey;
         }

         public String getDisplayName() {
            return StringUtils.translate(this.labelKey, new Object[0]);
         }
      }
   }
}
