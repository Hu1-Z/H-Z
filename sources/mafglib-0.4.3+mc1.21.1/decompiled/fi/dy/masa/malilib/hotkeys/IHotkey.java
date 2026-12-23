package fi.dy.masa.malilib.hotkeys;

import fi.dy.masa.malilib.config.IConfigValue;

public interface IHotkey extends IConfigValue {
   IKeybind getKeybind();

   @Override
   default String getStringValue() {
      return this.getKeybind().getStringValue();
   }

   @Override
   default String getDefaultStringValue() {
      return this.getKeybind().getDefaultStringValue();
   }

   @Override
   default void setValueFromString(String value) {
      this.getKeybind().setValueFromString(value);
   }

   @Override
   default boolean isModified() {
      return this.getKeybind().isModified();
   }

   @Override
   default boolean isModified(String newValue) {
      return this.getKeybind().isModified(newValue);
   }

   @Override
   default void resetToDefault() {
      this.getKeybind().resetToDefault();
   }
}
