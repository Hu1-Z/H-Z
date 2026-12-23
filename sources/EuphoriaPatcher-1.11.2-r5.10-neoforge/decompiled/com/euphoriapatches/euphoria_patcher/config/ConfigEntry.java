package com.euphoriapatches.euphoria_patcher.config;

public class ConfigEntry<T> {
   private final String category;
   private final String key;
   private final T defaultValue;
   private final String description;
   private final ConfigEntry.ConfigType type;
   private final String[] allowedValues;

   public ConfigEntry(String category, String key, T defaultValue, String description) {
      this(category, key, defaultValue, description, null);
   }

   public ConfigEntry(String category, String key, T defaultValue, String description, String[] allowedValues) {
      this.category = category;
      this.key = key;
      this.defaultValue = defaultValue;
      this.description = description;
      this.type = this.determineType(defaultValue);
      this.allowedValues = allowedValues;
   }

   private ConfigEntry.ConfigType determineType(Object value) {
      if (value instanceof Boolean) {
         return ConfigEntry.ConfigType.BOOLEAN;
      } else if (value instanceof Integer) {
         return ConfigEntry.ConfigType.INTEGER;
      } else {
         return value instanceof Double ? ConfigEntry.ConfigType.DOUBLE : ConfigEntry.ConfigType.STRING;
      }
   }

   public String getCategory() {
      return this.category;
   }

   public String getKey() {
      return this.key;
   }

   public T getDefaultValue() {
      return this.defaultValue;
   }

   public String getDescription() {
      return this.description;
   }

   public ConfigEntry.ConfigType getType() {
      return this.type;
   }

   public String[] getAllowedValues() {
      return this.allowedValues;
   }

   public String getAsString(Object value) {
      if (value != null) {
         return value.toString();
      } else {
         return this.defaultValue != null ? this.defaultValue.toString() : "";
      }
   }

   public Boolean getAsBoolean(Object value) {
      if (value instanceof Boolean) {
         return (Boolean)value;
      } else if (value instanceof String) {
         return Boolean.parseBoolean((String)value);
      } else {
         return this.defaultValue instanceof Boolean ? (Boolean)this.defaultValue : false;
      }
   }

   public Integer getAsInteger(Object value) {
      if (value instanceof Integer) {
         return (Integer)value;
      }

      if (value instanceof Long) {
         return ((Long)value).intValue();
      }

      if (value instanceof String) {
         try {
            return Integer.parseInt((String)value);
         } catch (NumberFormatException e) {
            return this.defaultValue instanceof Integer ? (Integer)this.defaultValue : 0;
         }
      } else {
         return this.defaultValue instanceof Integer ? (Integer)this.defaultValue : 0;
      }
   }

   public Double getAsDouble(Object value) {
      if (value instanceof Double) {
         return (Double)value;
      }

      if (value instanceof Float) {
         return ((Float)value).doubleValue();
      }

      if (value instanceof String) {
         try {
            return Double.parseDouble((String)value);
         } catch (NumberFormatException e) {
            return this.defaultValue instanceof Double ? (Double)this.defaultValue : 0.0;
         }
      } else {
         return this.defaultValue instanceof Double ? (Double)this.defaultValue : 0.0;
      }
   }

   public enum ConfigType {
      BOOLEAN,
      INTEGER,
      DOUBLE,
      STRING;
   }
}
