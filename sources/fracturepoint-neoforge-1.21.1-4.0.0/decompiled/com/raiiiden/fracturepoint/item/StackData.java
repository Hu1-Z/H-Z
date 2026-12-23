package com.raiiiden.fracturepoint.item;

import com.raiiiden.fracturepoint.init.FPComponents;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemContainerContents;
import org.jetbrains.annotations.Nullable;

public final class StackData {
   private StackData() {
   }

   @Nullable
   public static CompoundTag tag(ItemStack stack) {
      CustomData data = (CustomData)stack.get(DataComponents.CUSTOM_DATA);
      return data == null ? null : data.getUnsafe();
   }

   public static void edit(ItemStack stack, Consumer<CompoundTag> edit) {
      CustomData.update(DataComponents.CUSTOM_DATA, stack, edit);
   }

   public static ItemStack fitted(ItemStack holder, String key) {
      Map<String, ItemContainerContents> fitted = (Map<String, ItemContainerContents>)holder.get((DataComponentType)FPComponents.FITTED.get());
      ItemContainerContents contents = fitted == null ? null : fitted.get(key);
      return contents == null ? ItemStack.EMPTY : contents.copyOne();
   }

   public static boolean hasFitted(ItemStack holder, String key) {
      Map<String, ItemContainerContents> fitted = (Map<String, ItemContainerContents>)holder.get((DataComponentType)FPComponents.FITTED.get());
      return fitted != null && fitted.containsKey(key);
   }

   public static boolean hasFittedWithPrefix(ItemStack holder, String prefix) {
      Map<String, ItemContainerContents> fitted = (Map<String, ItemContainerContents>)holder.get((DataComponentType)FPComponents.FITTED.get());
      return fitted != null && fitted.keySet().stream().anyMatch(key -> key.startsWith(prefix));
   }

   public static void setFitted(ItemStack holder, String key, ItemStack value) {
      Map<String, ItemContainerContents> current = (Map<String, ItemContainerContents>)holder.get((DataComponentType)FPComponents.FITTED.get());
      Map<String, ItemContainerContents> fitted = current == null ? new HashMap<>() : new HashMap<>(current);
      if (value.isEmpty()) {
         fitted.remove(key);
      } else {
         fitted.put(key, ItemContainerContents.fromItems(List.of(value.copy())));
      }

      if (fitted.isEmpty()) {
         holder.remove((DataComponentType)FPComponents.FITTED.get());
      } else {
         holder.set((DataComponentType)FPComponents.FITTED.get(), Map.copyOf(fitted));
      }
   }
}
