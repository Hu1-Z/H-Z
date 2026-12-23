package com.atsuishio.superbwarfare.tools

import java.util.function.Consumer
import net.minecraft.core.Holder
import net.minecraft.core.component.DataComponents
import net.minecraft.nbt.CompoundTag
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.component.CustomData
import net.neoforged.neoforge.registries.DeferredHolder

public object NBTTool {
   @JvmStatic
   public fun getTag(stack: ItemStack): CompoundTag {
      val data: CustomData = stack.get(DataComponents.CUSTOM_DATA) as CustomData
      if (data != null) {
         val var10000: CompoundTag = data.copyTag()
         return var10000
      } else {
         return CompoundTag()
      }
   }

   @JvmStatic
   public fun saveTag(stack: ItemStack, tag: CompoundTag) {
      val data: CustomData = stack.get(DataComponents.CUSTOM_DATA) as CustomData
      stack.set(DataComponents.CUSTOM_DATA, CustomData.of((if (data != null) data.copyTag() else CompoundTag()).merge(tag)))
   }

   @JvmStatic
   public fun withTag(item: DeferredHolder<Item, out Item>, count: Int, setter: Consumer<CompoundTag>): ItemStack {
      return withTag(ItemStack(item as Holder, count), setter)
   }

   @JvmStatic
   public fun withTag(item: DeferredHolder<Item, out Item>, setter: Consumer<CompoundTag>): ItemStack {
      return withTag(item, 1, setter)
   }

   @JvmStatic
   public fun withTag(stack: ItemStack, setter: Consumer<CompoundTag>): ItemStack {
      val tag: CompoundTag = CompoundTag()
      setter.accept(tag)
      saveTag(stack, tag)
      return stack
   }
}
