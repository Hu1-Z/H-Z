package com.atsuishio.superbwarfare.init

import com.atsuishio.superbwarfare.recipe.PotionMortarShellRecipe
import com.atsuishio.superbwarfare.recipe.ResearchingRecipe
import com.atsuishio.superbwarfare.recipe.SmokeDyeRecipe
import com.atsuishio.superbwarfare.recipe.VehicleResetRecipe
import com.atsuishio.superbwarfare.recipe.ResearchingRecipe.Serializer
import com.atsuishio.superbwarfare.recipe.vehicle.VehicleAssemblingRecipe
import com.atsuishio.superbwarfare.recipe.vehicle.VehicleAssemblingRecipeSerializer
import java.util.function.Supplier
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.item.crafting.RecipeSerializer
import net.minecraft.world.item.crafting.RecipeType
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer
import net.neoforged.bus.api.IEventBus
import net.neoforged.neoforge.registries.DeferredHolder
import net.neoforged.neoforge.registries.DeferredRegister
import org.jetbrains.annotations.NotNull

public object ModRecipes {
   @JvmField
   @NotNull
   public final val RECIPE_SERIALIZERS: DeferredRegister<RecipeSerializer<*>>

   @JvmField
   @NotNull
   public final val RECIPE_TYPES: DeferredRegister<RecipeType<*>>

   @JvmField
   @NotNull
   public final val POTION_MORTAR_SHELL_SERIALIZER: DeferredHolder<RecipeSerializer<*>, SimpleCraftingRecipeSerializer<PotionMortarShellRecipe>> =
      INSTANCE.register("potion_mortar_shell", { 
         SimpleCraftingRecipeSerializer(com/atsuishio/superbwarfare/init/ModRecipes##Lambda_1_94())
      })

   @JvmField
   @NotNull
   public final val SMOKE_DYE_SERIALIZER: DeferredHolder<RecipeSerializer<*>, SimpleCraftingRecipeSerializer<SmokeDyeRecipe>> =
      INSTANCE.register("smoke_dye", { 
         SimpleCraftingRecipeSerializer(com/atsuishio/superbwarfare/init/ModRecipes##Lambda_2_94())
      })

   @JvmField
   @NotNull
   public final val VEHICLE_ASSEMBLING_SERIALIZER: DeferredHolder<RecipeSerializer<*>, VehicleAssemblingRecipeSerializer> =
      INSTANCE.register("vehicle_assembling", { 
         VehicleAssemblingRecipeSerializer.INSTANCE
      })

   @JvmField
   @NotNull
   public final val VEHICLE_RESET_SERIALIZER: DeferredHolder<RecipeSerializer<*>, SimpleCraftingRecipeSerializer<VehicleResetRecipe>> =
      INSTANCE.register("vehicle_reset", { 
         SimpleCraftingRecipeSerializer(com/atsuishio/superbwarfare/init/ModRecipes##Lambda_3_94())
      })

   @JvmField
   @NotNull
   public final val RESEARCHING_SERIALIZER: DeferredHolder<RecipeSerializer<*>, Serializer> = INSTANCE.register("researching", { 
      ResearchingRecipe.Serializer.INSTANCE
   })

   @JvmField
   @NotNull
   public final val VEHICLE_ASSEMBLING_TYPE: DeferredHolder<RecipeType<*>, out RecipeType<VehicleAssemblingRecipe>>

   @JvmField
   @NotNull
   public final val RESEARCHING_TYPE: DeferredHolder<RecipeType<*>, out RecipeType<ResearchingRecipe>>

   private fun <T : RecipeSerializer<*>> register(name: String, serializer: () -> T): DeferredHolder<RecipeSerializer<*>, T> {
      val var10000: DeferredHolder = RECIPE_SERIALIZERS.register(name, { 
         `$serializer`() as RecipeSerializer
      } as Supplier)
      return var10000
   }

   public fun register(bus: IEventBus) {
      RECIPE_SERIALIZERS.register(bus)
      RECIPE_TYPES.register(bus)
   }

   @JvmStatic
   fun {
      var var10000: DeferredRegister = DeferredRegister.create(BuiltInRegistries.RECIPE_SERIALIZER, "superbwarfare")
      RECIPE_SERIALIZERS = var10000
      var10000 = DeferredRegister.create(BuiltInRegistries.RECIPE_TYPE, "superbwarfare")
      RECIPE_TYPES = var10000
      val var1: DeferredHolder = RECIPE_TYPES.register("vehicle_assembling", { 
         object : RecipeType<VehicleAssemblingRecipe> {
            public override fun toString(): String {
               "superbwarfare:vehicle_assembling"
            }
         }
      } as Supplier)
      VEHICLE_ASSEMBLING_TYPE = var1
      val var2: DeferredHolder = RECIPE_TYPES.register("researching", { 
         object : RecipeType<ResearchingRecipe> {
            public override fun toString(): String {
               "superbwarfare:researching"
            }
         }
      } as Supplier)
      RESEARCHING_TYPE = var2
   }
}
