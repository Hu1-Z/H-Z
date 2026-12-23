package com.atsuishio.superbwarfare.data.gun;

import com.atsuishio.superbwarfare.capability.player.PlayerVariable;
import com.atsuishio.superbwarfare.config.server.AmmoConfigKt;
import com.atsuishio.superbwarfare.init.ModAttachments;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.item.ammo.AmmoSupplierItem;
import java.util.Locale;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;

public enum Ammo {
   HANDGUN(ChatFormatting.GREEN, ModItems.HANDGUN_AMMO),
   RIFLE(ChatFormatting.AQUA, ModItems.RIFLE_AMMO),
   SHOTGUN(ChatFormatting.RED, ModItems.SHOTGUN_AMMO),
   SNIPER(ChatFormatting.GOLD, ModItems.SNIPER_AMMO),
   HEAVY(ChatFormatting.LIGHT_PURPLE, ModItems.HEAVY_AMMO);

   public final String translationKey;
   public final String serializationName;
   public final String name;
   public final String displayName;
   public final Supplier<AmmoSupplierItem> defaultItemSupplier;
   public final ChatFormatting color;
   public DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> dataComponent;

   Ammo(ChatFormatting color, Supplier<AmmoSupplierItem> defaultItemSupplier) {
      this.color = color;
      this.defaultItemSupplier = defaultItemSupplier;
      String name = this.name().toLowerCase(Locale.ROOT);
      this.name = name;
      this.translationKey = "item.superbwarfare.ammo." + name;
      StringBuilder builder = new StringBuilder();
      boolean useUpperCase = true;

      for (char c : name.toCharArray()) {
         if (c == '_') {
            useUpperCase = true;
         } else if (useUpperCase) {
            builder.append(String.valueOf(c).toUpperCase(Locale.ROOT));
            useUpperCase = false;
         } else {
            builder.append(c);
         }
      }

      this.displayName = builder + " Ammo";
      this.serializationName = builder + "Ammo";
   }

   public int getLimit() {
      return AmmoConfigKt.limit(this);
   }

   public int getAmmoBoxLimit() {
      return AmmoConfigKt.ammoBoxLimit(this);
   }

   public ItemStack getItemStack() {
      return this.getItemStack(1);
   }

   public ItemStack getItemStack(int count) {
      return new ItemStack(this.getItem(), count);
   }

   public AmmoSupplierItem getItem() {
      return this.defaultItemSupplier.get();
   }

   public static Ammo getType(String name) {
      for (Ammo type : values()) {
         if (type.serializationName.equals(name)) {
            return type;
         }
      }

      return null;
   }

   public int get(ItemStack stack) {
      Integer count = (Integer)stack.get(this.dataComponent);
      return count == null ? 0 : count;
   }

   public boolean set(ItemStack stack, int count) {
      if (count > this.getAmmoBoxLimit()) {
         return false;
      }

      if (count <= 0) {
         stack.remove(this.dataComponent);
      } else {
         stack.set(this.dataComponent, count);
      }

      return true;
   }

   public boolean add(ItemStack stack, int count) {
      return this.set(stack, this.safeAdd(this.get(stack), count));
   }

   public int get(CompoundTag tag) {
      return tag.getInt(this.serializationName);
   }

   public boolean set(CompoundTag tag, int count) {
      if (count < 0) {
         count = 0;
      }

      if (count > this.getAmmoBoxLimit()) {
         return false;
      }

      if (count == 0) {
         tag.remove(this.serializationName);
      } else {
         tag.putInt(this.serializationName, count);
      }

      return true;
   }

   public boolean add(CompoundTag tag, int count) {
      return this.set(tag, this.safeAdd(this.get(tag), count));
   }

   public int get(PlayerVariable variable) {
      return variable.ammo.getOrDefault(this, 0);
   }

   public boolean set(PlayerVariable variable, int count) {
      if (count < 0) {
         count = 0;
      }

      if (count > this.getLimit()) {
         return false;
      }

      variable.ammo.put(this, count);
      return true;
   }

   public boolean add(PlayerVariable variable, int count) {
      return this.set(variable, this.safeAdd(this.get(variable), count));
   }

   public int get(Entity entity) {
      return this.get((PlayerVariable)entity.getData(ModAttachments.PLAYER_VARIABLE));
   }

   public boolean set(Entity entity, int count) {
      if (!entity.level().isClientSide && count <= this.getLimit()) {
         PlayerVariable cap = ((PlayerVariable)entity.getData(ModAttachments.PLAYER_VARIABLE)).watch();
         this.set(cap, count);
         entity.setData(ModAttachments.PLAYER_VARIABLE, cap);
         cap.sync(entity);
         return true;
      } else {
         return false;
      }
   }

   public boolean add(Entity entity, int count) {
      return this.set(entity, this.safeAdd(this.get(entity), count));
   }

   private int safeAdd(int a, int b) {
      long newCount = (long)a + b;
      if (newCount > 2147483647L) {
         newCount = 2147483647L;
      } else if (newCount < 0L) {
         newCount = 0L;
      }

      return (int)newCount;
   }

   @Override
   public String toString() {
      return this.serializationName;
   }
}
