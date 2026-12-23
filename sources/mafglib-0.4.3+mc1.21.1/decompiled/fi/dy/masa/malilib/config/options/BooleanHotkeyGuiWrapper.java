package fi.dy.masa.malilib.config.options;

import fi.dy.masa.malilib.config.IConfigBoolean;
import fi.dy.masa.malilib.hotkeys.IKeybind;
import javax.annotation.Nullable;

public class BooleanHotkeyGuiWrapper extends ConfigBoolean {
   protected final IConfigBoolean booleanConfig;
   protected final IKeybind keybind;

   public BooleanHotkeyGuiWrapper(String name, IConfigBoolean booleanConfig, IKeybind keybind) {
      super(name, booleanConfig.getDefaultBooleanValue(), booleanConfig.getComment(), booleanConfig.getPrettyName(), booleanConfig.getTranslatedName());
      this.booleanConfig = booleanConfig;
      this.keybind = keybind;
   }

   @Override
   public boolean getBooleanValue() {
      return this.booleanConfig.getBooleanValue();
   }

   @Override
   public void setBooleanValue(boolean value) {
      this.booleanConfig.setBooleanValue(value);
   }

   public BooleanHotkeyGuiWrapper translatedName(String translatedName) {
      return (BooleanHotkeyGuiWrapper)super.translatedName(translatedName);
   }

   public BooleanHotkeyGuiWrapper apply(String translatePrefix) {
      return (BooleanHotkeyGuiWrapper)super.apply(translatePrefix);
   }

   @Nullable
   @Override
   public String getTranslatedName() {
      return this.booleanConfig.getTranslatedName();
   }

   @Override
   public boolean isModified() {
      return this.booleanConfig.isModified() || this.getKeybind().isModified();
   }

   @Override
   public void resetToDefault() {
      this.booleanConfig.resetToDefault();
      this.getKeybind().resetToDefault();
   }

   public IConfigBoolean getBooleanConfig() {
      return this.booleanConfig;
   }

   public IKeybind getKeybind() {
      return this.keybind;
   }
}
