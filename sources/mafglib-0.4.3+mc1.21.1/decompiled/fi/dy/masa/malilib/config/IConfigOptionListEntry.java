package fi.dy.masa.malilib.config;

public interface IConfigOptionListEntry {
   String getStringValue();

   String getDisplayName();

   IConfigOptionListEntry cycle(boolean var1);

   IConfigOptionListEntry fromString(String var1);
}
