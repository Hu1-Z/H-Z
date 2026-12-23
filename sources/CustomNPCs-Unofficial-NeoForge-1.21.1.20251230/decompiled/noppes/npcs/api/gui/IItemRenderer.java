package noppes.npcs.api.gui;

import noppes.npcs.api.item.IItemStack;

public interface IItemRenderer extends ICustomGuiComponent {
   boolean hasStack();

   IItemStack getStack();

   IItemRenderer setStack(IItemStack var1);

   @Override
   int getWidth();

   @Override
   int getHeight();

   IItemRenderer setHoverBox(int var1, int var2);

   float getScale();

   IItemRenderer setScale(float var1);
}
