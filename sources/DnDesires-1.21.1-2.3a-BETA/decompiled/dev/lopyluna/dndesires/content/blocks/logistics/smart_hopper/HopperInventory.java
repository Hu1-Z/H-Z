package dev.lopyluna.dndesires.content.blocks.logistics.smart_hopper;

import dev.lopyluna.dndesires.content.blocks.logistics.special.DirtyInventory;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public class HopperInventory extends DirtyInventory<SmartHopperBE> {
   SmartHopperBE be;

   public HopperInventory(int slots, SmartHopperBE be) {
      super(slots, be, 64, true);
      this.be = be;
   }

   public void setChanged() {
      BlockState state = this.be.getBlockState();
      boolean flag = state.hasProperty(SmartHopperBlock.POWERED) && !(Boolean)state.getValue(SmartHopperBlock.POWERED);
      this.extractionAllowed = flag;
      this.insertionAllowed = flag;
   }

   @Override
   public boolean isItemValid(int slot, @NotNull ItemStack stack) {
      return this.be.filtering.test(stack) ? super.isItemValid(slot, stack) : false;
   }

   @Override
   public void setItem(int slot, @NotNull ItemStack stack) {
      this.stacks.set(slot, stack);
      stack.limitSize(this.getMaxStackSize(stack));
   }

   @NotNull
   @Override
   public ItemStack removeItem(int slot, int count) {
      return ContainerHelper.removeItem(this.stacks, slot, count);
   }

   @Override
   public boolean stillValid(@NotNull Player player) {
      return Container.stillValidBlockEntity(this.be, player);
   }
}
