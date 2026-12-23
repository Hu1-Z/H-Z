package fi.dy.masa.malilib.config;

public interface IConfigHandler {
   default void onConfigsChanged() {
      this.save();
      this.load();
   }

   void load();

   void save();
}
