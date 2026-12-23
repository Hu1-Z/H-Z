package fi.dy.masa.malilib.interfaces;

public interface IRangeChangeListener {
   void updateAll();

   void updateBetweenX(int var1, int var2);

   void updateBetweenY(int var1, int var2);

   void updateBetweenZ(int var1, int var2);
}
