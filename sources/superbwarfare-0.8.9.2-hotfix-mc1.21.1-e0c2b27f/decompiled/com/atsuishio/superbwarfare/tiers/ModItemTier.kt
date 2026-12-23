package com.atsuishio.superbwarfare.tiers

import com.atsuishio.superbwarfare.init.ModItems
import java.util.function.Supplier
import kotlin.enums.EnumEntries
import net.minecraft.tags.BlockTags
import net.minecraft.tags.TagKey
import net.minecraft.world.item.Tier
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.level.block.Block

public enum class ModItemTier(uses: Int, speed: Float, damage: Float, enchantmentValue: Int, repairIngredient: Supplier<Ingredient>, denyTag: TagKey<Block>) :
   Tier {
   STEEL,
   CEMENTED_CARBIDE;

   private final val uses: Int
   private final val speed: Float
   private final val damage: Float
   private final val enchantmentValue: Int
   private final val repairIngredient: Supplier<Ingredient>
   private final val denyTag: TagKey<Block>

   public final val ingredient: Ingredient
      public final get() {
         return this.ingredient$delegate.getValue() as Ingredient
      }


   init {
      this.uses = uses
      this.speed = speed
      this.damage = damage
      this.enchantmentValue = enchantmentValue
      this.repairIngredient = repairIngredient
      this.denyTag = denyTag
      this.ingredient$delegate = LazyKt.lazy({ 
         `this$0`.repairIngredient.get() as Ingredient
      })
   }

   public open fun getUses(): Int {
      return this.uses
   }

   public open fun getSpeed(): Float {
      return this.speed
   }

   public open fun getAttackDamageBonus(): Float {
      return this.damage
   }

   public open fun getEnchantmentValue(): Int {
      return this.enchantmentValue
   }

   public open fun getIncorrectBlocksForDrops(): TagKey<Block> {
      return this.denyTag
   }

   public open fun getRepairIngredient(): Ingredient {
      return this.ingredient
   }

   @JvmStatic
   fun getEntries(): EnumEntries<ModItemTier> {
      $ENTRIES
   }

   // $VF: Failed to inline enum fields
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   @JvmStatic
   fun {
      var var10008: Supplier = { 
         Ingredient.of(arrayOf(ModItems.STEEL_INGOT.get()))
      }
      var var10009: TagKey = BlockTags.INCORRECT_FOR_IRON_TOOL
      STEEL = ModItemTier(400, 6.0F, 5.0F, 15, var10008, var10009)
      var10008 = { 
         Ingredient.of(arrayOf(ModItems.CEMENTED_CARBIDE_INGOT.get()))
      }
      var10009 = BlockTags.INCORRECT_FOR_DIAMOND_TOOL
      CEMENTED_CARBIDE = ModItemTier(2000, 8.0F, 8.0F, 18, var10008, var10009)
   }
}
