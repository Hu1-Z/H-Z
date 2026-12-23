package top.cnpcplus.smithing;

import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import noppes.npcs.controllers.data.Availability;
import top.cnpcplus.craftingview.RecipeAvailability;

public class SmithingRecipeData {
   public Availability availability = new Availability();
   public int id = -1;
   public boolean shapeless;
   public String name = "";
   public ItemStack template = ItemStack.EMPTY;
   public ItemStack base = ItemStack.EMPTY;
   public ItemStack addition = ItemStack.EMPTY;
   public ItemStack result = ItemStack.EMPTY;
   public boolean nameOnly = false;

   public CompoundTag toNBT(Provider registries) {
      CompoundTag t = new CompoundTag();
      t.putInt("Id", this.id);
      t.putString("Name", this.name == null ? "" : this.name);
      t.putBoolean("NameOnly", this.nameOnly);
      t.putBoolean("CNPCPlusShapeless", this.shapeless);
      t.put("Availability", this.availability.save(registries, new CompoundTag()));
      t.put("Template", this.template.saveOptional(registries));
      t.put("Base", this.base.saveOptional(registries));
      t.put("Addition", this.addition.saveOptional(registries));
      t.put("Result", this.result.saveOptional(registries));
      return t;
   }

   public static SmithingRecipeData fromNBT(Provider registries, CompoundTag t) {
      SmithingRecipeData d = new SmithingRecipeData();
      if (t == null) {
         return d;
      }

      d.id = t.getInt("Id");
      d.shapeless = t.getBoolean("CNPCPlusShapeless");
      d.name = t.getString("Name");
      d.nameOnly = t.getBoolean("NameOnly");
      if (t.contains("Availability")) {
         d.availability.load(registries, t.getCompound("Availability"));
      }

      d.template = ItemStack.parseOptional(registries, t.getCompound("Template"));
      d.base = ItemStack.parseOptional(registries, t.getCompound("Base"));
      d.addition = ItemStack.parseOptional(registries, t.getCompound("Addition"));
      d.result = ItemStack.parseOptional(registries, t.getCompound("Result"));
      return d;
   }

   public SmithingRecipeData copy() {
      SmithingRecipeData d = new SmithingRecipeData();
      d.id = this.id;
      d.name = this.name;
      d.nameOnly = this.nameOnly;
      d.shapeless = this.shapeless;
      d.availability = RecipeAvailability.copy(this.availability);
      d.template = this.template.copy();
      d.base = this.base.copy();
      d.addition = this.addition.copy();
      d.result = this.result.copy();
      return d;
   }
}
