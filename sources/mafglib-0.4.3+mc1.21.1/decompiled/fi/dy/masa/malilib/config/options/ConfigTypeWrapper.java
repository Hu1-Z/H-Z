package fi.dy.masa.malilib.config.options;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import fi.dy.masa.malilib.MaLiLib;
import fi.dy.masa.malilib.config.ConfigType;
import fi.dy.masa.malilib.config.IConfigBase;
import fi.dy.masa.malilib.config.IConfigBoolean;
import fi.dy.masa.malilib.config.IConfigDouble;
import fi.dy.masa.malilib.config.IConfigFloat;
import fi.dy.masa.malilib.config.IConfigInteger;
import fi.dy.masa.malilib.config.IConfigNotifiable;
import fi.dy.masa.malilib.config.IConfigOptionList;
import fi.dy.masa.malilib.config.IConfigOptionListEntry;
import fi.dy.masa.malilib.config.IConfigValue;
import fi.dy.masa.malilib.config.IStringRepresentable;
import fi.dy.masa.malilib.hotkeys.IHotkey;
import fi.dy.masa.malilib.hotkeys.IKeybind;
import fi.dy.masa.malilib.interfaces.IValueChangeCallback;

public class ConfigTypeWrapper
   implements IConfigBoolean,
   IConfigDouble,
   IConfigFloat,
   IConfigInteger,
   IConfigOptionList,
   IHotkey,
   IConfigNotifiable<IConfigBase> {
   private final ConfigType wrappedType;
   private final IConfigBase wrappedConfig;

   public ConfigTypeWrapper(ConfigType wrappedType, IConfigBase wrappedConfig) {
      this.wrappedType = wrappedType;
      this.wrappedConfig = wrappedConfig;
   }

   @Override
   public boolean shouldUseSlider() {
      if (this.wrappedConfig instanceof IConfigInteger) {
         return ((IConfigInteger)this.wrappedConfig).shouldUseSlider();
      } else if (this.wrappedConfig instanceof IConfigDouble) {
         return ((IConfigDouble)this.wrappedConfig).shouldUseSlider();
      } else {
         return this.wrappedConfig instanceof IConfigFloat ? ((IConfigFloat)this.wrappedConfig).shouldUseSlider() : false;
      }
   }

   @Override
   public void toggleUseSlider() {
      if (this.wrappedConfig instanceof IConfigInteger) {
         ((IConfigInteger)this.wrappedConfig).toggleUseSlider();
      } else if (this.wrappedConfig instanceof IConfigDouble) {
         ((IConfigDouble)this.wrappedConfig).toggleUseSlider();
      } else if (this.wrappedConfig instanceof IConfigFloat) {
         ((IConfigFloat)this.wrappedConfig).toggleUseSlider();
      }
   }

   @Override
   public ConfigType getType() {
      return this.wrappedType;
   }

   @Override
   public String getName() {
      return this.wrappedConfig.getName();
   }

   @Override
   public String getLowerName() {
      return this.wrappedConfig.getLowerName();
   }

   @Override
   public String getComment() {
      return this.wrappedConfig.getComment();
   }

   @Override
   public String getPrettyName() {
      return this.wrappedConfig.getPrettyName();
   }

   @Override
   public String getConfigGuiDisplayName() {
      return this.wrappedConfig.getConfigGuiDisplayName();
   }

   @Override
   public String getTranslatedName() {
      return this.wrappedConfig.getTranslatedName();
   }

   @Override
   public void setPrettyName(String prettyName) {
      this.wrappedConfig.setPrettyName(prettyName);
   }

   @Override
   public void setTranslatedName(String translatedName) {
      this.wrappedConfig.setTranslatedName(translatedName);
   }

   @Override
   public void setComment(String comment) {
      this.wrappedConfig.setComment(comment);
   }

   @Override
   public void onValueChanged() {
      if (this.wrappedConfig instanceof IConfigNotifiable) {
         ((IConfigNotifiable)this.wrappedConfig).onValueChanged();
      }
   }

   @Override
   public void setValueChangeCallback(IValueChangeCallback<IConfigBase> callback) {
      if (this.wrappedConfig instanceof IConfigNotifiable) {
         ((IConfigNotifiable)this.wrappedConfig).setValueChangeCallback(callback);
      }
   }

   @Override
   public String getStringValue() {
      return switch (this.wrappedType) {
         case BOOLEAN -> String.valueOf(((IConfigBoolean)this.wrappedConfig).getBooleanValue());
         case DOUBLE -> String.valueOf(((IConfigDouble)this.wrappedConfig).getDoubleValue());
         case FLOAT -> String.valueOf(((IConfigFloat)this.wrappedConfig).getFloatValue());
         case INTEGER -> String.valueOf(((IConfigInteger)this.wrappedConfig).getIntegerValue());
         case COLOR -> String.format("#%08X", ((IConfigInteger)this.wrappedConfig).getIntegerValue());
         case OPTION_LIST -> ((IConfigOptionList)this.wrappedConfig).getOptionListValue().getStringValue();
         case HOTKEY -> ((IHotkey)this.wrappedConfig).getKeybind().getStringValue();
         default -> ((IStringRepresentable)this.wrappedConfig).getStringValue();
      };
   }

   @Override
   public String getDefaultStringValue() {
      return switch (this.wrappedType) {
         case BOOLEAN -> String.valueOf(((IConfigBoolean)this.wrappedConfig).getDefaultBooleanValue());
         case DOUBLE -> String.valueOf(((IConfigDouble)this.wrappedConfig).getDefaultDoubleValue());
         case FLOAT -> String.valueOf(((IConfigFloat)this.wrappedConfig).getDefaultFloatValue());
         case INTEGER -> String.valueOf(((IConfigInteger)this.wrappedConfig).getDefaultIntegerValue());
         case COLOR -> String.format("#%08X", ((IConfigInteger)this.wrappedConfig).getDefaultIntegerValue());
         case OPTION_LIST -> ((IConfigOptionList)this.wrappedConfig).getDefaultOptionListValue().getStringValue();
         case HOTKEY -> ((IHotkey)this.wrappedConfig).getKeybind().getDefaultStringValue();
         default -> ((IStringRepresentable)this.wrappedConfig).getDefaultStringValue();
      };
   }

   @Override
   public void setValueFromString(String value) {
      try {
         switch (this.wrappedType) {
            case BOOLEAN:
               ((IConfigBoolean)this.wrappedConfig).setBooleanValue(Boolean.parseBoolean(value));
               break;
            case DOUBLE:
               ((IConfigDouble)this.wrappedConfig).setDoubleValue(Double.parseDouble(value));
               break;
            case FLOAT:
               ((IConfigFloat)this.wrappedConfig).setFloatValue(Float.parseFloat(value));
               break;
            case INTEGER:
               ((IConfigInteger)this.wrappedConfig).setIntegerValue(Integer.parseInt(value));
               break;
            case COLOR:
               ((IConfigInteger)this.wrappedConfig).setValueFromString(value);
               break;
            case OPTION_LIST:
               IConfigOptionList option = (IConfigOptionList)this.wrappedConfig;
               option.setOptionListValue(option.getOptionListValue().fromString(value));
               break;
            case HOTKEY:
               ((IHotkey)this.wrappedConfig).getKeybind().setValueFromString(value);
               break;
            case STRING:
               ((IStringRepresentable)this.wrappedConfig).setValueFromString(value);
         }
      } catch (Exception e) {
         MaLiLib.LOGGER.warn("Failed to set the config value for '{}' from string '{}'", this.getName(), value, e);
      }
   }

   @Override
   public boolean isModified() {
      return switch (this.wrappedType) {
         case BOOLEAN -> {
            IConfigBoolean config = (IConfigBoolean)this.wrappedConfig;
            yield config.getBooleanValue() != config.getDefaultBooleanValue();
         }
         case DOUBLE -> {
            IConfigDouble config = (IConfigDouble)this.wrappedConfig;
            yield config.getDoubleValue() != config.getDefaultDoubleValue();
         }
         case FLOAT -> {
            IConfigFloat config = (IConfigFloat)this.wrappedConfig;
            yield config.getFloatValue() != config.getDefaultFloatValue();
         }
         case INTEGER, COLOR -> {
            IConfigInteger config = (IConfigInteger)this.wrappedConfig;
            yield config.getIntegerValue() != config.getDefaultIntegerValue();
         }
         case OPTION_LIST -> {
            IConfigOptionList config = (IConfigOptionList)this.wrappedConfig;
            yield config.getOptionListValue() != config.getDefaultOptionListValue();
         }
         case HOTKEY -> ((IHotkey)this.wrappedConfig).getKeybind().isModified();
         case STRING -> {
            IStringRepresentable config = (IStringRepresentable)this.wrappedConfig;
            yield !config.getStringValue().equals(config.getDefaultStringValue());
         }
         default -> false;
      };
   }

   @Override
   public boolean isModified(String newValue) {
      return switch (this.wrappedType) {
         case BOOLEAN -> !String.valueOf(((IConfigBoolean)this.wrappedConfig).getBooleanValue()).equals(newValue);
         case DOUBLE -> !String.valueOf(((IConfigDouble)this.wrappedConfig).getDoubleValue()).equals(newValue);
         case FLOAT -> !String.valueOf(((IConfigFloat)this.wrappedConfig).getFloatValue()).equals(newValue);
         case INTEGER -> !String.valueOf(((IConfigInteger)this.wrappedConfig).getIntegerValue()).equals(newValue);
         case COLOR -> !((ConfigColor)this.wrappedConfig).getStringValue().equals(newValue);
         case OPTION_LIST -> !((IConfigOptionList)this.wrappedConfig).getOptionListValue().getStringValue().equals(newValue);
         case HOTKEY -> ((IHotkey)this.wrappedConfig).getKeybind().isModified(newValue);
         default -> !((IStringRepresentable)this.wrappedConfig).getStringValue().equals(newValue);
      };
   }

   @Override
   public void resetToDefault() {
      try {
         switch (this.wrappedType) {
            case BOOLEAN: {
               IConfigBoolean config = (IConfigBoolean)this.wrappedConfig;
               config.setBooleanValue(config.getDefaultBooleanValue());
               break;
            }
            case DOUBLE: {
               IConfigDouble config = (IConfigDouble)this.wrappedConfig;
               config.setDoubleValue(config.getDefaultDoubleValue());
               break;
            }
            case FLOAT: {
               IConfigFloat config = (IConfigFloat)this.wrappedConfig;
               config.setFloatValue(config.getDefaultFloatValue());
               break;
            }
            case INTEGER:
            case COLOR: {
               IConfigInteger config = (IConfigInteger)this.wrappedConfig;
               config.setIntegerValue(config.getDefaultIntegerValue());
               break;
            }
            case OPTION_LIST: {
               IConfigOptionList config = (IConfigOptionList)this.wrappedConfig;
               config.setOptionListValue(config.getDefaultOptionListValue());
               break;
            }
            case HOTKEY:
               ((IHotkey)this.wrappedConfig).getKeybind().resetToDefault();
               break;
            case STRING:
            default: {
               IStringRepresentable config = (IStringRepresentable)this.wrappedConfig;
               config.setValueFromString(config.getDefaultStringValue());
            }
         }
      } catch (Exception e) {
         MaLiLib.LOGGER.warn("Failed to reset config value for {}", this.getName(), e);
      }
   }

   @Override
   public boolean getBooleanValue() {
      return this.wrappedType == ConfigType.BOOLEAN ? ((IConfigBoolean)this.wrappedConfig).getBooleanValue() : false;
   }

   @Override
   public boolean getDefaultBooleanValue() {
      return this.wrappedType == ConfigType.BOOLEAN ? ((IConfigBoolean)this.wrappedConfig).getDefaultBooleanValue() : false;
   }

   @Override
   public void setBooleanValue(boolean value) {
      if (this.wrappedType == ConfigType.BOOLEAN) {
         ((IConfigBoolean)this.wrappedConfig).setBooleanValue(value);
      }
   }

   @Override
   public int getIntegerValue() {
      return this.wrappedType == ConfigType.INTEGER ? ((IConfigInteger)this.wrappedConfig).getIntegerValue() : 0;
   }

   @Override
   public int getDefaultIntegerValue() {
      return this.wrappedType == ConfigType.INTEGER ? ((IConfigInteger)this.wrappedConfig).getDefaultIntegerValue() : 0;
   }

   @Override
   public void setIntegerValue(int value) {
      if (this.wrappedType == ConfigType.INTEGER) {
         ((IConfigInteger)this.wrappedConfig).setIntegerValue(value);
      }
   }

   @Override
   public int getMinIntegerValue() {
      return this.wrappedType == ConfigType.INTEGER ? ((IConfigInteger)this.wrappedConfig).getMinIntegerValue() : 0;
   }

   @Override
   public int getMaxIntegerValue() {
      return this.wrappedType == ConfigType.INTEGER ? ((IConfigInteger)this.wrappedConfig).getMaxIntegerValue() : 0;
   }

   @Override
   public double getDoubleValue() {
      return this.wrappedType == ConfigType.DOUBLE ? ((IConfigDouble)this.wrappedConfig).getDoubleValue() : 0.0;
   }

   @Override
   public double getDefaultDoubleValue() {
      return this.wrappedType == ConfigType.DOUBLE ? ((IConfigDouble)this.wrappedConfig).getDefaultDoubleValue() : 0.0;
   }

   @Override
   public void setDoubleValue(double value) {
      if (this.wrappedType == ConfigType.DOUBLE) {
         ((IConfigDouble)this.wrappedConfig).setDoubleValue(value);
      }
   }

   @Override
   public double getMinDoubleValue() {
      return this.wrappedType == ConfigType.DOUBLE ? ((IConfigDouble)this.wrappedConfig).getMinDoubleValue() : 0.0;
   }

   @Override
   public double getMaxDoubleValue() {
      return this.wrappedType == ConfigType.DOUBLE ? ((IConfigDouble)this.wrappedConfig).getMaxDoubleValue() : 0.0;
   }

   @Override
   public IConfigOptionListEntry getOptionListValue() {
      return this.wrappedType == ConfigType.OPTION_LIST ? ((IConfigOptionList)this.wrappedConfig).getOptionListValue() : null;
   }

   @Override
   public float getFloatValue() {
      return this.wrappedType == ConfigType.FLOAT ? ((IConfigFloat)this.wrappedConfig).getFloatValue() : 0.0F;
   }

   @Override
   public float getDefaultFloatValue() {
      return this.wrappedType == ConfigType.FLOAT ? ((IConfigFloat)this.wrappedConfig).getDefaultFloatValue() : 0.0F;
   }

   @Override
   public void setFloatValue(float value) {
      if (this.wrappedType == ConfigType.FLOAT) {
         ((IConfigFloat)this.wrappedConfig).setFloatValue(value);
      }
   }

   @Override
   public float getMinFloatValue() {
      return this.wrappedType == ConfigType.FLOAT ? ((IConfigFloat)this.wrappedConfig).getMinFloatValue() : 0.0F;
   }

   @Override
   public float getMaxFloatValue() {
      return this.wrappedType == ConfigType.FLOAT ? ((IConfigFloat)this.wrappedConfig).getMaxFloatValue() : 0.0F;
   }

   @Override
   public IConfigOptionListEntry getDefaultOptionListValue() {
      return this.wrappedType == ConfigType.OPTION_LIST ? ((IConfigOptionList)this.wrappedConfig).getDefaultOptionListValue() : null;
   }

   @Override
   public void setOptionListValue(IConfigOptionListEntry value) {
      if (this.wrappedType == ConfigType.OPTION_LIST) {
         ((IConfigOptionList)this.wrappedConfig).setOptionListValue(value);
      }
   }

   @Override
   public IKeybind getKeybind() {
      return this.wrappedType == ConfigType.HOTKEY ? ((IHotkey)this.wrappedConfig).getKeybind() : null;
   }

   @Override
   public void setValueFromJsonElement(JsonElement element) {
      try {
         switch (this.wrappedType) {
            case BOOLEAN:
               ((IConfigBoolean)this.wrappedConfig).setBooleanValue(element.getAsBoolean());
               break;
            case DOUBLE:
               ((IConfigDouble)this.wrappedConfig).setDoubleValue(element.getAsDouble());
               break;
            case FLOAT:
               ((IConfigFloat)this.wrappedConfig).setFloatValue(element.getAsFloat());
               break;
            case INTEGER:
               ((IConfigInteger)this.wrappedConfig).setIntegerValue(element.getAsInt());
               break;
            case COLOR:
               ((IConfigInteger)this.wrappedConfig).setValueFromString(element.getAsString());
               break;
            case OPTION_LIST:
               IConfigOptionList option = (IConfigOptionList)this.wrappedConfig;
               option.setOptionListValue(option.getOptionListValue().fromString(element.getAsString()));
               break;
            case HOTKEY:
               ((IHotkey)this.wrappedConfig).setValueFromJsonElement(element);
               break;
            case STRING:
               ((IConfigValue)this.wrappedConfig).setValueFromString(element.getAsString());
         }
      } catch (Exception e) {
         MaLiLib.LOGGER.warn("Failed to read config value for {} from the JSON config", this.getName(), e);
      }
   }

   @Override
   public JsonElement getAsJsonElement() {
      return (JsonElement)(switch (this.wrappedType) {
         case BOOLEAN -> new JsonPrimitive(((IConfigBoolean)this.wrappedConfig).getBooleanValue());
         case DOUBLE -> new JsonPrimitive(((IConfigDouble)this.wrappedConfig).getDoubleValue());
         case FLOAT -> new JsonPrimitive(((IConfigFloat)this.wrappedConfig).getFloatValue());
         case INTEGER -> new JsonPrimitive(((IConfigInteger)this.wrappedConfig).getIntegerValue());
         case COLOR -> new JsonPrimitive(((IConfigInteger)this.wrappedConfig).getStringValue());
         case OPTION_LIST -> new JsonPrimitive(((IConfigOptionList)this.wrappedConfig).getOptionListValue().getStringValue());
         case HOTKEY -> ((IHotkey)this.wrappedConfig).getAsJsonElement();
         case STRING -> new JsonPrimitive(((IConfigValue)this.wrappedConfig).getStringValue());
         default -> new JsonPrimitive(this.getStringValue());
      });
   }
}
