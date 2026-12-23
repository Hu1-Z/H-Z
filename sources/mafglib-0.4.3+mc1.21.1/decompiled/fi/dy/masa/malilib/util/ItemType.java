package fi.dy.masa.malilib.util;

import java.util.Objects;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public class ItemType {
   private ItemStack stack;
   private final boolean checkNBT;

   public ItemType(ItemStack stack) {
      this(stack, true, true);
   }

   public ItemType(ItemStack stack, boolean copy, boolean checkNBT) {
      this.stack = stack.isEmpty() ? ItemStack.EMPTY : (copy ? stack.copy() : stack);
      this.checkNBT = checkNBT;
   }

   public ItemStack getStack() {
      return this.stack;
   }

   public boolean checkNBT() {
      return this.checkNBT;
   }

   public void setStack(ItemStack stack) {
      this.stack = stack;
   }

   @Override
   public int hashCode() {
      int prime = 31;
      int result = 1;
      result = 31 * result + this.stack.getItem().hashCode();
      if (this.checkNBT()) {
         result = 31 * result + (this.stack.getComponents() != null ? this.stack.getComponents().hashCode() : 0);
      }

      return result;
   }

   @Override
   public boolean equals(Object obj) {
      if (this == obj) {
         return true;
      } else if (obj == null) {
         return false;
      } else if (this.getClass() != obj.getClass()) {
         return false;
      } else {
         ItemType other = (ItemType)obj;
         if (!this.stack.isEmpty() && !other.stack.isEmpty()) {
            return this.stack.getItem() != other.stack.getItem()
               ? false
               : !this.checkNBT() || Objects.equals(this.stack.getComponents(), other.stack.getComponents());
         } else {
            return this.stack.isEmpty() == other.stack.isEmpty();
         }
      }
   }

   @Override
   public String toString() {
      if (this.checkNBT()) {
         ResourceLocation rl = BuiltInRegistries.ITEM.getKey(this.stack.getItem());
         return rl + " " + this.stack.getComponents();
      } else {
         return BuiltInRegistries.ITEM.getKey(this.stack.getItem()).toString();
      }
   }
}
