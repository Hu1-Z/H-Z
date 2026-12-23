package noppes.npcs.items;

import noppes.npcs.api.item.IItemStack;

public interface IMixinItemStack {
   IItemStack getItemStackWrapper();

   void setItemStackWrapper(IItemStack var1);
}
