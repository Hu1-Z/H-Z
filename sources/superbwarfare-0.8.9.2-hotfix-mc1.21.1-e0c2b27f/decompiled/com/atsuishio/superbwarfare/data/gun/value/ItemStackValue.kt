package com.atsuishio.superbwarfare.data.gun.value

import com.atsuishio.superbwarfare.data.gun.value.base.TagValue
import net.minecraft.core.RegistryAccess
import net.minecraft.core.HolderLookup.Provider
import net.minecraft.nbt.CompoundTag
import net.minecraft.world.item.ItemStack

public class ItemStackValue(tag: CompoundTag, name: String, defaultValue: ItemStack = ItemStack.EMPTY) : TagValue<ItemStack> {
   private final val tag: CompoundTag
   private final val name: String
   public open val defaultValue: ItemStack
   private final var cache: ItemStack

   init {
      this.tag = tag
      this.name = name
      var var10001: ItemStack = defaultValue.copy()
      this.defaultValue = var10001
      var10001 = defaultValue.copy()
      this.cache = var10001
   }

   public open fun get(): ItemStack {
      if (!this.cache.isEmpty()) {
         return this.cache
      } else if (this.tag.contains(this.name)) {
         val var10000: ItemStack = ItemStack.parseOptional(RegistryAccess.EMPTY as Provider, this.tag.getCompound(this.name))
         return var10000
      } else {
         return this.defaultValue
      }
   }

   public open fun set(value: ItemStack) {
      if (value sameWith this.defaultValue) {
         this.tag.remove(this.name)
      } else {
         this.tag.put(this.name, value.save(RegistryAccess.EMPTY as Provider))
      }

      val var10001: ItemStack = value.copy()
      this.cache = var10001
   }

   override fun reset() {
      TagValue.DefaultImpls.reset(this)
   }
}
