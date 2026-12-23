package fi.dy.masa.malilib.config;

public interface IConfigDouble extends IConfigValue, IConfigSlider {
   double getDoubleValue();

   double getDefaultDoubleValue();

   void setDoubleValue(double var1);

   double getMinDoubleValue();

   double getMaxDoubleValue();
}
