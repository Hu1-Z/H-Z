package top.cnpcplus.mixin;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BrewingStandBlock;
import net.minecraft.world.level.block.entity.BrewingStandBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.cnpcplus.quest.BrewingProductionAccess;
import top.cnpcplus.quest.QuestCraft;
import top.cnpcplus.station.StationOperator;
import top.cnpcplus.station.StationRecipe;
import top.cnpcplus.station.StationRecipes;

@Mixin(value = BrewingStandBlockEntity.class, remap = false)
public class MixinBrewingRecipes implements BrewingProductionAccess {
   @Shadow
   private NonNullList<ItemStack> items;
   @Shadow
   int brewTime;
   @Shadow
   int fuel;
   @Unique
   private int cnpcplus$recipe = -1;
   @Unique
   private ItemStack[] cnpcplus$produced = new ItemStack[]{ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY};
   @Unique
   private int[] cnpcplus$producedRecipes = new int[]{-1, -1, -1};
   @Unique
   private long[] cnpcplus$producedBatches = new long[]{-1L, -1L, -1L};
   @Unique
   private long cnpcplus$brewBatchCounter;

   @Inject(method = "serverTick", at = @At("HEAD"), cancellable = true, require = 1)
   private static void cnpcplus$tick(Level level, BlockPos pos, BlockState state, BrewingStandBlockEntity block, CallbackInfo ci) {
      MixinBrewingRecipes self = (MixinBrewingRecipes)block;
      ItemStack[] inputs = new ItemStack[]{
         (ItemStack)self.items.get(0), (ItemStack)self.items.get(1), (ItemStack)self.items.get(2), (ItemStack)self.items.get(3)
      };
      boolean custom = StationRecipes.hasMatch(1, inputs);
      if (custom || self.cnpcplus$recipe != -1) {
         StationRecipe recipe = StationRecipes.find(1, inputs, StationOperator.player(block));
         if (recipe == null) {
            self.brewTime = 0;
            self.cnpcplus$recipe = -1;
         } else {
            if (self.fuel <= 0 && ((ItemStack)self.items.get(4)).is(Items.BLAZE_POWDER)) {
               ((ItemStack)self.items.get(4)).shrink(1);
               self.fuel = 20;
            }

            if (self.cnpcplus$recipe != recipe.id) {
               self.brewTime = 0;
               self.cnpcplus$recipe = recipe.id;
            }

            if (self.brewTime > 0) {
               if (--self.brewTime == 0) {
                  int[] slots = recipe.matchSlots(inputs);
                  long batch = ++self.cnpcplus$brewBatchCounter;

                  for (int i = 0; i < 3; i++) {
                     ItemStack output = recipe.outputs[slots[i]].copy();
                     self.items.set(i, output);
                     self.cnpcplus$produced[i] = output.copy();
                     self.cnpcplus$producedRecipes[i] = recipe.id;
                     self.cnpcplus$producedBatches[i] = batch;
                  }

                  ((ItemStack)self.items.get(3)).shrink(recipe.inputs[3].getCount());
                  self.cnpcplus$recipe = -1;
                  level.levelEvent(1035, pos, 0);
               }
            } else if (self.fuel > 0) {
               self.fuel--;
               self.brewTime = recipe.time;
            }
         }

         if (state.getBlock() instanceof BrewingStandBlock) {
            BlockState next = state;

            for (int i = 0; i < 3; i++) {
               next = (BlockState)next.setValue(BrewingStandBlock.HAS_BOTTLE[i], !((ItemStack)self.items.get(i)).isEmpty());
            }

            if (next != state) {
               level.setBlock(pos, next, 2);
            }
         }

         block.setChanged();
         ci.cancel();
      }
   }

   @Inject(method = "canPlaceItem", at = @At("RETURN"), cancellable = true, require = 1)
   private void cnpcplus$accept(int slot, ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
      if (slot < 4 && StationRecipes.accepts(1, slot, stack, false)) {
         cir.setReturnValue(true);
      }
   }

   @Inject(method = "loadAdditional", at = @At("TAIL"), require = 1)
   private void cnpcplus$load(CompoundTag tag, Provider registries, CallbackInfo ci) {
      this.cnpcplus$recipe = tag.contains("CNPCPlusBrewRecipe") ? tag.getInt("CNPCPlusBrewRecipe") : -1;
      if (this.cnpcplus$recipe >= 0) {
         this.brewTime = tag.getInt("CNPCPlusBrewTime");
      }

      this.cnpcplus$brewBatchCounter = tag.getLong("CNPCPlusBrewBatchCounter");
      Map<Integer, Long> legacyBatches = new HashMap<>();

      for (int i = 0; i < 3; i++) {
         this.cnpcplus$produced[i] = ItemStack.parseOptional(registries, tag.getCompound("CNPCPlusBrewOutput" + i));
         this.cnpcplus$producedRecipes[i] = tag.contains("CNPCPlusBrewOutputRecipe" + i) ? tag.getInt("CNPCPlusBrewOutputRecipe" + i) : -1;
         String batchKey = "CNPCPlusBrewOutputBatch" + i;
         this.cnpcplus$producedBatches[i] = tag.contains(batchKey)
            ? tag.getLong(batchKey)
            : (
               this.cnpcplus$producedRecipes[i] < 0
                  ? -1L
                  : legacyBatches.computeIfAbsent(this.cnpcplus$producedRecipes[i], ignored -> ++this.cnpcplus$brewBatchCounter)
            );
      }
   }

   @Inject(method = "saveAdditional", at = @At("TAIL"), require = 1)
   private void cnpcplus$save(CompoundTag tag, Provider registries, CallbackInfo ci) {
      tag.putInt("CNPCPlusBrewRecipe", this.cnpcplus$recipe);
      tag.putInt("CNPCPlusBrewTime", this.brewTime);
      tag.putLong("CNPCPlusBrewBatchCounter", this.cnpcplus$brewBatchCounter);

      for (int i = 0; i < 3; i++) {
         tag.put("CNPCPlusBrewOutput" + i, this.cnpcplus$produced[i].saveOptional(registries));
         tag.putInt("CNPCPlusBrewOutputRecipe" + i, this.cnpcplus$producedRecipes[i]);
         tag.putLong("CNPCPlusBrewOutputBatch" + i, this.cnpcplus$producedBatches[i]);
      }
   }

   @Override
   public int cnpcplus$takeBrewOutput(int slot, ItemStack stack) {
      if (slot >= 0 && slot < this.cnpcplus$produced.length && !stack.isEmpty()) {
         ItemStack produced = this.cnpcplus$produced[slot];
         if (!produced.isEmpty() && ItemStack.isSameItemSameComponents(produced, stack)) {
            int count = Math.min(stack.getCount(), produced.getCount());
            produced.shrink(count);
            if (produced.isEmpty()) {
               this.cnpcplus$produced[slot] = ItemStack.EMPTY;
            }

            ((BrewingStandBlockEntity)this).setChanged();
            return count;
         } else {
            return 0;
         }
      } else {
         return 0;
      }
   }

   @Override
   public int cnpcplus$takeBrewRecipe(int slot) {
      if (slot >= 0 && slot < this.cnpcplus$produced.length) {
         int recipe = QuestCraft.takeBrewRecipe(this.cnpcplus$producedRecipes, this.cnpcplus$producedBatches, slot, this.cnpcplus$produced[slot].isEmpty());
         if (recipe >= 0) {
            ((BrewingStandBlockEntity)this).setChanged();
         }

         return recipe;
      } else {
         return -1;
      }
   }
}
