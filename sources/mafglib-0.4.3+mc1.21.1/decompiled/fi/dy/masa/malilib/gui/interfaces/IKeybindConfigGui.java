package fi.dy.masa.malilib.gui.interfaces;

import fi.dy.masa.malilib.gui.button.ConfigButtonKeybind;
import javax.annotation.Nullable;

public interface IKeybindConfigGui extends IConfigGui {
   void addKeybindChangeListener(Runnable var1);

   void setActiveKeybindButton(@Nullable ConfigButtonKeybind var1);
}
