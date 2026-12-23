package fi.dy.masa.litematica.gui;

import fi.dy.masa.litematica.gui.widgets.WidgetListTasks;
import fi.dy.masa.litematica.gui.widgets.WidgetTaskEntry;
import fi.dy.masa.litematica.scheduler.ITask;
import fi.dy.masa.malilib.gui.GuiListBase;
import fi.dy.masa.malilib.gui.button.ButtonGeneric;
import fi.dy.masa.malilib.util.StringUtils;

public class GuiTaskManager extends GuiListBase<ITask, WidgetTaskEntry, WidgetListTasks> {
   public GuiTaskManager() {
      super(12, 30);
      this.title = StringUtils.translate("litematica.gui.title.task_manager", new Object[0]);
   }

   protected int getBrowserWidth() {
      return this.width - 20;
   }

   protected int getBrowserHeight() {
      return this.height - 68;
   }

   public void initGui() {
      super.initGui();
      int y = this.height - 26;
      GuiMainMenu.ButtonListenerChangeMenu.ButtonType type = GuiMainMenu.ButtonListenerChangeMenu.ButtonType.MAIN_MENU;
      ButtonGeneric button = new ButtonGeneric(this.width - 10, y, -1, true, StringUtils.translate(type.getLabelKey(), new Object[0]), new Object[0]);
      this.addButton(button, new GuiMainMenu.ButtonListenerChangeMenu(type, this.getParent()));
   }

   protected WidgetListTasks createListWidget(int listX, int listY) {
      return new WidgetListTasks(listX, listY, this.getBrowserWidth(), this.getBrowserHeight(), null);
   }
}
