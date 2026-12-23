package top.cnpcplus.drop;

import java.util.List;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.item.ItemStack;
import noppes.npcs.controllers.data.Availability;
import top.cnpcplus.craftingview.RecipeAvailability;
import top.cnpcplus.drop.fx.DropFxCaps;
import top.cnpcplus.drop.fx.DropFxConfig;

public class DropRecipeData {
   public Availability availability = new Availability();
   public int id = -1;
   public String name = "";
   public final ItemStack[] inputs = new ItemStack[]{ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY};
   public ItemStack result = ItemStack.EMPTY;
   public boolean nameOnly = false;
   public String soundId = "";
   public String dim = "";
   public boolean hasBindPos = false;
   public int bindX;
   public int bindY;
   public int bindZ;
   public final List<DropFxConfig> fxs = DropFxCaps.newList();

   public CompoundTag toNBT(Provider registries) {
      CompoundTag t = this.toMetadataNBT(registries);

      for (int i = 0; i < 4; i++) {
         t.put("Input" + i, this.inputs[i].saveOptional(registries));
      }

      t.put("Result", this.result.saveOptional(registries));
      return t;
   }

   public CompoundTag toMetadataNBT(Provider registries) {
      CompoundTag t = new CompoundTag();
      t.putInt("Id", this.id);
      t.putString("Name", this.name == null ? "" : this.name);
      t.putBoolean("NameOnly", this.nameOnly);
      t.put("Availability", this.availability.save(registries, new CompoundTag()));
      t.putString("SoundId", this.soundId == null ? "" : this.soundId);
      t.putString("BindDim", this.dim == null ? "" : this.dim);
      t.putBoolean("BindPos", this.hasBindPos);
      t.putInt("BindX", this.bindX);
      t.putInt("BindY", this.bindY);
      t.putInt("BindZ", this.bindZ);
      ListTag fxList = new ListTag();

      for (DropFxConfig c : this.fxs) {
         fxList.add(c.toNBT());
      }

      t.put("Fx", fxList);
      return t;
   }

   public static DropRecipeData fromMetadataNBT(Provider registries, CompoundTag t) {
      DropRecipeData d = new DropRecipeData();
      if (t == null) {
         return d;
      }

      d.id = t.getInt("Id");
      d.name = t.getString("Name");
      d.nameOnly = t.getBoolean("NameOnly");
      if (t.contains("Availability")) {
         d.availability.load(registries, t.getCompound("Availability"));
      }

      d.soundId = t.getString("SoundId");
      d.dim = t.getString("BindDim");
      d.hasBindPos = t.getBoolean("BindPos");
      d.bindX = t.getInt("BindX");
      d.bindY = t.getInt("BindY");
      d.bindZ = t.getInt("BindZ");
      ListTag fxList = t.getList("Fx", 10);

      for (int i = 0; i < fxList.size(); i++) {
         d.fxs.add(DropFxConfig.fromNBT(fxList.getCompound(i)));
      }

      DropFxCaps.sanitize(d);
      return d;
   }

   public static DropRecipeData fromNBT(Provider registries, CompoundTag t) {
      DropRecipeData d = fromMetadataNBT(registries, t);
      if (t == null) {
         return d;
      }

      for (int i = 0; i < 4; i++) {
         d.inputs[i] = ItemStack.parseOptional(registries, t.getCompound("Input" + i));
      }

      d.result = ItemStack.parseOptional(registries, t.getCompound("Result"));
      return d;
   }

   public int filledInputCount() {
      int n = 0;

      for (ItemStack s : this.inputs) {
         if (!s.isEmpty()) {
            n++;
         }
      }

      return n;
   }

   public DropRecipeData copy() {
      DropRecipeData d = new DropRecipeData();
      d.id = this.id;
      d.name = this.name;
      d.nameOnly = this.nameOnly;
      d.availability = RecipeAvailability.copy(this.availability);
      d.soundId = this.soundId;
      d.dim = this.dim;
      d.hasBindPos = this.hasBindPos;
      d.bindX = this.bindX;
      d.bindY = this.bindY;
      d.bindZ = this.bindZ;

      for (int i = 0; i < 4; i++) {
         d.inputs[i] = this.inputs[i].copy();
      }

      d.result = this.result.copy();

      for (DropFxConfig fx : this.fxs) {
         d.fxs.add(fx.copy());
      }

      return d;
   }
}
