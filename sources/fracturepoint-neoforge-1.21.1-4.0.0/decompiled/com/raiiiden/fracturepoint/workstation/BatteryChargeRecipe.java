package com.raiiiden.fracturepoint.workstation;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.raiiiden.fracturepoint.init.FPItems;
import com.raiiiden.fracturepoint.item.BatteryItem;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class BatteryChargeRecipe extends WorkstationRecipe {
   private final Ingredient battery;
   private final Ingredient catalyst;
   private final int energyPerCatalyst;

   public BatteryChargeRecipe(
      Ingredient battery, Ingredient catalyst, int energyPerCatalyst, int processTime, RecipeType<?> type, RecipeSerializer<?> serializer
   ) {
      super(
         List.of(new SizedIngredient(battery, 1), new SizedIngredient(catalyst, 1)),
         new ItemStack((ItemLike)FPItems.BATTERY.get()),
         processTime,
         type,
         serializer
      );
      this.battery = battery;
      this.catalyst = catalyst;
      this.energyPerCatalyst = Math.max(1, energyPerCatalyst);
   }

   public int energyPerCatalyst() {
      return this.energyPerCatalyst;
   }

   @Nullable
   private BatteryChargeRecipe.Charge plan(WorkstationInput inputs) {
      int batterySlot = -1;
      int available = 0;

      for (int slot = 0; slot < inputs.getContainerSize(); slot++) {
         ItemStack stack = inputs.getItem(slot);
         if (!stack.isEmpty()) {
            if (batterySlot < 0 && this.battery.test(stack)) {
               batterySlot = slot;
            } else if (this.catalyst.test(stack)) {
               available += stack.getCount();
            }
         }
      }

      if (batterySlot >= 0 && available > 0) {
         int current = BatteryItem.energy(inputs.getItem(batterySlot));
         int room = 50000 - current;
         if (room <= 0) {
            return null;
         }

         int gained = Math.min(room, this.energyPerCatalyst);
         return new BatteryChargeRecipe.Charge(batterySlot, 1, current + gained);
      } else {
         return null;
      }
   }

   @Override
   public boolean matches(@NotNull WorkstationInput inputs, @NotNull Level level) {
      return this.plan(inputs) != null;
   }

   @NotNull
   @Override
   public ItemStack assemble(@NotNull WorkstationInput inputs, @NotNull Provider registries) {
      BatteryChargeRecipe.Charge charge = this.plan(inputs);
      if (charge == null) {
         return ItemStack.EMPTY;
      }

      ItemStack charged = inputs.getItem(charge.batterySlot()).copy();
      BatteryItem.setEnergy(charged, charge.newEnergy());
      return charged;
   }

   @Override
   public void consume(@NotNull WorkstationInput inputs) {
      BatteryChargeRecipe.Charge charge = this.plan(inputs);
      if (charge != null) {
         inputs.getItem(charge.batterySlot()).shrink(1);
         int remaining = charge.catalystsUsed();

         for (int slot = 0; slot < inputs.getContainerSize() && remaining > 0; slot++) {
            if (slot != charge.batterySlot()) {
               ItemStack stack = inputs.getItem(slot);
               if (!stack.isEmpty() && this.catalyst.test(stack)) {
                  int take = Math.min(remaining, stack.getCount());
                  stack.shrink(take);
                  remaining -= take;
               }
            }
         }

         inputs.setChanged();
      }
   }

   private record Charge(int batterySlot, int catalystsUsed, int newEnergy) {
   }

   public static class Serializer implements RecipeSerializer<BatteryChargeRecipe> {
      private final Supplier<RecipeType<WorkstationRecipe>> type;
      private final MapCodec<BatteryChargeRecipe> codec;
      private final StreamCodec<RegistryFriendlyByteBuf, BatteryChargeRecipe> streamCodec;

      public Serializer(Supplier<RecipeType<WorkstationRecipe>> type) {
         this.type = type;
         this.codec = RecordCodecBuilder.mapCodec(
            instance -> instance.group(
                  Ingredient.CODEC_NONEMPTY.fieldOf("battery").forGetter(recipe -> recipe.battery),
                  Ingredient.CODEC_NONEMPTY.fieldOf("catalyst").forGetter(recipe -> recipe.catalyst),
                  Codec.INT.optionalFieldOf("energyPerCatalyst", 100).forGetter(recipe -> recipe.energyPerCatalyst),
                  Codec.INT.optionalFieldOf("processTime", 300).forGetter(recipe -> recipe.processTime)
               )
               .apply(instance, (battery, catalyst, energy, processTime) -> new BatteryChargeRecipe(battery, catalyst, energy, processTime, type.get(), this))
         );
         this.streamCodec = StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC,
            recipe -> recipe.battery,
            Ingredient.CONTENTS_STREAM_CODEC,
            recipe -> recipe.catalyst,
            ByteBufCodecs.VAR_INT,
            recipe -> recipe.energyPerCatalyst,
            ByteBufCodecs.VAR_INT,
            recipe -> recipe.processTime,
            (battery, catalyst, energy, processTime) -> new BatteryChargeRecipe(battery, catalyst, energy, processTime, type.get(), this)
         );
      }

      public MapCodec<BatteryChargeRecipe> codec() {
         return this.codec;
      }

      public StreamCodec<RegistryFriendlyByteBuf, BatteryChargeRecipe> streamCodec() {
         return this.streamCodec;
      }
   }
}
