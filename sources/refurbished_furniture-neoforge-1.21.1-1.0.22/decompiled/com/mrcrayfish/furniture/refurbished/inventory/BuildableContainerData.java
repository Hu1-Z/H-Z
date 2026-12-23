package com.mrcrayfish.furniture.refurbished.inventory;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.world.inventory.ContainerData;

public class BuildableContainerData implements ContainerData {
   private final BuildableContainerData.Entry[] entries;

   public BuildableContainerData(Consumer<BuildableContainerData.Builder> builder) {
      Map<Integer, BuildableContainerData.Entry> entries = new LinkedHashMap<>();
      builder.accept((index, getter, setter) -> entries.put(index, new BuildableContainerData.Entry(getter, setter)));
      this.entries = new BuildableContainerData.Entry[entries.size()];
      entries.forEach((index, entry) -> this.entries[index] = entry);
   }

   public int get(int index) {
      return index >= 0 && index < this.entries.length ? this.entries[index].getter.get() : 0;
   }

   public void set(int index, int value) {
      if (index >= 0 && index < this.entries.length) {
         this.entries[index].setter.accept(value);
      }
   }

   public int getCount() {
      return this.entries.length;
   }

   @FunctionalInterface
   public interface Builder {
      void add(Integer var1, Supplier<Integer> var2, Consumer<Integer> var3);
   }

   private record Entry(Supplier<Integer> getter, Consumer<Integer> setter) {
   }
}
