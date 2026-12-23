package com.tacz.guns.api.util;

import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import org.jetbrains.annotations.ApiStatus.Internal;

public final class LuaNbtAccessor {
   private final Supplier<CompoundTag> reader;
   private final Consumer<Consumer<CompoundTag>> writer;

   public LuaNbtAccessor(CompoundTag nbt) {
      this(() -> nbt, change -> change.accept(nbt));
   }

   private LuaNbtAccessor(Supplier<CompoundTag> reader, Consumer<Consumer<CompoundTag>> writer) {
      this.reader = reader;
      this.writer = writer;
   }

   public static LuaNbtAccessor from(ItemStack stack) {
      return new LuaNbtAccessor(
         () -> ((CustomData)stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).copyTag(),
         change -> stack.update(DataComponents.CUSTOM_DATA, CustomData.EMPTY, data -> data.update(change))
      );
   }

   public static LuaNbtAccessor from(CompoundTag nbt) {
      return new LuaNbtAccessor(nbt);
   }

   public boolean contains(String key) {
      return this.reader.get().contains(key);
   }

   public boolean contains(String key, int type) {
      return this.reader.get().contains(key, type);
   }

   public LuaNbtAccessor newCompoundTag() {
      return from(new CompoundTag());
   }

   public int getInt(String key) {
      return this.reader.get().getInt(key);
   }

   public double getDouble(String key) {
      return this.reader.get().getDouble(key);
   }

   public float getFloat(String key) {
      return this.reader.get().getFloat(key);
   }

   public long getLong(String key) {
      return this.reader.get().getLong(key);
   }

   public String getString(String key) {
      return this.reader.get().getString(key);
   }

   public boolean getBoolean(String key) {
      return this.reader.get().getBoolean(key);
   }

   public boolean getBoolean(CompoundTag nbt, String key) {
      return nbt.getBoolean(key);
   }

   public LuaNbtAccessor getCompound(String key) {
      return !this.reader.get().contains(key, 10) ? null : new LuaNbtAccessor(() -> this.reader.get().getCompound(key), change -> this.writer.accept(root -> {
         if (!root.contains(key, 10)) {
            root.put(key, new CompoundTag());
         }

         change.accept(root.getCompound(key));
      }));
   }

   public void putInt(String key, int value) {
      this.writer.accept(tag -> tag.putInt(key, value));
   }

   public void putDouble(String key, double value) {
      this.writer.accept(tag -> tag.putDouble(key, value));
   }

   public void putFloat(String key, float value) {
      this.writer.accept(tag -> tag.putFloat(key, value));
   }

   public void putLong(String key, long value) {
      this.writer.accept(tag -> tag.putLong(key, value));
   }

   public void putString(String key, String value) {
      this.writer.accept(tag -> tag.putString(key, value));
   }

   public void putBoolean(String key, boolean value) {
      this.writer.accept(tag -> tag.putBoolean(key, value));
   }

   public void putCompound(String key, LuaNbtAccessor value) {
      if (value != null) {
         this.writer.accept(tag -> tag.put(key, value.nbt()));
      }
   }

   @Internal
   public CompoundTag nbt() {
      return this.reader.get().copy();
   }
}
