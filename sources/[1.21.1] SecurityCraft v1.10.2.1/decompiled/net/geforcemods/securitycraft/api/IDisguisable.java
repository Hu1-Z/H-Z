package net.geforcemods.securitycraft.api;

import java.util.Optional;
import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.components.SavedBlockState;
import net.geforcemods.securitycraft.items.ModuleItem;
import net.geforcemods.securitycraft.misc.ModuleType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public interface IDisguisable {
   default ItemStack getDisguisedStack(BlockGetter level, BlockPos pos) {
      if (level != null && level.getBlockEntity(pos) instanceof IModuleInventory be) {
         ItemStack stack = be.isModuleEnabled(ModuleType.DISGUISE) ? be.getModule(ModuleType.DISGUISE) : ItemStack.EMPTY;
         if (!stack.isEmpty()) {
            Block block = ModuleItem.getBlockAddon(stack);
            if (block != null) {
               return new ItemStack(block);
            }
         }
      }

      return this.getDefaultStack();
   }

   default ItemStack getDefaultStack() {
      return new ItemStack((Block)this);
   }

   static boolean shouldPickBlockDisguise(BlockGetter level, BlockPos pos, Player player) {
      return !player.isCreative() && (!(level != null && level.getBlockEntity(pos) instanceof IOwnable ownable) || !ownable.isOwnedBy(player));
   }

   static Optional<BlockState> getDisguisedBlockState(BlockEntity be) {
      return be instanceof IModuleInventory moduleInv && moduleInv.isModuleEnabled(ModuleType.DISGUISE)
         ? getDisguisedBlockStateFromStack(moduleInv.getModule(ModuleType.DISGUISE))
         : Optional.empty();
   }

   static Optional<BlockState> getDisguisedBlockStateFromStack(ItemStack module) {
      SavedBlockState savedBlockState = (SavedBlockState)module.get(SCContent.SAVED_BLOCK_STATE);
      if (savedBlockState != null) {
         BlockState disguisedState = savedBlockState.state();
         if (disguisedState != null && disguisedState.getBlock() != Blocks.AIR) {
            return Optional.of(disguisedState);
         }

         Block block = ModuleItem.getBlockAddon(module);
         if (block != null) {
            return Optional.of(block.defaultBlockState());
         }
      }

      return Optional.empty();
   }
}
