package fi.dy.masa.litematica.gui.widgets;

import fi.dy.masa.litematica.scheduler.ITask;
import fi.dy.masa.litematica.scheduler.TaskScheduler;
import fi.dy.masa.malilib.gui.button.ButtonBase;
import fi.dy.masa.malilib.gui.button.ButtonGeneric;
import fi.dy.masa.malilib.gui.button.IButtonActionListener;
import fi.dy.masa.malilib.gui.widgets.WidgetListEntryBase;
import fi.dy.masa.malilib.render.RenderUtils;
import fi.dy.masa.malilib.util.StringUtils;
import net.minecraft.client.gui.GuiGraphics;

public class WidgetTaskEntry extends WidgetListEntryBase<ITask> {
   private final WidgetListTasks parent;
   private final boolean isOdd;

   public WidgetTaskEntry(int x, int y, int width, int height, boolean isOdd, ITask task, int listIndex, WidgetListTasks parent) {
      super(x, y, width, height, task, listIndex);
      this.parent = parent;
      this.isOdd = isOdd;
      int posX = x + width;
      WidgetTaskEntry.ButtonListener listener = new WidgetTaskEntry.ButtonListener(WidgetTaskEntry.ButtonListener.Type.REMOVE, this);
      this.addButton(new ButtonGeneric(posX, y + 1, -1, true, StringUtils.translate("litematica.gui.button.remove", new Object[0]), new Object[0]), listener);
   }

   public void render(int mouseX, int mouseY, boolean selected, GuiGraphics drawContext) {
      RenderUtils.color(1.0F, 1.0F, 1.0F, 1.0F);
      if (selected || this.isMouseOver(mouseX, mouseY)) {
         RenderUtils.drawRect(this.x, this.y, this.width, this.height, 1895825407);
      } else if (this.isOdd) {
         RenderUtils.drawRect(this.x, this.y, this.width, this.height, 553648127);
      } else {
         RenderUtils.drawRect(this.x, this.y, this.width, this.height, 1358954495);
      }

      String name = ((ITask)this.getEntry()).getDisplayName();
      this.drawString(this.x + 4, this.y + 7, -1, name, drawContext);
      this.drawSubWidgets(mouseX, mouseY, drawContext);
   }

   private static class ButtonListener implements IButtonActionListener {
      private final WidgetTaskEntry.ButtonListener.Type type;
      private final WidgetTaskEntry widget;

      public ButtonListener(WidgetTaskEntry.ButtonListener.Type type, WidgetTaskEntry widget) {
         this.type = type;
         this.widget = widget;
      }

      public void actionPerformedWithButton(ButtonBase button, int mouseButton) {
         if (this.type == WidgetTaskEntry.ButtonListener.Type.REMOVE) {
            ITask task = (ITask)this.widget.getEntry();
            if (!TaskScheduler.getInstanceClient().removeTask(task)) {
               TaskScheduler.getInstanceServer().removeTask(task);
            }

            this.widget.parent.refreshEntries();
         }
      }

      public enum Type {
         REMOVE;
      }
   }
}
