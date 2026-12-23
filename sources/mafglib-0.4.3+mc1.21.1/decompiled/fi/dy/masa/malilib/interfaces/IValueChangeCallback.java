package fi.dy.masa.malilib.interfaces;

import fi.dy.masa.malilib.config.IConfigBase;

public interface IValueChangeCallback<T extends IConfigBase> {
   void onValueChanged(T var1);
}
