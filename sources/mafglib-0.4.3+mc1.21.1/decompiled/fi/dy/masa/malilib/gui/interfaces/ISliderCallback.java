package fi.dy.masa.malilib.gui.interfaces;

public interface ISliderCallback {
   int getMaxSteps();

   double getValueRelative();

   void setValueRelative(double var1);

   String getFormattedDisplayValue();
}
