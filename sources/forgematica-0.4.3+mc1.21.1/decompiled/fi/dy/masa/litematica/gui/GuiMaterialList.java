package fi.dy.masa.litematica.gui;

import fi.dy.masa.litematica.data.DataManager;
import fi.dy.masa.litematica.gui.widgets.WidgetListMaterialList;
import fi.dy.masa.litematica.gui.widgets.WidgetMaterialListEntry;
import fi.dy.masa.litematica.materials.MaterialCache;
import fi.dy.masa.litematica.materials.MaterialListAreaAnalyzer;
import fi.dy.masa.litematica.materials.MaterialListBase;
import fi.dy.masa.litematica.materials.MaterialListEntry;
import fi.dy.masa.litematica.materials.MaterialListHudRenderer;
import fi.dy.masa.litematica.materials.MaterialListSorter;
import fi.dy.masa.litematica.materials.MaterialListUtils;
import fi.dy.masa.litematica.render.infohud.IInfoHudRenderer;
import fi.dy.masa.litematica.render.infohud.InfoHud;
import fi.dy.masa.litematica.util.BlockInfoListType;
import fi.dy.masa.malilib.data.DataDump;
import fi.dy.masa.malilib.data.DataDump.Alignment;
import fi.dy.masa.malilib.data.DataDump.Format;
import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.gui.GuiListBase;
import fi.dy.masa.malilib.gui.GuiTextFieldInteger;
import fi.dy.masa.malilib.gui.Message.MessageType;
import fi.dy.masa.malilib.gui.button.ButtonBase;
import fi.dy.masa.malilib.gui.button.ButtonGeneric;
import fi.dy.masa.malilib.gui.button.ButtonOnOff;
import fi.dy.masa.malilib.gui.button.IButtonActionListener;
import fi.dy.masa.malilib.gui.interfaces.ITextFieldListener;
import fi.dy.masa.malilib.gui.widgets.WidgetInfoIcon;
import fi.dy.masa.malilib.interfaces.ICompletionListener;
import fi.dy.masa.malilib.util.FileUtils;
import fi.dy.masa.malilib.util.GuiUtils;
import fi.dy.masa.malilib.util.StringUtils;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;

public class GuiMaterialList extends GuiListBase<MaterialListEntry, WidgetMaterialListEntry, WidgetListMaterialList> implements ICompletionListener {
   private final MaterialListBase materialList;

   public GuiMaterialList(MaterialListBase materialList) {
      super(10, 44);
      this.materialList = materialList;
      this.materialList.setCompletionListener(this);
      this.title = this.materialList.getTitle();
      this.useTitleHierarchy = false;
      MaterialListUtils.updateAvailableCounts(this.materialList.getMaterialsAll(), this.mc.player);
      WidgetMaterialListEntry.setMaxNameLength(materialList.getMaterialsAll(), materialList.getMultiplier());
      if (DataManager.getMaterialList() == null) {
         DataManager.setMaterialList(materialList);
      }
   }

   protected int getBrowserWidth() {
      return this.width - 20;
   }

   protected int getBrowserHeight() {
      return this.height - 80;
   }

   public void initGui() {
      super.initGui();
      boolean isNarrow = this.width < this.getElementTotalWidth();
      int x = 12;
      int y = 24;
      String str = StringUtils.translate("litematica.gui.label.material_list.multiplier", new Object[0]);
      int w = this.getStringWidth(str);
      this.addLabel(this.width - w - 56, y + 5, w, 12, -1, new String[]{str});
      GuiTextFieldInteger tf = new GuiTextFieldInteger(this.width - 52, y + 2, 40, 16, this.textRenderer);
      tf.setValue(String.valueOf(this.materialList.getMultiplier()));
      GuiMaterialList.MultiplierListener listener = new GuiMaterialList.MultiplierListener(this.materialList, this);
      this.addTextField(tf, listener);
      this.addWidget(new WidgetInfoIcon(this.width - 23, 10, Icons.INFO_11, "litematica.info.material_list", new Object[0]));
      int gap = 1;
      x += this.createButton(x, y, -1, GuiMaterialList.ButtonListener.Type.REFRESH_LIST) + gap;
      if (this.materialList.supportsRenderLayers()) {
         x += this.createButton(x, y, -1, GuiMaterialList.ButtonListener.Type.LIST_TYPE) + gap;
      }

      x += this.createButtonOnOff(x, y, -1, this.materialList.getHideAvailable(), GuiMaterialList.ButtonListener.Type.HIDE_AVAILABLE) + gap;
      x += this.createButtonOnOff(x, y, -1, this.materialList.getHudRenderer().getShouldRenderCustom(), GuiMaterialList.ButtonListener.Type.TOGGLE_INFO_HUD)
         + gap;
      if (isNarrow) {
         x = 12;
         y = this.height - 22;
      }

      x += this.createButton(x, y, -1, GuiMaterialList.ButtonListener.Type.CLEAR_IGNORED) + gap;
      x += this.createButton(x, y, -1, GuiMaterialList.ButtonListener.Type.CLEAR_CACHE) + gap;
      x += this.createButton(x, y, -1, GuiMaterialList.ButtonListener.Type.WRITE_TO_FILE) + gap;
      y += 22;
      y = this.height - 36;
      GuiMainMenu.ButtonListenerChangeMenu.ButtonType type = GuiMainMenu.ButtonListenerChangeMenu.ButtonType.MAIN_MENU;
      String label = StringUtils.translate(type.getLabelKey(), new Object[0]);
      int buttonWidth = this.getStringWidth(label) + 20;
      x = this.width - buttonWidth - 10;
      ButtonGeneric button = new ButtonGeneric(x, y, buttonWidth, 20, label, new String[0]);
      this.addButton(button, new GuiMainMenu.ButtonListenerChangeMenu(type, this.getParent()));
      long total = this.materialList.getCountTotal();
      long missing = this.materialList.getCountMissing() - this.materialList.getCountMismatched();
      long mismatch = this.materialList.getCountMismatched();
      if (total != 0L && !(this.materialList instanceof MaterialListAreaAnalyzer)) {
         double pctDone = (double)(total - (missing + mismatch)) / total * 100.0;
         double pctMissing = (double)missing / total * 100.0;
         double pctMismatch = (double)mismatch / total * 100.0;
         String strt = StringUtils.translate("litematica.gui.label.material_list.total", new Object[]{total});
         String strp;
         if (missing == 0L && mismatch == 0L) {
            strp = StringUtils.translate("litematica.gui.label.material_list.progress.done", new Object[]{String.format("%.0f %%%%", pctDone)});
         } else {
            String str1 = StringUtils.translate("litematica.gui.label.material_list.progress.done", new Object[]{String.format("%.1f %%%%", pctDone)});
            String str2 = StringUtils.translate("litematica.gui.label.material_list.progress.missing", new Object[]{String.format("%.1f %%%%", pctMissing)});
            String str3 = StringUtils.translate("litematica.gui.label.material_list.progress.mismatch", new Object[]{String.format("%.1f %%%%", pctMismatch)});
            strp = String.format("%s / %s / %s", str1, str2, str3);
         }

         str = strt + " / " + StringUtils.translate("litematica.gui.label.material_list.progress", new Object[]{strp});
         w = this.getStringWidth(str);
         this.addLabel(12, this.height - 36, w, 12, -1, new String[]{str});
      }
   }

   private int createButton(int x, int y, int width, GuiMaterialList.ButtonListener.Type type) {
      GuiMaterialList.ButtonListener listener = new GuiMaterialList.ButtonListener(type, this);
      String label = "";
      if (type == GuiMaterialList.ButtonListener.Type.LIST_TYPE) {
         label = type.getDisplayName(this.materialList.getMaterialListType().getDisplayName());
      } else {
         label = type.getDisplayName();
      }

      ButtonGeneric button = new ButtonGeneric(x, y, width, 20, label, new String[0]);
      if (type == GuiMaterialList.ButtonListener.Type.CLEAR_CACHE) {
         button.setHoverStrings(new String[]{"litematica.gui.button.hover.material_list.clear_cache"});
      } else if (type == GuiMaterialList.ButtonListener.Type.WRITE_TO_FILE) {
         button.setHoverStrings(new String[]{"litematica.gui.button.hover.material_list.write_hold_shift_for_csv"});
      }

      this.addButton(button, listener);
      return button.getWidth();
   }

   private int getElementTotalWidth() {
      int width = 0;
      width += this.getStringWidth(GuiMaterialList.ButtonListener.Type.REFRESH_LIST.getDisplayName());
      width += this.getStringWidth(GuiMaterialList.ButtonListener.Type.LIST_TYPE.getDisplayName(this.materialList.getMaterialListType().getDisplayName()));
      width += this.getStringWidth(GuiMaterialList.ButtonListener.Type.CLEAR_IGNORED.getDisplayName());
      width += this.getStringWidth(GuiMaterialList.ButtonListener.Type.CLEAR_CACHE.getDisplayName());
      width += this.getStringWidth(GuiMaterialList.ButtonListener.Type.WRITE_TO_FILE.getDisplayName());
      width += new ButtonOnOff(0, 0, -1, false, GuiMaterialList.ButtonListener.Type.HIDE_AVAILABLE.getTranslationKey(), false, new String[0]).getWidth();
      width += new ButtonOnOff(0, 0, -1, false, GuiMaterialList.ButtonListener.Type.TOGGLE_INFO_HUD.getTranslationKey(), false, new String[0]).getWidth();
      width += this.getStringWidth(StringUtils.translate("litematica.gui.label.material_list.multiplier", new Object[0]));
      return width + 130;
   }

   private int createButtonOnOff(int x, int y, int width, boolean isCurrentlyOn, GuiMaterialList.ButtonListener.Type type) {
      ButtonOnOff button = new ButtonOnOff(x, y, width, false, type.getTranslationKey(), isCurrentlyOn, new String[0]);
      this.addButton(button, new GuiMaterialList.ButtonListener(type, this));
      return button.getWidth();
   }

   public MaterialListBase getMaterialList() {
      return this.materialList;
   }

   public void onTaskCompleted() {
      if (GuiUtils.getCurrentScreen() == this) {
         WidgetMaterialListEntry.setMaxNameLength(this.materialList.getMaterialsAll(), this.materialList.getMultiplier());
         this.initGui();
      }
   }

   protected WidgetListMaterialList createListWidget(int listX, int listY) {
      return new WidgetListMaterialList(listX, listY, this.getBrowserWidth(), this.getBrowserHeight(), this);
   }

   private static class ButtonListener implements IButtonActionListener {
      private final GuiMaterialList parent;
      private final GuiMaterialList.ButtonListener.Type type;

      public ButtonListener(GuiMaterialList.ButtonListener.Type type, GuiMaterialList parent) {
         this.parent = parent;
         this.type = type;
      }

      public void actionPerformedWithButton(ButtonBase button, int mouseButton) {
         MaterialListBase materialList = this.parent.materialList;
         switch (this.type) {
            case REFRESH_LIST:
               materialList.reCreateMaterialList();
               break;
            case LIST_TYPE:
               BlockInfoListType type = materialList.getMaterialListType();
               materialList.setMaterialListType((BlockInfoListType)type.cycle(mouseButton == 0));
               materialList.reCreateMaterialList();
               break;
            case HIDE_AVAILABLE:
               materialList.setHideAvailable(!materialList.getHideAvailable());
               materialList.refreshPreFilteredList();
               materialList.recreateFilteredList();
               break;
            case TOGGLE_INFO_HUD:
               MaterialListHudRenderer renderer = materialList.getHudRenderer();
               renderer.toggleShouldRender();
               if (materialList.getHudRenderer().getShouldRenderCustom()) {
                  InfoHud.getInstance().addInfoHudRenderer(renderer, true);
               } else {
                  InfoHud.getInstance().removeInfoHudRenderersOfType((Class<? extends IInfoHudRenderer>)renderer.getClass(), true);
               }
               break;
            case CLEAR_IGNORED:
               materialList.clearIgnored();
               break;
            case CLEAR_CACHE:
               MaterialCache.getInstance().clearCache();
               this.parent.addMessage(MessageType.SUCCESS, 3000, "litematica.message.material_list.material_cache_cleared", new Object[0]);
               break;
            case WRITE_TO_FILE:
               File dir = new File(FileUtils.getConfigDirectoryAsPath().toFile(), "litematica");
               boolean csv = GuiBase.isShiftDown();
               String ext = csv ? ".csv" : ".txt";
               File file = DataDump.dumpDataToFile(dir, "material_list", ext, this.getMaterialListDump(materialList, csv).getLines());
               if (file != null) {
                  String key = "litematica.message.material_list_written_to_file";
                  this.parent.addMessage(MessageType.SUCCESS, key, new Object[]{file.getName()});
                  StringUtils.sendOpenFileChatMessage(this.parent.mc.player, key, file);
               }
         }

         this.parent.initGui();
      }

      private DataDump getMaterialListDump(MaterialListBase materialList, boolean csv) {
         DataDump dump = new DataDump(4, csv ? Format.CSV : Format.ASCII);
         int multiplier = materialList.getMultiplier();
         ArrayList<MaterialListEntry> list = new ArrayList<>();
         list.addAll(materialList.getMaterialsFiltered(false));
         Collections.sort(list, new MaterialListSorter(materialList));

         for (MaterialListEntry entry : list) {
            int total = entry.getCountTotal() * multiplier;
            int missing = multiplier > 1 ? total : entry.getCountMissing();
            int available = entry.getCountAvailable();
            dump.addData(new String[]{entry.getStack().getHoverName().getString(), String.valueOf(total), String.valueOf(missing), String.valueOf(available)});
         }

         String titleTotal = multiplier > 1 ? String.format("Total (x%d)", multiplier) : "Total";
         dump.addTitle(new String[]{"Item", titleTotal, "Missing", "Available"});
         dump.addHeader(new String[]{materialList.getTitle()});
         dump.setColumnProperties(1, Alignment.RIGHT, true);
         dump.setColumnProperties(2, Alignment.RIGHT, true);
         dump.setColumnProperties(3, Alignment.RIGHT, true);
         dump.setSort(false);
         dump.setUseColumnSeparator(true);
         return dump;
      }

      public enum Type {
         REFRESH_LIST("litematica.gui.button.material_list.refresh_list"),
         LIST_TYPE("litematica.gui.button.material_list.list_type"),
         HIDE_AVAILABLE("litematica.gui.button.material_list.hide_available"),
         TOGGLE_INFO_HUD("litematica.gui.button.material_list.toggle_info_hud"),
         CLEAR_IGNORED("litematica.gui.button.material_list.clear_ignored"),
         CLEAR_CACHE("litematica.gui.button.material_list.clear_cache"),
         WRITE_TO_FILE("litematica.gui.button.material_list.write_to_file");

         private final String translationKey;

         Type(String translationKey) {
            this.translationKey = translationKey;
         }

         public String getTranslationKey() {
            return this.translationKey;
         }

         public String getDisplayName(Object... args) {
            return StringUtils.translate(this.translationKey, args);
         }
      }
   }

   private static class MultiplierListener implements ITextFieldListener<GuiTextFieldInteger> {
      private final MaterialListBase materialList;
      private final GuiMaterialList gui;

      private MultiplierListener(MaterialListBase materialList, GuiMaterialList gui) {
         this.materialList = materialList;
         this.gui = gui;
      }

      public boolean onTextChange(GuiTextFieldInteger textField) {
         try {
            int multiplier = Integer.parseInt(textField.getValue());
            if (multiplier != this.materialList.getMultiplier()) {
               this.materialList.setMultiplier(multiplier);
               ((WidgetListMaterialList)this.gui.getListWidget()).refreshEntries();
               return true;
            }
         } catch (Exception e) {
            this.materialList.setMultiplier(1);
            ((WidgetListMaterialList)this.gui.getListWidget()).refreshEntries();
         }

         return false;
      }
   }
}
