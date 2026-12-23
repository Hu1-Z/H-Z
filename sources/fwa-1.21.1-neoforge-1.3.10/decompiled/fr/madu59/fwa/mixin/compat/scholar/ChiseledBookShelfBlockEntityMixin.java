package fr.madu59.fwa.mixin.compat.scholar;

import fr.madu59.fwa.compat.scholar.ScholarCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.ChiseledBookShelfBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ChiseledBookShelfBlockEntity.class)
public abstract class ChiseledBookShelfBlockEntityMixin {
   @Shadow
   private NonNullList<ItemStack> items;

   @Inject(method = "setItem", at = @At("HEAD"))
   private void fwa$setItem(int slot, ItemStack stack, CallbackInfo ci) {
      if (stack.is(ItemTags.BOOKSHELF_BOOKS)) {
         this.saveItem(slot);
      }
   }

   @Inject(method = "removeItem", at = @At("HEAD"))
   private void fwa$removeItem(int slot, int count, CallbackInfoReturnable<ItemStack> ci) {
      this.saveItem(slot);
   }

   private void saveItem(int slot) {
      ChiseledBookShelfBlockEntity shelf = (ChiseledBookShelfBlockEntity)this;
      BlockPos blockPos = shelf.getBlockPos().immutable();
      NonNullList<ItemStack> oldItems = ScholarCompat.STORAGE.getOrDefault(blockPos, NonNullList.withSize(6, ItemStack.EMPTY));
      oldItems.set(slot, ((ItemStack)this.items.get(slot)).copy());
      ScholarCompat.STORAGE.put(blockPos, oldItems);
   }
}
