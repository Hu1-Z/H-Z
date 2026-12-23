package fi.dy.masa.malilib.config;

public interface IConfigResettable {
   boolean isModified();

   void resetToDefault();
}
