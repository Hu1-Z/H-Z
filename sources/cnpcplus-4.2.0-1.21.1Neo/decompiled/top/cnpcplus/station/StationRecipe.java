package top.cnpcplus.station;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.function.Predicate;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.util.RecipeMatcher;
import noppes.npcs.controllers.data.Availability;
import top.cnpcplus.craftingview.RecipeAvailability;

public final class StationRecipe {
   public int id = -1;
   public String name = "new";
   public boolean nameOnly;
   public boolean shapeless;
   public int time = 200;
   public int experience;
   public Availability availability = new Availability();
   public final ItemStack[] inputs = new ItemStack[]{ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY};
   public final ItemStack[] outputs = new ItemStack[]{ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY};

   public CompoundTag saveMetadata(Provider registries) {
      CompoundTag tag = new CompoundTag();
      tag.putInt("Id", this.id);
      tag.putString("Name", this.name);
      tag.putBoolean("NameOnly", this.nameOnly);
      tag.putBoolean("Shapeless", this.shapeless);
      tag.putInt("Time", this.time);
      tag.putInt("Experience", this.experience);
      tag.put("Availability", this.availability.save(registries, new CompoundTag()));
      return tag;
   }

   public CompoundTag save(Provider registries) {
      CompoundTag tag = this.saveMetadata(registries);

      for (int i = 0; i < this.inputs.length; i++) {
         tag.put("Input" + i, this.inputs[i].saveOptional(registries));
      }

      for (int i = 0; i < this.outputs.length; i++) {
         tag.put("Output" + i, this.outputs[i].saveOptional(registries));
      }

      return tag;
   }

   public static StationRecipe readMetadata(CompoundTag tag, Provider registries) {
      StationRecipe recipe = new StationRecipe();
      recipe.id = tag.getInt("Id");
      recipe.name = tag.getString("Name");
      recipe.nameOnly = tag.getBoolean("NameOnly");
      recipe.shapeless = tag.getBoolean("Shapeless");
      recipe.time = Math.max(1, Math.min(100000, tag.getInt("Time")));
      recipe.experience = Math.max(-32767, Math.min(32767, tag.getInt("Experience")));
      if (tag.contains("Availability")) {
         recipe.availability.load(registries, tag.getCompound("Availability"));
      }

      return recipe;
   }

   public static StationRecipe read(CompoundTag tag, Provider registries) {
      StationRecipe recipe = readMetadata(tag, registries);

      for (int i = 0; i < recipe.inputs.length; i++) {
         recipe.inputs[i] = ItemStack.parseOptional(registries, tag.getCompound("Input" + i));
      }

      for (int i = 0; i < recipe.outputs.length; i++) {
         recipe.outputs[i] = ItemStack.parseOptional(registries, tag.getCompound("Output" + i));
      }

      return recipe;
   }

   public StationRecipe copy() {
      StationRecipe copy = new StationRecipe();
      copy.id = this.id;
      copy.name = this.name;
      copy.nameOnly = this.nameOnly;
      copy.time = this.time;
      copy.experience = this.experience;
      copy.shapeless = this.shapeless;
      copy.availability = RecipeAvailability.copy(this.availability);

      for (int i = 0; i < this.inputs.length; i++) {
         copy.inputs[i] = this.inputs[i].copy();
      }

      for (int i = 0; i < this.outputs.length; i++) {
         copy.outputs[i] = this.outputs[i].copy();
      }

      return copy;
   }

   public static boolean matches(ItemStack actual, ItemStack template, boolean nameOnly) {
      return template.isEmpty()
         ? actual.isEmpty()
         : !actual.isEmpty()
            && actual.getItem() == template.getItem()
            && actual.getCount() >= template.getCount()
            && (nameOnly ? actual.getHoverName().getString().equals(template.getHoverName().getString()) : ItemStack.isSameItemSameComponents(actual, template));
   }

   public boolean matchesInputs(ItemStack[] actual) {
      return this.matchSlots(actual) != null;
   }

   public int[] matchSlots(ItemStack[] actual) {
      boolean brewing = actual.length == 4;
      int movable = brewing ? 3 : actual.length;
      if (brewing && !matches(actual[3], this.inputs[3], this.nameOnly)) {
         return null;
      }

      if (this.shapeless && movable > 1) {
         ArrayList<Predicate<ItemStack>> required = new ArrayList<>(movable);

         for (int i = 0; i < movable; i++) {
            ItemStack input = this.inputs[i];
            required.add(stack -> (!brewing || stack.getCount() == input.getCount()) && matches(stack, input, this.nameOnly));
         }

         return RecipeMatcher.findMatches(Arrays.asList(actual).subList(0, movable), required);
      } else {
         int[] slots = new int[movable];

         for (int i = 0; i < movable; slots[i] = i++) {
            if (brewing && actual[i].getCount() != this.inputs[i].getCount() || !matches(actual[i], this.inputs[i], this.nameOnly)) {
               return null;
            }
         }

         return slots;
      }
   }
}
