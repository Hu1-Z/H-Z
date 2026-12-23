package top.cnpcplus.anvil;

import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import noppes.npcs.controllers.data.Availability;
import top.cnpcplus.craftingview.RecipeAvailability;

public class AnvilRecipeData {
   public Availability availability = new Availability();
   public int id = -1;
   public String name = "";
   public ItemStack inputA = ItemStack.EMPTY;
   public ItemStack inputB = ItemStack.EMPTY;
   public ItemStack result = ItemStack.EMPTY;
   public int expCost = 1;
   public boolean nameOnly = false;
   public boolean shapeless;

   public CompoundTag save(Provider registries) {
      CompoundTag t = new CompoundTag();
      t.putInt("Id", this.id);
      t.putString("Name", this.name == null ? "" : this.name);
      t.putInt("ExpCost", this.expCost);
      t.putBoolean("NameOnly", this.nameOnly);
      t.putBoolean("CNPCPlusShapeless", this.shapeless);
      t.put("Availability", this.availability.save(registries, new CompoundTag()));
      t.put("InputA", this.inputA.saveOptional(registries));
      t.put("InputB", this.inputB.saveOptional(registries));
      t.put("Result", this.result.saveOptional(registries));
      return t;
   }

   public static AnvilRecipeData load(Provider registries, CompoundTag t) {
      AnvilRecipeData d = new AnvilRecipeData();
      d.id = t.getInt("Id");
      d.name = t.getString("Name");
      if (d.name.length() > 64) {
         d.name = d.name.substring(0, 64);
      }

      d.expCost = t.contains("ExpCost") ? t.getInt("ExpCost") : 1;
      if (d.expCost < -32767) {
         d.expCost = -32767;
      }

      if (d.expCost > 32767) {
         d.expCost = 32767;
      }

      d.nameOnly = t.getBoolean("NameOnly");
      d.shapeless = t.getBoolean("CNPCPlusShapeless");
      if (t.contains("Availability")) {
         d.availability.load(registries, t.getCompound("Availability"));
      }

      d.inputA = boundedStack(ItemStack.parse(registries, t.getCompound("InputA")).orElse(ItemStack.EMPTY));
      d.inputB = boundedStack(ItemStack.parse(registries, t.getCompound("InputB")).orElse(ItemStack.EMPTY));
      d.result = boundedStack(ItemStack.parse(registries, t.getCompound("Result")).orElse(ItemStack.EMPTY));
      return d;
   }

   public AnvilRecipeData copy() {
      AnvilRecipeData copy = new AnvilRecipeData();
      copy.id = this.id;
      copy.name = this.name;
      copy.inputA = this.inputA.copy();
      copy.inputB = this.inputB.copy();
      copy.result = this.result.copy();
      copy.expCost = this.expCost;
      copy.nameOnly = this.nameOnly;
      copy.shapeless = this.shapeless;
      copy.availability = RecipeAvailability.copy(this.availability);
      return copy;
   }

   private static ItemStack boundedStack(ItemStack stack) {
      if (stack != null && !stack.isEmpty()) {
         stack.setCount(Math.min(stack.getCount(), 64));
         return stack;
      } else {
         return ItemStack.EMPTY;
      }
   }
}
