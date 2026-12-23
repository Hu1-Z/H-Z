package fi.dy.masa.malilib.gui.interfaces;

import fi.dy.masa.malilib.config.gui.ButtonPressDirtyListenerSimple;
import fi.dy.masa.malilib.gui.GuiConfigsBase;
import java.util.List;
import javax.annotation.Nullable;

public interface IConfigGui {
   String getModId();

   void clearOptions();

   List<GuiConfigsBase.ConfigOptionWrapper> getConfigs();

   ButtonPressDirtyListenerSimple getButtonPressListener();

   @Nullable
   default IDialogHandler getDialogHandler() {
      return null;
   }

   @Nullable
   IConfigInfoProvider getHoverInfoProvider();
}
