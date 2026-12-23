package dev.lopyluna.dndesires.content.blocks.kinetics.spud_sentry;

import javax.annotation.Nullable;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;

public class SentryItemHandler extends ItemStackHandler {
   public SpudSentryBE be;
   @Nullable
   public ServerLevel level;

   public SentryItemHandler(SpudSentryBE be) {
      super(1);
      this.be = be;
   }

   public boolean set(ItemStack stack) {
      if (this.level == null) {
         return false;
      }

      if (stack.isEmpty()) {
         return false;
      }

      if (!this.be.inputInv.isItemValid(0, stack)) {
         return false;
      }

      this.setStackInSlot(0, stack);
      return true;
   }

   public void set(ItemStack stack, Runnable action) {
      if (this.set(stack)) {
         action.run();
      }
   }

   public void insert(ItemStack stack) {
      ItemStack input = this.getStackInSlot(0);
      if (input.isEmpty()) {
         this.set(stack.copy(), () -> stack.setCount(0));
      } else if (ItemStack.isSameItemSameComponents(input, stack)) {
         int insert = stack.getCount();
         int left = input.getMaxStackSize() - input.getCount();
         int add = Math.min(left, insert);
         if (left > 0) {
            input.grow(add);
            stack.shrink(add);
         }
      }
   }

   public boolean isItemValid(int slot, ItemStack stack) {
      return this.level == null ? false : this.be.canInsert(this.level, stack);
   }

   protected void onContentsChanged(int slot) {
      super.onContentsChanged(slot);
      this.be.notifyUpdate();
   }
}
