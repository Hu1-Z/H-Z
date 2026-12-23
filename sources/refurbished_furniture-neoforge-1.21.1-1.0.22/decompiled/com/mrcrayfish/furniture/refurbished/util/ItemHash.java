package com.mrcrayfish.furniture.refurbished.util;

import it.unimi.dsi.fastutil.Hash.Strategy;
import net.minecraft.world.item.Item;

public final class ItemHash implements Strategy<Item> {
   public static final ItemHash INSTANCE = new ItemHash();

   private ItemHash() {
   }

   public int hashCode(Item o) {
      return Item.getId(o);
   }

   public boolean equals(Item a, Item b) {
      return a == b;
   }
}
