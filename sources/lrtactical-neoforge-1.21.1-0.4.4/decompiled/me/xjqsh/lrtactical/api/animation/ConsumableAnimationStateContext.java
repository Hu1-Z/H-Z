package me.xjqsh.lrtactical.api.animation;

import net.minecraft.world.item.ItemStack;

public class ConsumableAnimationStateContext extends BaseAnimationStateContext {
   private ItemStack currentItem = ItemStack.EMPTY;
   private boolean using = false;
   private int usingTick = 0;

   @Override
   public void setCurrentItem(ItemStack currentItem) {
      this.currentItem = currentItem;
   }

   public ItemStack getCurrentItem() {
      return this.currentItem;
   }

   public int getStackCount() {
      return this.currentItem.getCount();
   }

   public boolean isUsing() {
      return this.using;
   }

   public void setUsing(boolean using) {
      this.using = using;
   }

   public int getUsingTick() {
      return this.usingTick;
   }

   public void setUsingTick(int usingTick) {
      this.usingTick = usingTick;
   }
}
