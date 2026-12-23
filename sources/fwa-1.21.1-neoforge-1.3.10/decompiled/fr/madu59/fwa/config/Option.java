package fr.madu59.fwa.config;

import java.util.function.BooleanSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.I18n;

public class Option<T> {
   private String id;
   private String name;
   private String description;
   private T value;
   private T defaultValue;
   private boolean reload;
   private BooleanSupplier enabledSupplier;
   private T disabledValue;

   public Option(String id, String name, String description, T value, T defaultValue, boolean reload) {
      this.id = id;
      this.name = name;
      this.description = description;
      this.value = value;
      this.defaultValue = defaultValue;
      this.reload = reload;
      SettingsManager.ALL_OPTIONS.add(this);
   }

   public void resetToDefault() {
      this.value = this.defaultValue;
   }

   public T getValue() {
      T value = this.value;
      if (this.enabledSupplier != null && !this.enabledSupplier.getAsBoolean()) {
         if (this.disabledValue != null) {
            return this.disabledValue;
         }

         if (value instanceof Boolean) {
            value = (T)Boolean.FALSE;
         }
      }

      return value;
   }

   public T getTrueValue() {
      return this.value;
   }

   public T getDefaultValue() {
      return this.defaultValue;
   }

   public String getId() {
      return this.id;
   }

   public String getName() {
      return I18n.get(this.name, new Object[0]);
   }

   public String getDescription() {
      return I18n.get(this.description, new Object[0]);
   }

   public void setToNextValue() {
      if (this.reload) {
         Minecraft.getInstance().levelRenderer.allChanged();
      }

      this.value = this.cycle(this.value);
   }

   public void setValue(T value) {
      this.value = value;
   }

   public void setName(String name) {
      this.name = name;
   }

   public void setDescription(String description) {
      this.description = description;
   }

   public Option<T> isEnabled(BooleanSupplier enabledSupplier) {
      this.enabledSupplier = enabledSupplier;
      return this;
   }

   public boolean isEnabled() {
      return this.enabledSupplier == null ? true : this.enabledSupplier.getAsBoolean();
   }

   public Option<T> disabledValue(T disabledValue) {
      this.disabledValue = disabledValue;
      return this;
   }

   public T cycle(T value) {
      if (value instanceof Enum<?> enumValue) {
         Enum<?>[] constants = (Enum<?>[])enumValue.getDeclaringClass().getEnumConstants();
         int nextOrdinal = (enumValue.ordinal() + 1) % constants.length;
         return (T)constants[nextOrdinal];
      } else {
         return (T)(value instanceof Boolean boolValue ? !boolValue : null);
      }
   }
}
