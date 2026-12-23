package fi.dy.masa.malilib.config;

import fi.dy.masa.malilib.interfaces.IStringValue;

public interface IStringRepresentable extends IStringValue {
   String getDefaultStringValue();

   void setValueFromString(String var1);

   boolean isModified(String var1);
}
