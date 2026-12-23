package bin.cnpcplus.mixin.smelting;

import bin.cnpcplus.smelting.SmeltingFuelRules;
import bin.cnpcplus.smelting.SmeltingRecipeParser;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.cnpcplus.craftingview.RecipeAvailability;
import top.cnpcplus.station.StationOperator;

@Mixin(AbstractFurnaceBlockEntity.class)
public abstract class MixinAbstractFurnaceBlockEntity implements SmeltingFuelRules.FurnaceTypeAccess {
   @Shadow(remap = false)
   private RecipeType<?> recipeType;

   @Override
   public RecipeType<?> cnpcplus$getRecipeType() {
      return this.recipeType;
   }

   @Inject(method = "setRecipeUsed", at = @At("TAIL"), remap = false, require = 1)
   private void cnpcplus$recordOutput(RecipeHolder<?> recipe, CallbackInfo ci) {
      AbstractFurnaceBlockEntity furnace = (AbstractFurnaceBlockEntity)this;
      if (recipe != null && furnace.getLevel() != null && !furnace.getLevel().isClientSide) {
         int count = recipe.value().getResultItem(furnace.getLevel().registryAccess()).getCount();
         if (count > 0) {
            CompoundTag data = furnace.getPersistentData();
            ListTag batches = data.getList("CNPCPlusFurnaceOutputs", 10);
            CompoundTag batch = new CompoundTag();
            batch.putString("Recipe", recipe.id().toString());
            batch.putInt("Count", count);
            batch.put("Output", furnace.getItem(2).save(furnace.getLevel().registryAccess()));
            batches.add(batch);
            int tracked = 0;

            for (int i = batches.size() - 1; i >= 0; i--) {
               CompoundTag row = batches.getCompound(i);
               int kept = Math.min(row.getInt("Count"), Math.max(0, furnace.getItem(2).getCount() - tracked));
               tracked += kept;
               if (kept == 0) {
                  batches.remove(i);
               } else {
                  row.putInt("Count", kept);
               }
            }

            data.put("CNPCPlusFurnaceOutputs", batches);
         }
      }
   }

   @Inject(method = "canBurn", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
   private static void cnpcplus$availability(
      RegistryAccess registries,
      RecipeHolder<?> holder,
      NonNullList<ItemStack> inventory,
      int maxStackSize,
      AbstractFurnaceBlockEntity furnace,
      CallbackInfoReturnable<Boolean> cir
   ) {
      if (holder != null
         && holder.value() instanceof SmeltingRecipeParser.CustomRecipe recipe
         && !RecipeAvailability.allows(recipe.availability, StationOperator.player(furnace))) {
         cir.setReturnValue(false);
      }
   }

   @Inject(method = "canPlaceItem", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
   private void cnpcplus$allowAnyFuelSlot(int slot, ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
      if (slot == 1 && stack != null && !stack.isEmpty()) {
         cir.setReturnValue(true);
      }
   }

   @Inject(method = "getBurnDuration", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
   private void cnpcplus$customFuelBurnTime(ItemStack stack, CallbackInfoReturnable<Integer> cir) {
      Integer custom = SmeltingFuelRules.customBurnTime((AbstractFurnaceBlockEntity)this, stack, false);
      if (custom != null) {
         cir.setReturnValue(custom);
      }
   }
}
