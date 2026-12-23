package com.atsuishio.superbwarfare.tiers

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.init.ModItems
import java.util.EnumMap
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.item.ArmorMaterial
import net.minecraft.world.item.ArmorItem.Type
import net.minecraft.world.item.ArmorMaterial.Layer
import net.minecraft.world.item.crafting.Ingredient
import net.neoforged.neoforge.registries.DeferredHolder
import net.neoforged.neoforge.registries.DeferredRegister
import org.jetbrains.annotations.NotNull

public object ModArmorMaterial {
   public final val MATERIALS: DeferredRegister<ArmorMaterial>

   @JvmField
   @NotNull
   public final val CEMENTED_CARBIDE: DeferredHolder<ArmorMaterial, ArmorMaterial>

   @JvmField
   @NotNull
   public final val STEEL: DeferredHolder<ArmorMaterial, ArmorMaterial>

   @JvmStatic
   fun {
      val var10000: DeferredRegister = DeferredRegister.create(BuiltInRegistries.ARMOR_MATERIAL, "superbwarfare")
      MATERIALS = var10000
      val var0: DeferredHolder = MATERIALS.register("cemented_carbide", { 
         val var0: EnumMap = EnumMap(Type::class.java)
         var0.put(Type.BOOTS as java.lang.Enum, 3)
         var0.put(Type.LEGGINGS as java.lang.Enum, 6)
         var0.put(Type.CHESTPLATE as java.lang.Enum, 8)
         var0.put(Type.HELMET as java.lang.Enum, 3)
         ArmorMaterial(var0, 10, SoundEvents.ARMOR_EQUIP_IRON, { 
            Ingredient.of(arrayOf(ModItems.CEMENTED_CARBIDE_INGOT.value()))
         }, CollectionsKt.listOf(Layer(Mod.Companion.loc("cemented_carbide"))), 4.0F, 0.05F)
      })
      CEMENTED_CARBIDE = var0
      val var1: DeferredHolder = MATERIALS.register("steel", { 
         val var0: EnumMap = EnumMap(Type::class.java)
         var0.put(Type.BOOTS as java.lang.Enum, 2)
         var0.put(Type.LEGGINGS as java.lang.Enum, 5)
         var0.put(Type.CHESTPLATE as java.lang.Enum, 7)
         var0.put(Type.HELMET as java.lang.Enum, 2)
         ArmorMaterial(var0, 9, SoundEvents.ARMOR_EQUIP_IRON, { 
            Ingredient.of(arrayOf(ModItems.STEEL_INGOT.value()))
         }, CollectionsKt.listOf(Layer(Mod.Companion.loc("steel"))), 1.0F, 0.0F)
      })
      STEEL = var1
   }
}
