package noppes.npcs.api.gui;

public interface IColoredLine extends ICustomGuiComponent {
   int getColor();

   IColoredLine setColor(int var1);

   int getXEnd();

   int getYEnd();

   IColoredLine setEnd(int var1, int var2);

   float getThickness();

   IColoredLine setThickness(float var1);
}
