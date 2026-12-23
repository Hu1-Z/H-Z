package dev.lootchest.admin;

import com.concorddeco.block.DecoStructureBlock;
import com.concorddeco.block.entity.BoxBlockEntity;
import com.concorddeco.block.entity.WeaponBoxBlockEntity;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

final class Concord {
   static BlockPos anchor(BlockState var0, BlockPos var1) {
      return var0.getBlock() instanceof DecoStructureBlock var2 ? var2.anchorOf(var0, var1) : var1;
   }

   static Map<BlockPos, BlockState> cells(Block var0, BlockPos var1, Direction var2) {
      if (!(var0 instanceof DecoStructureBlock var3)) {
         return Map.of();
      } else {
         LinkedHashMap var4 = new LinkedHashMap();

         for (int var5 = 0; var5 < var3.decoShape().cellCount(); var5++) {
            var4.put(var3.cellPos(var1, var2, var5), var3.stateFor(var2, var5));
         }

         return var4;
      }
   }

   static boolean isStorage(BlockEntity var0) {
      return var0 instanceof BoxBlockEntity || var0 instanceof WeaponBoxBlockEntity;
   }

   static IItemHandler weapons(BlockEntity var0) {
      return var0 instanceof WeaponBoxBlockEntity var1 ? new ItemStackHandler(var1.items()) {
         public int getSlotLimit(int var1x) {
            return 1;
         }

         protected void onContentsChanged(int var1x) {
            var1.setItem(var1x, this.getStackInSlot(var1x));
         }
      } : null;
   }
}
