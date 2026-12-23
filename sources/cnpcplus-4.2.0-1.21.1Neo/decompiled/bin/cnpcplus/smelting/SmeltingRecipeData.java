package bin.cnpcplus.smelting;

import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import noppes.npcs.controllers.data.Availability;

public final class SmeltingRecipeData {
   public Availability availability = new Availability();
   public int id = -1;
   public String name = "";
   public ItemStack input = ItemStack.EMPTY;
   public ItemStack fuel = ItemStack.EMPTY;
   public ItemStack output = ItemStack.EMPTY;
   public float cookTime = 200.0F;
   public float xp;
   public boolean blastAllowed;
   public boolean smokerAllowed;
   public boolean genericFuelAllowed;
   public boolean nameOnly;

   public CompoundTag save(Provider registries) {
      CompoundTag tag = new CompoundTag();
      tag.putInt("Id", this.id);
      tag.putString("Name", this.name == null ? "" : this.name);
      tag.put("Input", this.input.saveOptional(registries));
      tag.put("Fuel", this.fuel.saveOptional(registries));
      tag.put("Output", this.output.saveOptional(registries));
      tag.putFloat("CookTime", Float.isFinite(this.cookTime) ? Math.max(0.01F, this.cookTime) : 200.0F);
      tag.putFloat("Xp", Float.isFinite(this.xp) ? this.xp : 0.0F);
      tag.putBoolean("Blast", this.blastAllowed);
      tag.putBoolean("Smoker", this.smokerAllowed);
      tag.putBoolean("GenericFuel", this.genericFuelAllowed);
      tag.putBoolean("NameOnly", this.nameOnly);
      tag.put("Availability", this.availability.save(registries, new CompoundTag()));
      return tag;
   }

   public static SmeltingRecipeData load(Provider registries, CompoundTag tag) {
      SmeltingRecipeData data = new SmeltingRecipeData();
      data.id = tag.getInt("Id");
      data.name = tag.getString("Name");
      if (data.name.length() > 256) {
         data.name = data.name.substring(0, 256);
      }

      data.input = boundedStack(ItemStack.parseOptional(registries, tag.getCompound("Input")));
      data.fuel = boundedStack(ItemStack.parseOptional(registries, tag.getCompound("Fuel")));
      data.output = boundedStack(ItemStack.parseOptional(registries, tag.getCompound("Output")));
      data.cookTime = Float.isFinite(tag.getFloat("CookTime")) ? Math.max(0.01F, tag.getFloat("CookTime")) : 200.0F;
      data.xp = Float.isFinite(tag.getFloat("Xp")) ? tag.getFloat("Xp") : 0.0F;
      data.blastAllowed = tag.getBoolean("Blast");
      data.smokerAllowed = tag.getBoolean("Smoker");
      data.genericFuelAllowed = tag.getBoolean("GenericFuel");
      data.nameOnly = tag.getBoolean("NameOnly");
      if (tag.contains("Availability")) {
         data.availability.load(registries, tag.getCompound("Availability"));
      }

      return data;
   }

   public SmeltingRecipeData copy(Provider registries) {
      return load(registries, this.save(registries));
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
