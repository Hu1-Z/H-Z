package fi.dy.masa.malilib.config;

public interface IConfigManager {
   void registerConfigHandler(String var1, IConfigHandler var2);

   void onConfigsChanged(String var1);
}
