package fr.madu59.fwa.compat.scholar;

import io.github.mortuusars.scholar.book.BookColor;
import io.github.mortuusars.scholar.client.chiseled_bookshelf.ChiseledBookshelfColors;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public class ScholarCompat {
   public static final ResourceLocation BOOKS_TEXTURE = ResourceLocation.tryParse("scholar:block/chiseled_bookshelf_untinted_books");
   public static final Map<BlockPos, NonNullList<ItemStack>> STORAGE = new ConcurrentHashMap<>();

   public static int getColor(ItemStack stack, BlockState state, int slot) {
      if (slot < 0 || slot > 5) {
         return ChiseledBookshelfColors.getDefaultTintColorForSlot(state, slot);
      } else {
         return stack.isEmpty() ? -1 : BookColor.of(stack, ChiseledBookshelfColors.getDefaultTintColorForSlot(state, slot));
      }
   }

   public static ItemStack getBookshelfItemStack(BlockPos pos, int slot) {
      return slot >= 0 && slot <= 5 ? (ItemStack)STORAGE.getOrDefault(pos, NonNullList.withSize(6, ItemStack.EMPTY)).get(slot) : ItemStack.EMPTY;
   }
}
