package com.atsuishio.superbwarfare.datagen

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.datagen.ModRecipeProvider.Companion##Lambda_16_1118
import com.atsuishio.superbwarfare.datagen.ModRecipeProvider.Companion##Lambda_39_2377
import com.atsuishio.superbwarfare.datagen.ModRecipeProvider.Companion##Lambda_40_2377
import com.atsuishio.superbwarfare.datagen.ModRecipeProvider.Companion##Lambda_41_2377
import com.atsuishio.superbwarfare.datagen.builder.ResearchingRecipeBuilder
import com.atsuishio.superbwarfare.datagen.builder.VehicleAssemblingRecipeBuilder
import com.atsuishio.superbwarfare.init.ModEntities
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModPerks
import com.atsuishio.superbwarfare.init.ModRarities
import com.atsuishio.superbwarfare.init.ModTags
import com.atsuishio.superbwarfare.init.ModItems.Materials
import com.atsuishio.superbwarfare.perk.Perk
import com.atsuishio.superbwarfare.perk.Perk.Type
import com.atsuishio.superbwarfare.recipe.vehicle.VehicleAssemblingRecipe
import com.atsuishio.superbwarfare.tools.NBTTool
import java.util.concurrent.CompletableFuture
import kotlin.enums.EnumEntries
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.advancements.Criterion
import net.minecraft.core.Holder
import net.minecraft.core.HolderLookup.Provider
import net.minecraft.core.component.DataComponentMap
import net.minecraft.core.component.DataComponents
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.data.PackOutput
import net.minecraft.data.recipes.RecipeBuilder
import net.minecraft.data.recipes.RecipeCategory
import net.minecraft.data.recipes.RecipeOutput
import net.minecraft.data.recipes.RecipeProvider
import net.minecraft.data.recipes.ShapedRecipeBuilder
import net.minecraft.data.recipes.ShapelessRecipeBuilder
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder
import net.minecraft.data.recipes.SmithingTransformRecipeBuilder
import net.minecraft.data.recipes.SpecialRecipeBuilder
import net.minecraft.nbt.CompoundTag
import net.minecraft.resources.ResourceLocation
import net.minecraft.tags.ItemTags
import net.minecraft.tags.TagKey
import net.minecraft.world.entity.EntityType
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.Rarity
import net.minecraft.world.item.alchemy.Potion
import net.minecraft.world.item.alchemy.PotionContents
import net.minecraft.world.item.alchemy.Potions
import net.minecraft.world.item.crafting.BlastingRecipe
import net.minecraft.world.item.crafting.CookingBookCategory
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.item.crafting.RecipeSerializer
import net.minecraft.world.item.crafting.SmeltingRecipe
import net.minecraft.world.item.crafting.Ingredient.TagValue
import net.minecraft.world.level.ItemLike
import net.neoforged.neoforge.common.crafting.DataComponentIngredient
import net.neoforged.neoforge.registries.DeferredHolder

public class ModRecipeProvider(output: PackOutput, registries: CompletableFuture<Provider>) : RecipeProvider(output, registries) {
   protected open fun buildRecipes(writer: RecipeOutput) {
      Companion.buildToolRecipes(writer)
      Companion.buildArmorRecipes(writer)
      Companion.buildAmmoRecipes(writer)
      Companion.buildMaterialRecipes(writer)
      Companion.buildBlockRecipes(writer)
      Companion.buildVehicleRecipes(writer)
      Companion.buildGunRecipes(writer)
      Companion.buildBlueprintRecipes(writer)
      Companion.buildPerkRecipes(writer)
      Companion.buildMiscRecipes(writer)
      Companion.buildSpecialRecipes(writer)
      Companion.buildResearchRecipes(writer)
   }

   @SourceDebugExtension(["SMAP\nModRecipeProvider.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ModRecipeProvider.kt\ncom/atsuishio/superbwarfare/datagen/ModRecipeProvider$Companion\n+ 2 _Maps.kt\nkotlin/collections/MapsKt___MapsKt\n+ 3 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,3576:1\n216#2,2:3577\n1869#3,2:3579\n*S KotlinDebug\n*F\n+ 1 ModRecipeProvider.kt\ncom/atsuishio/superbwarfare/datagen/ModRecipeProvider$Companion\n*L\n1029#1:3577,2\n3168#1:3579,2\n*E\n"])
   public companion object {
      public final val PLATES_COPPER: TagKey<Item>
      public final val PLATES_STEEL: TagKey<Item>
      public final val PLATES_PLASTIC: TagKey<Item>
      public final val INGOTS_STEEL: TagKey<Item>
      public final val INGOTS_LEAD: TagKey<Item>
      public final val INGOTS_SILVER: TagKey<Item>
      public final val INGOTS_TUNGSTEN: TagKey<Item>
      public final val STORAGE_BLOCK_STEEL: TagKey<Item>

      private fun buildToolRecipes(writer: RecipeOutput) {
         var var10000: ShapedRecipeBuilder = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.ARTILLERY_INDICATOR.get() as ItemLike)
            .pattern(" b ")
            .pattern("aca")
            .define('a', Items.SPYGLASS as ItemLike)
            .define('b', ModItems.MONITOR.get() as ItemLike)
            .define('c', ModItems.FIRING_PARAMETERS.get() as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(Items.SPYGLASS as ItemLike), RecipeProvider.has(Items.SPYGLASS as ItemLike))
            var var10002: Mod.Companion = Mod.Companion
         var var10003: java.lang.String = RecipeProvider.getItemName(ModItems.ARTILLERY_INDICATOR.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.ARTILLERY_INDICATOR.get() as ItemLike)
            .requires(ModItems.ARTILLERY_INDICATOR.get() as ItemLike)
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.ARTILLERY_INDICATOR.get() as ItemLike), RecipeProvider.has(ModItems.ARTILLERY_INDICATOR.get() as ItemLike)
            )
            .save(writer, Mod.Companion.loc("${RecipeProvider.getItemName(ModItems.ARTILLERY_INDICATOR.get() as ItemLike)}_clear"))
            var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.STEEL_PIPE.get() as ItemLike)
            .pattern(" a")
            .pattern("a ")
            .define('a', ModItems.STEEL_MATERIALS.barrel.get() as ItemLike)
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.STEEL_MATERIALS.barrel.get() as ItemLike),
               RecipeProvider.has(ModItems.STEEL_MATERIALS.barrel.get() as ItemLike)
            )
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.STEEL_PIPE.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.MEDICAL_KIT.get() as ItemLike, 4)
            .pattern("aba")
            .pattern("bcb")
            .pattern("aba")
            .define('a', Items.STRING as ItemLike)
            .define('b', ItemTags.WOOL_CARPETS)
            .define('c', Items.GOLDEN_APPLE as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(Items.GOLDEN_APPLE as ItemLike), RecipeProvider.has(Items.GOLDEN_APPLE as ItemLike))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.MEDICAL_KIT.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.ARMOR_PLATE.get() as ItemLike, 2)
            .pattern("aba")
            .define('a', Items.STRING as ItemLike)
            .define('b', this.PLATES_STEEL)
            .unlockedBy(RecipeProvider.getHasName(Items.STRING as ItemLike), RecipeProvider.has(Items.STRING as ItemLike))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.ARMOR_PLATE.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.VEHICLE_DAMAGE_ANALYZER.get() as ItemLike)
            .pattern("aba")
            .pattern("aca")
            .pattern("ada")
            .define('a', net.neoforged.neoforge.common.Tags.Items.INGOTS_GOLD)
            .define('b', Items.OBSERVER as ItemLike)
            .define('c', Items.NOTE_BLOCK as ItemLike)
            .define('d', net.neoforged.neoforge.common.Tags.Items.INGOTS_IRON)
            .unlockedBy(RecipeProvider.getHasName(Items.OBSERVER as ItemLike), RecipeProvider.has(Items.OBSERVER as ItemLike))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.VEHICLE_DAMAGE_ANALYZER.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.HAMMER.get() as ItemLike)
            .pattern("aba")
            .pattern(" c ")
            .pattern(" c ")
            .define('a', net.neoforged.neoforge.common.Tags.Items.INGOTS_IRON)
            .define('b', net.neoforged.neoforge.common.Tags.Items.STORAGE_BLOCKS_IRON)
            .define('c', Items.STICK as ItemLike)
            .unlockedBy(
               RecipeProvider.getHasName(Items.IRON_BLOCK as ItemLike), RecipeProvider.has(net.neoforged.neoforge.common.Tags.Items.STORAGE_BLOCKS_IRON)
            )
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.HAMMER.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.GOLDEN_HAMMER.get() as ItemLike)
            .pattern("aba")
            .pattern(" c ")
            .pattern(" c ")
            .define('a', net.neoforged.neoforge.common.Tags.Items.INGOTS_GOLD)
            .define('b', net.neoforged.neoforge.common.Tags.Items.STORAGE_BLOCKS_GOLD)
            .define('c', Items.STICK as ItemLike)
            .unlockedBy(
               RecipeProvider.getHasName(Items.GOLD_BLOCK as ItemLike), RecipeProvider.has(net.neoforged.neoforge.common.Tags.Items.STORAGE_BLOCKS_GOLD)
            )
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.GOLDEN_HAMMER.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.STEEL_HAMMER.get() as ItemLike)
            .pattern("aba")
            .pattern(" c ")
            .pattern(" c ")
            .define('a', this.INGOTS_STEEL)
            .define('b', this.STORAGE_BLOCK_STEEL)
            .define('c', Items.STICK as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(ModItems.STEEL_BLOCK.get() as ItemLike), RecipeProvider.has(this.STORAGE_BLOCK_STEEL))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.STEEL_HAMMER.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.DIAMOND_HAMMER.get() as ItemLike)
            .pattern("aba")
            .pattern(" c ")
            .pattern(" c ")
            .define('a', net.neoforged.neoforge.common.Tags.Items.GEMS_DIAMOND)
            .define('b', net.neoforged.neoforge.common.Tags.Items.STORAGE_BLOCKS_DIAMOND)
            .define('c', Items.STICK as ItemLike)
            .unlockedBy(
               RecipeProvider.getHasName(Items.DIAMOND_BLOCK as ItemLike), RecipeProvider.has(net.neoforged.neoforge.common.Tags.Items.STORAGE_BLOCKS_DIAMOND)
            )
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.DIAMOND_HAMMER.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.CEMENTED_CARBIDE_HAMMER.get() as ItemLike)
            .pattern("aba")
            .pattern(" c ")
            .pattern(" c ")
            .define('a', ModTags.Items.INGOTS_CEMENTED_CARBIDE)
            .define('b', ModTags.Items.STORAGE_BLOCK_CEMENTED_CARBIDE)
            .define('c', Items.STICK as ItemLike)
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.CEMENTED_CARBIDE_BLOCK.get() as ItemLike), RecipeProvider.has(ModTags.Items.STORAGE_BLOCK_CEMENTED_CARBIDE)
            )
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.CEMENTED_CARBIDE_HAMMER.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         val var14: SmithingTransformRecipeBuilder = SmithingTransformRecipeBuilder.smithing(
               Ingredient.of(arrayOf(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE)),
               Ingredient.of(arrayOf(ModItems.CEMENTED_CARBIDE_HAMMER.get())),
               Ingredient.of(net.neoforged.neoforge.common.Tags.Items.STORAGE_BLOCKS_NETHERITE),
               RecipeCategory.MISC,
               ModItems.NETHERITE_HAMMER.get() as Item
            )
            .unlocks(
               RecipeProvider.getHasName(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE as ItemLike),
               RecipeProvider.has(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE as ItemLike)
            )
            .unlocks(
               RecipeProvider.getHasName(ModItems.CEMENTED_CARBIDE_HAMMER.get() as ItemLike),
               RecipeProvider.has(ModItems.CEMENTED_CARBIDE_HAMMER.get() as ItemLike)
            )
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.NETHERITE_HAMMER.get() as ItemLike)
         var14.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.CEMENTED_CARBIDE_SWORD.get() as ItemLike)
            .pattern("a")
            .pattern("a")
            .pattern("b")
            .define('a', ModTags.Items.INGOTS_CEMENTED_CARBIDE)
            .define('b', Items.STICK as ItemLike)
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.CEMENTED_CARBIDE_INGOT.get() as ItemLike),
               RecipeProvider.has(ModItems.CEMENTED_CARBIDE_INGOT.get() as ItemLike)
            )
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.CEMENTED_CARBIDE_SWORD.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.CEMENTED_CARBIDE_PICKAXE.get() as ItemLike)
            .pattern("aaa")
            .pattern(" b ")
            .pattern(" b ")
            .define('a', ModTags.Items.INGOTS_CEMENTED_CARBIDE)
            .define('b', Items.STICK as ItemLike)
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.CEMENTED_CARBIDE_INGOT.get() as ItemLike),
               RecipeProvider.has(ModItems.CEMENTED_CARBIDE_INGOT.get() as ItemLike)
            )
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.CEMENTED_CARBIDE_PICKAXE.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.CEMENTED_CARBIDE_AXE.get() as ItemLike)
            .pattern("aa")
            .pattern("ab")
            .pattern(" b")
            .define('a', ModTags.Items.INGOTS_CEMENTED_CARBIDE)
            .define('b', Items.STICK as ItemLike)
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.CEMENTED_CARBIDE_INGOT.get() as ItemLike),
               RecipeProvider.has(ModItems.CEMENTED_CARBIDE_INGOT.get() as ItemLike)
            )
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.CEMENTED_CARBIDE_AXE.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.CEMENTED_CARBIDE_SHOVEL.get() as ItemLike)
            .pattern("a")
            .pattern("b")
            .pattern("b")
            .define('a', ModTags.Items.INGOTS_CEMENTED_CARBIDE)
            .define('b', Items.STICK as ItemLike)
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.CEMENTED_CARBIDE_INGOT.get() as ItemLike),
               RecipeProvider.has(ModItems.CEMENTED_CARBIDE_INGOT.get() as ItemLike)
            )
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.CEMENTED_CARBIDE_SHOVEL.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.CEMENTED_CARBIDE_HOE.get() as ItemLike)
            .pattern("aa")
            .pattern(" b")
            .pattern(" b")
            .define('a', ModTags.Items.INGOTS_CEMENTED_CARBIDE)
            .define('b', Items.STICK as ItemLike)
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.CEMENTED_CARBIDE_INGOT.get() as ItemLike),
               RecipeProvider.has(ModItems.CEMENTED_CARBIDE_INGOT.get() as ItemLike)
            )
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.CEMENTED_CARBIDE_HOE.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.CROWBAR.get() as ItemLike)
            .pattern("  a")
            .pattern(" b ")
            .pattern("b  ")
            .define('a', this.INGOTS_STEEL)
            .define('b', net.neoforged.neoforge.common.Tags.Items.INGOTS_IRON)
            .unlockedBy(RecipeProvider.getHasName(ModItems.STEEL_INGOT.get() as ItemLike), RecipeProvider.has(this.INGOTS_STEEL))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.CROWBAR.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.MILITARY_SHOVEL.get() as ItemLike)
            .pattern(" aa")
            .pattern(" ba")
            .pattern("a  ")
            .define('a', this.INGOTS_STEEL)
            .define('b', ModTags.Items.INGOTS_CEMENTED_CARBIDE)
            .unlockedBy(RecipeProvider.getHasName(ModItems.STEEL_INGOT.get() as ItemLike), RecipeProvider.has(this.INGOTS_STEEL))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.MILITARY_SHOVEL.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.DEFUSER.get() as ItemLike)
            .pattern("  a")
            .pattern("cb ")
            .pattern(" c ")
            .define('a', this.INGOTS_STEEL)
            .define('b', net.neoforged.neoforge.common.Tags.Items.NUGGETS_IRON)
            .define('c', Items.STICK as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(ModItems.STEEL_INGOT.get() as ItemLike), RecipeProvider.has(this.INGOTS_STEEL))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.DEFUSER.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.DETONATOR.get() as ItemLike)
            .pattern(" a")
            .pattern("bc")
            .define('a', Items.REDSTONE_TORCH as ItemLike)
            .define('b', Items.STONE_BUTTON as ItemLike)
            .define('c', this.PLATES_PLASTIC)
            .unlockedBy(RecipeProvider.getHasName(Items.REDSTONE_TORCH as ItemLike), RecipeProvider.has(Items.REDSTONE_TORCH as ItemLike))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.DETONATOR.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.ELECTRIC_BATON.get() as ItemLike)
            .pattern("  a")
            .pattern(" b ")
            .pattern("c  ")
            .define('a', Items.LIGHTNING_ROD as ItemLike)
            .define('b', ModItems.BATTERY.get() as ItemLike)
            .define('c', this.INGOTS_STEEL)
            .unlockedBy(RecipeProvider.getHasName(Items.LIGHTNING_ROD as ItemLike), RecipeProvider.has(Items.LIGHTNING_ROD as ItemLike))
            .unlockedBy(RecipeProvider.getHasName(ModItems.BATTERY.get() as ItemLike), RecipeProvider.has(ModItems.BATTERY.get() as ItemLike))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.ELECTRIC_BATON.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.KNIFE.get() as ItemLike)
            .pattern(" a")
            .pattern("b ")
            .define('a', this.INGOTS_STEEL)
            .define('b', Items.STICK as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(ModItems.STEEL_INGOT.get() as ItemLike), RecipeProvider.has(this.INGOTS_STEEL))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.KNIFE.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.MONITOR.get() as ItemLike)
            .pattern("a a")
            .pattern("beb")
            .pattern("dcd")
            .define('a', Items.LIGHTNING_ROD as ItemLike)
            .define('b', Items.LEVER as ItemLike)
            .define('c', this.PLATES_PLASTIC)
            .define('d', Items.AMETHYST_SHARD as ItemLike)
            .define('e', net.neoforged.neoforge.common.Tags.Items.GLASS_PANES)
            .unlockedBy(RecipeProvider.getHasName(Items.LIGHTNING_ROD as ItemLike), RecipeProvider.has(Items.LIGHTNING_ROD as ItemLike))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.MONITOR.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.MONITOR.get() as ItemLike)
            .requires(ModItems.MONITOR.get() as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(ModItems.MONITOR.get() as ItemLike), RecipeProvider.has(ModItems.MONITOR.get() as ItemLike))
            .save(writer, Mod.Companion.loc("${RecipeProvider.getItemName(ModItems.MONITOR.get() as ItemLike)}_clear"))
            var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.MORTAR_DEPLOYER.get() as ItemLike)
            .pattern("a ")
            .pattern("bc")
            .define('a', ModItems.MORTAR_BARREL.get() as ItemLike)
            .define('b', ModItems.MORTAR_BIPOD.get() as ItemLike)
            .define('c', ModItems.MORTAR_BASE_PLATE.get() as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(ModItems.MORTAR_BARREL.get() as ItemLike), RecipeProvider.has(ModItems.MORTAR_BARREL.get() as ItemLike))
            .unlockedBy(RecipeProvider.getHasName(ModItems.MORTAR_BIPOD.get() as ItemLike), RecipeProvider.has(ModItems.MORTAR_BIPOD.get() as ItemLike))
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.MORTAR_BASE_PLATE.get() as ItemLike), RecipeProvider.has(ModItems.MORTAR_BASE_PLATE.get() as ItemLike)
            )
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.MORTAR_DEPLOYER.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.T_BATON.get() as ItemLike)
            .pattern("  a")
            .pattern(" a ")
            .pattern("ab ")
            .define('a', net.neoforged.neoforge.common.Tags.Items.INGOTS_IRON)
            .define('b', this.INGOTS_STEEL)
            .unlockedBy(RecipeProvider.getHasName(ModItems.STEEL_INGOT.get() as ItemLike), RecipeProvider.has(this.INGOTS_STEEL))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.T_BATON.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.DPS_GENERATOR_DEPLOYER.get() as ItemLike)
            .pattern("a")
            .pattern("b")
            .pattern("c")
            .define('a', ModItems.TARGET_DEPLOYER.get() as ItemLike)
            .define('b', ModItems.LARGE_MOTOR.get() as ItemLike)
            .define('c', ModItems.CHARGING_STATION.get() as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(ModItems.CHARGING_STATION.get() as ItemLike), RecipeProvider.has(ModItems.CHARGING_STATION.get() as ItemLike))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.DPS_GENERATOR_DEPLOYER.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.TARGET_DEPLOYER.get() as ItemLike)
            .pattern("a")
            .pattern("b")
            .pattern("c")
            .define('a', Items.TARGET as ItemLike)
            .define('b', this.PLATES_STEEL)
            .define('c', Items.ARMOR_STAND as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(Items.TARGET as ItemLike), RecipeProvider.has(Items.TARGET as ItemLike))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.TARGET_DEPLOYER.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
      }

      private fun buildArmorRecipes(writer: RecipeOutput) {
         var var10000: ShapedRecipeBuilder = ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.GE_HELMET_M_35.get() as ItemLike)
            .pattern("aaa")
            .pattern("aba")
            .define('a', this.INGOTS_STEEL)
            .define('b', net.neoforged.neoforge.common.Tags.Items.DYES_BLACK)
            .unlockedBy(RecipeProvider.getHasName(ModItems.STEEL_INGOT.get() as ItemLike), RecipeProvider.has(this.INGOTS_STEEL))
            var var10002: Mod.Companion = Mod.Companion
         var var10003: java.lang.String = RecipeProvider.getItemName(ModItems.GE_HELMET_M_35.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.RU_HELMET_6B47.get() as ItemLike)
            .pattern("aca")
            .pattern("aba")
            .define('a', ModTags.Items.INGOTS_CEMENTED_CARBIDE)
            .define('b', net.neoforged.neoforge.common.Tags.Items.DYES_GREEN)
            .define('c', ModItems.CEMENTED_CARBIDE_INGOT.get() as ItemLike)
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.CEMENTED_CARBIDE_INGOT.get() as ItemLike),
               RecipeProvider.has(ModItems.CEMENTED_CARBIDE_INGOT.get() as ItemLike)
            )
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.RU_HELMET_6B47.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.RU_CHEST_6B43.get() as ItemLike)
            .pattern("aba")
            .pattern("aca")
            .pattern("aaa")
            .define('a', ModTags.Items.INGOTS_CEMENTED_CARBIDE)
            .define('b', net.neoforged.neoforge.common.Tags.Items.DYES_GREEN)
            .define('c', ModItems.CEMENTED_CARBIDE_INGOT.get() as ItemLike)
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.CEMENTED_CARBIDE_INGOT.get() as ItemLike),
               RecipeProvider.has(ModItems.CEMENTED_CARBIDE_INGOT.get() as ItemLike)
            )
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.RU_CHEST_6B43.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.US_HELMET_PASGT.get() as ItemLike)
            .pattern("aca")
            .pattern("aba")
            .define('a', ModTags.Items.INGOTS_CEMENTED_CARBIDE)
            .define('b', net.neoforged.neoforge.common.Tags.Items.SANDS)
            .define('c', ModItems.CEMENTED_CARBIDE_INGOT.get() as ItemLike)
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.CEMENTED_CARBIDE_INGOT.get() as ItemLike),
               RecipeProvider.has(ModItems.CEMENTED_CARBIDE_INGOT.get() as ItemLike)
            )
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.US_HELMET_PASGT.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.US_CHEST_IOTV.get() as ItemLike)
            .pattern("aba")
            .pattern("aca")
            .pattern("aaa")
            .define('a', ModTags.Items.INGOTS_CEMENTED_CARBIDE)
            .define('b', net.neoforged.neoforge.common.Tags.Items.SANDS)
            .define('c', ModItems.CEMENTED_CARBIDE_INGOT.get() as ItemLike)
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.CEMENTED_CARBIDE_INGOT.get() as ItemLike),
               RecipeProvider.has(ModItems.CEMENTED_CARBIDE_INGOT.get() as ItemLike)
            )
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.US_CHEST_IOTV.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         val var6: VehicleAssemblingRecipeBuilder.Companion = VehicleAssemblingRecipeBuilder.Companion
         var var10001: ItemLike = (ItemLike)ModItems.HANDSOME_GOGGLES.get()
         val var7: VehicleAssemblingRecipeBuilder = var6.item(var10001, 1, VehicleAssemblingRecipe.Category.AIRCRAFT)
         var10001 = Items.DISPENSER
         val var8: VehicleAssemblingRecipeBuilder = var7.require(var10001, 8)
         val var16: Item = Items.IRON_TRAPDOOR
         val var9: VehicleAssemblingRecipeBuilder = var8.require(var16 as ItemLike, 8)
         var10001 = (ItemLike)ModItems.LIGHT_ARMAMENT_MODULE.get()
         val var10: VehicleAssemblingRecipeBuilder = var9.require(var10001, 2)
         var10001 = (ItemLike)ModItems.HEAVY_ARMAMENT_MODULE.get()
         val var11: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var10, var10001, 0, 2, null)
         var10001 = (ItemLike)ModItems.MEDIUM_BATTERY_PACK.get()
         val var12: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var11, var10001, 0, 2, null)
         val var20: Item = Items.LEVER
         val var13: VehicleAssemblingRecipeBuilder = var12.require(var20 as ItemLike, 2).require(this.INGOTS_STEEL, 4)
         val var21: TagKey = net.neoforged.neoforge.common.Tags.Items.GLASS_PANES
         val var14: VehicleAssemblingRecipeBuilder = var13.require(var21, 3)
         val var22: java.lang.String = RecipeProvider.getHasName(ModItems.HEAVY_ARMAMENT_MODULE.get() as ItemLike)
         val var27: Criterion = RecipeProvider.has(ModItems.HEAVY_ARMAMENT_MODULE.get() as ItemLike)
         var14.unlockedBy(var22, var27)
            .save(writer, Mod.Companion.loc("${RecipeProvider.getItemName(ModItems.HANDSOME_GOGGLES.get() as ItemLike)}_assembling"))
         }

      private fun buildAmmoRecipes(writer: RecipeOutput) {
         var var10000: ShapedRecipeBuilder = ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.AMMO_BOX.get() as ItemLike)
            .pattern("aba")
            .pattern("aaa")
            .define('a', net.neoforged.neoforge.common.Tags.Items.INGOTS_IRON)
            .define('b', net.neoforged.neoforge.common.Tags.Items.DYES_GREEN)
            .unlockedBy(RecipeProvider.getHasName(Items.IRON_INGOT as ItemLike), RecipeProvider.has(Items.IRON_INGOT as ItemLike))
            var var10002: Mod.Companion = Mod.Companion
         var var10003: java.lang.String = RecipeProvider.getItemName(ModItems.AMMO_BOX.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.LARGE_ANTI_GROUND_MISSILE.get() as ItemLike)
            .pattern(" b ")
            .pattern("ada")
            .pattern("cec")
            .define('a', this.PLATES_COPPER)
            .define('b', ModItems.SEEKER.get() as ItemLike)
            .define('c', ModItems.HIGH_ENERGY_EXPLOSIVES.get() as ItemLike)
            .define('d', Items.TNT as ItemLike)
            .define('e', ModItems.MISSILE_ENGINE.get() as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(ModItems.MISSILE_ENGINE.get() as ItemLike), RecipeProvider.has(ModItems.MISSILE_ENGINE.get() as ItemLike))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.LARGE_ANTI_GROUND_MISSILE.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         val var3: ShapelessRecipeBuilder = ShapelessRecipeBuilder.shapeless(RecipeCategory.COMBAT, ModItems.EXTRA_LARGE_ANTI_GROUND_MISSILE.get() as ItemLike)
            .requires(ModItems.LARGE_ANTI_GROUND_MISSILE.get() as ItemLike, 2)
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.LARGE_ANTI_GROUND_MISSILE.get() as ItemLike),
               RecipeProvider.has(ModItems.LARGE_ANTI_GROUND_MISSILE.get() as ItemLike)
            )
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.EXTRA_LARGE_ANTI_GROUND_MISSILE.get() as ItemLike)
         var3.save(writer, var10002.loc(var10003))
         ShapelessRecipeBuilder.shapeless(RecipeCategory.COMBAT, ModItems.LARGE_ANTI_GROUND_MISSILE.get() as ItemLike, 2)
            .requires(ModItems.EXTRA_LARGE_ANTI_GROUND_MISSILE.get() as ItemLike)
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.LARGE_ANTI_GROUND_MISSILE.get() as ItemLike),
               RecipeProvider.has(ModItems.LARGE_ANTI_GROUND_MISSILE.get() as ItemLike)
            )
            .save(
               writer,
               Mod.Companion.loc("${RecipeProvider.getItemName(ModItems.LARGE_ANTI_GROUND_MISSILE.get() as ItemLike)}_from_extra_large_anti_ground_missile")
            )
            var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.SMALL_ROCKET.get() as ItemLike, 4)
            .pattern(" a ")
            .pattern("bcb")
            .pattern(" d ")
            .define('a', ModItems.FUSEE.get() as ItemLike)
            .define('b', Items.COPPER_INGOT as ItemLike)
            .define('c', ModItems.HIGH_ENERGY_EXPLOSIVES.get() as ItemLike)
            .define('d', ModItems.GRAIN.get() as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(ModItems.FUSEE.get() as ItemLike), RecipeProvider.has(ModItems.FUSEE.get() as ItemLike))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.SMALL_ROCKET.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.RPG_ROCKET_TBG.get() as ItemLike, 2)
            .pattern(" a ")
            .pattern("bcb")
            .pattern(" d ")
            .define('a', ModItems.FUSEE.get() as ItemLike)
            .define('b', Items.IRON_INGOT as ItemLike)
            .define('c', ModItems.HIGH_ENERGY_EXPLOSIVES.get() as ItemLike)
            .define('d', ModItems.GRAIN.get() as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(ModItems.FUSEE.get() as ItemLike), RecipeProvider.has(ModItems.FUSEE.get() as ItemLike))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.RPG_ROCKET_TBG.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.RPG_ROCKET_STANDARD.get() as ItemLike, 2)
            .pattern(" a ")
            .pattern("bcb")
            .pattern("ede")
            .define('a', ModItems.FUSEE.get() as ItemLike)
            .define('b', Items.IRON_INGOT as ItemLike)
            .define('c', this.PLATES_COPPER)
            .define('d', ModItems.GRAIN.get() as ItemLike)
            .define('e', Items.GUNPOWDER as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(ModItems.FUSEE.get() as ItemLike), RecipeProvider.has(ModItems.FUSEE.get() as ItemLike))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.RPG_ROCKET_STANDARD.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.C4_BOMB.get() as ItemLike, 2)
            .pattern("aaa")
            .pattern("aba")
            .pattern("aaa")
            .define('a', ModItems.HIGH_ENERGY_EXPLOSIVES.get() as ItemLike)
            .define('b', Items.CLOCK as ItemLike)
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.HIGH_ENERGY_EXPLOSIVES.get() as ItemLike),
               RecipeProvider.has(ModItems.HIGH_ENERGY_EXPLOSIVES.get() as ItemLike)
            )
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.C4_BOMB.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         ShapedRecipeBuilder(RecipeCategory.COMBAT, NBTTool.withTag(ModItems.C4_BOMB, 2, { tag: CompoundTag ->
               tag.putBoolean("Control", true)
            }))
            .pattern("aaa")
            .pattern("aba")
            .pattern("aaa")
            .define('a', ModItems.HIGH_ENERGY_EXPLOSIVES.get() as ItemLike)
            .define('b', Items.COMPARATOR as ItemLike)
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.HIGH_ENERGY_EXPLOSIVES.get() as ItemLike),
               RecipeProvider.has(ModItems.HIGH_ENERGY_EXPLOSIVES.get() as ItemLike)
            )
            .save(writer, Mod.Companion.loc("${RecipeProvider.getItemName(ModItems.C4_BOMB.get() as ItemLike)}_rc"))
            var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.LARGE_SHELL_AP.get() as ItemLike)
            .pattern("a")
            .pattern("b")
            .define('a', ModItems.AP_HEAD.get() as ItemLike)
            .define('b', ModItems.GRAIN.get() as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(ModItems.AP_HEAD.get() as ItemLike), RecipeProvider.has(ModItems.AP_HEAD.get() as ItemLike))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.LARGE_SHELL_AP.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.BLU_43_MINE.get() as ItemLike, 8)
            .pattern("a")
            .pattern("b")
            .pattern("c")
            .define('a', Items.STONE_PRESSURE_PLATE as ItemLike)
            .define('b', ModItems.HIGH_ENERGY_EXPLOSIVES.get() as ItemLike)
            .define('c', this.PLATES_PLASTIC)
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.HIGH_ENERGY_EXPLOSIVES.get() as ItemLike),
               RecipeProvider.has(ModItems.HIGH_ENERGY_EXPLOSIVES.get() as ItemLike)
            )
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.BLU_43_MINE.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.CLAYMORE_MINE.get() as ItemLike, 2)
            .pattern(" a ")
            .pattern("bcb")
            .pattern("d d")
            .define('a', Items.TRIPWIRE_HOOK as ItemLike)
            .define('b', net.neoforged.neoforge.common.Tags.Items.INGOTS_IRON)
            .define('c', ModItems.HIGH_ENERGY_EXPLOSIVES.get() as ItemLike)
            .define('d', Items.STICK as ItemLike)
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.HIGH_ENERGY_EXPLOSIVES.get() as ItemLike),
               RecipeProvider.has(ModItems.HIGH_ENERGY_EXPLOSIVES.get() as ItemLike)
            )
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.CLAYMORE_MINE.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.EDD.get() as ItemLike, 4)
            .pattern(" a ")
            .pattern("bcb")
            .pattern(" d ")
            .define('a', ModItems.LASER_UNIT.get() as ItemLike)
            .define('b', net.neoforged.neoforge.common.Tags.Items.INGOTS_IRON)
            .define('c', ModItems.HIGH_ENERGY_EXPLOSIVES.get() as ItemLike)
            .define('d', ItemTags.PLANKS)
            .unlockedBy(RecipeProvider.getHasName(ModItems.LASER_UNIT.get() as ItemLike), RecipeProvider.has(ModItems.LASER_UNIT.get() as ItemLike))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.EDD.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.LARGE_SHELL_CM.get() as ItemLike)
            .pattern("a")
            .pattern("b")
            .define('a', ModItems.CM_HEAD.get() as ItemLike)
            .define('b', ModItems.GRAIN.get() as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(ModItems.CM_HEAD.get() as ItemLike), RecipeProvider.has(ModItems.CM_HEAD.get() as ItemLike))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.LARGE_SHELL_CM.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.GRENADE_40MM.get() as ItemLike, 6)
            .pattern(" a ")
            .pattern("bcb")
            .pattern(" d ")
            .define('a', ModItems.FUSEE.get() as ItemLike)
            .define('b', net.neoforged.neoforge.common.Tags.Items.INGOTS_IRON)
            .define('c', ModItems.HIGH_ENERGY_EXPLOSIVES.get() as ItemLike)
            .define('d', ModItems.PRIMER.get() as ItemLike)
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.HIGH_ENERGY_EXPLOSIVES.get() as ItemLike),
               RecipeProvider.has(ModItems.HIGH_ENERGY_EXPLOSIVES.get() as ItemLike)
            )
            .unlockedBy(RecipeProvider.getHasName(ModItems.FUSEE.get() as ItemLike), RecipeProvider.has(ModItems.FUSEE.get() as ItemLike))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.GRENADE_40MM.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.LARGE_SHELL_GS.get() as ItemLike)
            .pattern("a")
            .pattern("b")
            .define('a', ModItems.GS_HEAD.get() as ItemLike)
            .define('b', ModItems.GRAIN.get() as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(ModItems.GS_HEAD.get() as ItemLike), RecipeProvider.has(ModItems.GS_HEAD.get() as ItemLike))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.LARGE_SHELL_GS.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.LARGE_SHELL_WP.get() as ItemLike)
            .pattern("a")
            .pattern("b")
            .define('a', ModItems.WP_HEAD.get() as ItemLike)
            .define('b', ModItems.GRAIN.get() as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(ModItems.WP_HEAD.get() as ItemLike), RecipeProvider.has(ModItems.WP_HEAD.get() as ItemLike))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.LARGE_SHELL_WP.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.HAND_GRENADE.get() as ItemLike, 4)
            .pattern(" a ")
            .pattern("bcb")
            .pattern("bcb")
            .define('a', Items.TRIPWIRE_HOOK as ItemLike)
            .define('b', net.neoforged.neoforge.common.Tags.Items.INGOTS_IRON)
            .define('c', ModItems.HIGH_ENERGY_EXPLOSIVES.get() as ItemLike)
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.HIGH_ENERGY_EXPLOSIVES.get() as ItemLike),
               RecipeProvider.has(ModItems.HIGH_ENERGY_EXPLOSIVES.get() as ItemLike)
            )
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.HAND_GRENADE.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.HANDGUN_AMMO.get() as ItemLike, 64)
            .pattern(" a ")
            .pattern("bcb")
            .pattern(" d ")
            .define('a', net.neoforged.neoforge.common.Tags.Items.INGOTS_COPPER)
            .define('b', this.PLATES_COPPER)
            .define('c', Items.GUNPOWDER as ItemLike)
            .define('d', ModItems.PRIMER.get() as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(ModItems.PRIMER.get() as ItemLike), RecipeProvider.has(ModItems.PRIMER.get() as ItemLike))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.HANDGUN_AMMO.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.LARGE_SHELL_HE.get() as ItemLike)
            .pattern("a")
            .pattern("b")
            .define('a', ModItems.HE_HEAD.get() as ItemLike)
            .define('b', ModItems.GRAIN.get() as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(ModItems.HE_HEAD.get() as ItemLike), RecipeProvider.has(ModItems.HE_HEAD.get() as ItemLike))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.LARGE_SHELL_HE.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.HEAVY_AMMO.get() as ItemLike, 12)
            .pattern(" a ")
            .pattern("bcb")
            .pattern(" d ")
            .define('a', this.INGOTS_STEEL)
            .define('b', net.neoforged.neoforge.common.Tags.Items.INGOTS_COPPER)
            .define('c', Items.GUNPOWDER as ItemLike)
            .define('d', ModItems.PRIMER.get() as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(ModItems.PRIMER.get() as ItemLike), RecipeProvider.has(ModItems.PRIMER.get() as ItemLike))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.HEAVY_AMMO.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.JAVELIN_MISSILE.get() as ItemLike)
            .pattern(" a ")
            .pattern("bcb")
            .pattern(" d ")
            .define('a', ModItems.SEEKER.get() as ItemLike)
            .define('b', net.neoforged.neoforge.common.Tags.Items.INGOTS_IRON)
            .define('c', ModItems.AP_HEAD.get() as ItemLike)
            .define('d', ModItems.MISSILE_ENGINE.get() as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(ModItems.AP_HEAD.get() as ItemLike), RecipeProvider.has(ModItems.AP_HEAD.get() as ItemLike))
            .unlockedBy(RecipeProvider.getHasName(ModItems.MISSILE_ENGINE.get() as ItemLike), RecipeProvider.has(ModItems.MISSILE_ENGINE.get() as ItemLike))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.JAVELIN_MISSILE.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.MEDIUM_ANTI_AIR_MISSILE.get() as ItemLike)
            .pattern("eae")
            .pattern("bcb")
            .pattern(" d ")
            .define('a', ModItems.SEEKER.get() as ItemLike)
            .define('b', net.neoforged.neoforge.common.Tags.Items.INGOTS_IRON)
            .define('c', ModItems.HIGH_ENERGY_EXPLOSIVES.get() as ItemLike)
            .define('d', ModItems.MISSILE_ENGINE.get() as ItemLike)
            .define('e', Items.IRON_BARS as ItemLike)
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.HIGH_ENERGY_EXPLOSIVES.get() as ItemLike),
               RecipeProvider.has(ModItems.HIGH_ENERGY_EXPLOSIVES.get() as ItemLike)
            )
            .unlockedBy(RecipeProvider.getHasName(ModItems.MISSILE_ENGINE.get() as ItemLike), RecipeProvider.has(ModItems.MISSILE_ENGINE.get() as ItemLike))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.MEDIUM_ANTI_AIR_MISSILE.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         val var22: ShapelessRecipeBuilder = ShapelessRecipeBuilder.shapeless(RecipeCategory.COMBAT, ModItems.LARGE_ANTI_AIR_MISSILE.get() as ItemLike)
            .requires(ModItems.MEDIUM_ANTI_AIR_MISSILE.get() as ItemLike, 2)
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.MEDIUM_ANTI_AIR_MISSILE.get() as ItemLike),
               RecipeProvider.has(ModItems.MEDIUM_ANTI_AIR_MISSILE.get() as ItemLike)
            )
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.LARGE_ANTI_AIR_MISSILE.get() as ItemLike)
         var22.save(writer, var10002.loc(var10003))
         ShapelessRecipeBuilder.shapeless(RecipeCategory.COMBAT, ModItems.MEDIUM_ANTI_AIR_MISSILE.get() as ItemLike, 2)
            .requires(ModItems.LARGE_ANTI_AIR_MISSILE.get() as ItemLike)
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.MEDIUM_ANTI_AIR_MISSILE.get() as ItemLike),
               RecipeProvider.has(ModItems.MEDIUM_ANTI_AIR_MISSILE.get() as ItemLike)
            )
            .save(writer, Mod.Companion.loc("${RecipeProvider.getItemName(ModItems.MEDIUM_ANTI_AIR_MISSILE.get() as ItemLike)}_from_large_anti_air_missile"))
            val var23: ShapelessRecipeBuilder = ShapelessRecipeBuilder.shapeless(RecipeCategory.COMBAT, ModItems.MEDIUM_ANTI_GROUND_MISSILE.get() as ItemLike)
            .requires(ModItems.JAVELIN_MISSILE.get() as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(ModItems.JAVELIN_MISSILE.get() as ItemLike), RecipeProvider.has(ModItems.JAVELIN_MISSILE.get() as ItemLike))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.MEDIUM_ANTI_GROUND_MISSILE.get() as ItemLike)
         var23.save(writer, var10002.loc(var10003))
         ShapelessRecipeBuilder.shapeless(RecipeCategory.COMBAT, ModItems.JAVELIN_MISSILE.get() as ItemLike)
            .requires(ModItems.MEDIUM_ANTI_GROUND_MISSILE.get() as ItemLike)
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.MEDIUM_ANTI_GROUND_MISSILE.get() as ItemLike),
               RecipeProvider.has(ModItems.MEDIUM_ANTI_GROUND_MISSILE.get() as ItemLike)
            )
            .save(writer, Mod.Companion.loc("${RecipeProvider.getItemName(ModItems.JAVELIN_MISSILE.get() as ItemLike)}_convert"))
            var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.LUNGE_MINE.get() as ItemLike, 2)
            .pattern(" ba")
            .pattern(" cb")
            .pattern("c  ")
            .define('a', Items.TNT as ItemLike)
            .define('b', ModItems.HIGH_ENERGY_EXPLOSIVES.get() as ItemLike)
            .define('c', Items.STICK as ItemLike)
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.HIGH_ENERGY_EXPLOSIVES.get() as ItemLike),
               RecipeProvider.has(ModItems.HIGH_ENERGY_EXPLOSIVES.get() as ItemLike)
            )
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.LUNGE_MINE.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.M18_SMOKE_GRENADE.get() as ItemLike, 2)
            .pattern(" a ")
            .pattern("bcb")
            .pattern("bdb")
            .define('a', Items.TRIPWIRE_HOOK as ItemLike)
            .define('b', net.neoforged.neoforge.common.Tags.Items.NUGGETS_IRON)
            .define('c', Items.WHEAT as ItemLike)
            .define('d', Items.GUNPOWDER as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(Items.TRIPWIRE_HOOK as ItemLike), RecipeProvider.has(Items.TRIPWIRE_HOOK as ItemLike))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.M18_SMOKE_GRENADE.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         ShapelessRecipeBuilder.shapeless(RecipeCategory.COMBAT, ModItems.VEHICLE_SMOKE_AMMO.get() as ItemLike, 1)
            .requires(ModItems.M18_SMOKE_GRENADE.get() as ItemLike, 1)
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.M18_SMOKE_GRENADE.get() as ItemLike), RecipeProvider.has(ModItems.M18_SMOKE_GRENADE.get() as ItemLike)
            )
            .save(writer, Mod.Companion.loc("${RecipeProvider.getItemName(ModItems.VEHICLE_SMOKE_AMMO.get() as ItemLike)}_from_m18_smoke_grenade"))
            ShapelessRecipeBuilder.shapeless(RecipeCategory.COMBAT, ModItems.M18_SMOKE_GRENADE.get() as ItemLike, 1)
            .requires(ModItems.VEHICLE_SMOKE_AMMO.get() as ItemLike, 1)
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.VEHICLE_SMOKE_AMMO.get() as ItemLike), RecipeProvider.has(ModItems.VEHICLE_SMOKE_AMMO.get() as ItemLike)
            )
            .save(writer, Mod.Companion.loc("${RecipeProvider.getItemName(ModItems.M18_SMOKE_GRENADE.get() as ItemLike)}_from_vehicle_smoke_ammo"))
            val var26: ShapelessRecipeBuilder = ShapelessRecipeBuilder.shapeless(RecipeCategory.COMBAT, ModItems.FLYING_FLARE_AMMO.get() as ItemLike, 16)
            .requires(Items.BLAZE_POWDER as ItemLike)
            .requires(Items.GUNPOWDER as ItemLike)
            .requires(ModTags.commonItemTag("dusts/iron"))
            .unlockedBy(RecipeProvider.getHasName(Items.BLAZE_POWDER as ItemLike), RecipeProvider.has(Items.BLAZE_POWDER as ItemLike))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.FLYING_FLARE_AMMO.get() as ItemLike)
         var26.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.MEDIUM_AERIAL_BOMB.get() as ItemLike)
            .pattern(" c ")
            .pattern("dad")
            .pattern(" b ")
            .define('a', Items.TNT as ItemLike)
            .define('b', net.neoforged.neoforge.common.Tags.Items.INGOTS_IRON)
            .define('c', ModItems.FUSEE.get() as ItemLike)
            .define('d', ModItems.HIGH_ENERGY_EXPLOSIVES.get() as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(ModItems.FUSEE.get() as ItemLike), RecipeProvider.has(ModItems.FUSEE.get() as ItemLike))
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.HIGH_ENERGY_EXPLOSIVES.get() as ItemLike),
               RecipeProvider.has(ModItems.HIGH_ENERGY_EXPLOSIVES.get() as ItemLike)
            )
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.MEDIUM_AERIAL_BOMB.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.MEDIUM_ROCKET_AP.get() as ItemLike)
            .pattern("a")
            .pattern("b")
            .pattern("b")
            .define('a', ModItems.AP_HEAD.get() as ItemLike)
            .define('b', ModItems.SMALL_ROCKET.get() as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(ModItems.AP_HEAD.get() as ItemLike), RecipeProvider.has(ModItems.AP_HEAD.get() as ItemLike))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.MEDIUM_ROCKET_AP.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.MEDIUM_ROCKET_CM.get() as ItemLike)
            .pattern("a")
            .pattern("b")
            .pattern("b")
            .define('a', ModItems.CM_HEAD.get() as ItemLike)
            .define('b', ModItems.SMALL_ROCKET.get() as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(ModItems.CM_HEAD.get() as ItemLike), RecipeProvider.has(ModItems.CM_HEAD.get() as ItemLike))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.MEDIUM_ROCKET_CM.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.MEDIUM_ROCKET_HE.get() as ItemLike)
            .pattern("a")
            .pattern("b")
            .pattern("b")
            .define('a', ModItems.HE_HEAD.get() as ItemLike)
            .define('b', ModItems.SMALL_ROCKET.get() as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(ModItems.HE_HEAD.get() as ItemLike), RecipeProvider.has(ModItems.HE_HEAD.get() as ItemLike))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.MEDIUM_ROCKET_HE.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.MORTAR_SHELL.get() as ItemLike, 8)
            .pattern(" a ")
            .pattern("bcb")
            .pattern(" d ")
            .define('a', ModItems.FUSEE.get() as ItemLike)
            .define('b', this.INGOTS_STEEL)
            .define('c', ModItems.HIGH_ENERGY_EXPLOSIVES.get() as ItemLike)
            .define('d', ModItems.GRAIN.get() as ItemLike)
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.HIGH_ENERGY_EXPLOSIVES.get() as ItemLike),
               RecipeProvider.has(ModItems.HIGH_ENERGY_EXPLOSIVES.get() as ItemLike)
            )
            .unlockedBy(RecipeProvider.getHasName(ModItems.GRAIN.get() as ItemLike), RecipeProvider.has(ModItems.GRAIN.get() as ItemLike))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.MORTAR_SHELL.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.MORTAR_SHELL_WP.get() as ItemLike, 8)
            .pattern("eaf")
            .pattern("bcb")
            .pattern("fde")
            .define('a', ModItems.FUSEE.get() as ItemLike)
            .define('b', this.INGOTS_STEEL)
            .define('c', Items.GUNPOWDER as ItemLike)
            .define('d', ModItems.GRAIN.get() as ItemLike)
            .define('e', Items.BLAZE_POWDER as ItemLike)
            .define('f', Items.BONE_MEAL as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(Items.BLAZE_POWDER as ItemLike), RecipeProvider.has(Items.BLAZE_POWDER as ItemLike))
            .unlockedBy(RecipeProvider.getHasName(ModItems.GRAIN.get() as ItemLike), RecipeProvider.has(ModItems.GRAIN.get() as ItemLike))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.MORTAR_SHELL_WP.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.MORTAR_SHELL_SMOKE.get() as ItemLike, 8)
            .pattern(" a ")
            .pattern("bcb")
            .pattern(" d ")
            .define('a', ModItems.FUSEE.get() as ItemLike)
            .define('b', this.INGOTS_STEEL)
            .define('c', Items.WHEAT as ItemLike)
            .define('d', ModItems.GRAIN.get() as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(Items.WHEAT as ItemLike), RecipeProvider.has(Items.WHEAT as ItemLike))
            .unlockedBy(RecipeProvider.getHasName(ModItems.GRAIN.get() as ItemLike), RecipeProvider.has(ModItems.GRAIN.get() as ItemLike))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.MORTAR_SHELL_SMOKE.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.PTKM_1R.get() as ItemLike)
            .pattern(" b ")
            .pattern("dad")
            .pattern("ece")
            .define('a', Items.GUNPOWDER as ItemLike)
            .define('b', ModItems.LARGE_SHELL_AP.get() as ItemLike)
            .define('c', Items.CALIBRATED_SCULK_SENSOR as ItemLike)
            .define('d', net.neoforged.neoforge.common.Tags.Items.INGOTS_IRON)
            .define('e', Items.IRON_BARS as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(ModItems.LARGE_SHELL_AP.get() as ItemLike), RecipeProvider.has(ModItems.LARGE_SHELL_AP.get() as ItemLike))
            .unlockedBy(RecipeProvider.getHasName(Items.CALIBRATED_SCULK_SENSOR as ItemLike), RecipeProvider.has(Items.CALIBRATED_SCULK_SENSOR as ItemLike))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.PTKM_1R.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.RGO_GRENADE.get() as ItemLike, 4)
            .pattern("abc")
            .pattern("aba")
            .pattern(" da")
            .define('a', net.neoforged.neoforge.common.Tags.Items.INGOTS_IRON)
            .define('b', ModItems.HIGH_ENERGY_EXPLOSIVES.get() as ItemLike)
            .define('c', Items.TRIPWIRE_HOOK as ItemLike)
            .define('d', Items.STONE_BUTTON as ItemLike)
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.HIGH_ENERGY_EXPLOSIVES.get() as ItemLike),
               RecipeProvider.has(ModItems.HIGH_ENERGY_EXPLOSIVES.get() as ItemLike)
            )
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.RGO_GRENADE.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.RIFLE_AMMO.get() as ItemLike, 48)
            .pattern(" a ")
            .pattern("bcb")
            .pattern(" d ")
            .define('a', this.INGOTS_STEEL)
            .define('b', this.PLATES_COPPER)
            .define('c', Items.GUNPOWDER as ItemLike)
            .define('d', ModItems.PRIMER.get() as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(ModItems.PRIMER.get() as ItemLike), RecipeProvider.has(ModItems.PRIMER.get() as ItemLike))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.RIFLE_AMMO.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.SHOTGUN_AMMO.get() as ItemLike, 24)
            .pattern(" a ")
            .pattern("bcb")
            .pattern(" d ")
            .define('a', this.INGOTS_LEAD)
            .define('b', this.PLATES_COPPER)
            .define('c', Items.GUNPOWDER as ItemLike)
            .define('d', ModItems.PRIMER.get() as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(ModItems.PRIMER.get() as ItemLike), RecipeProvider.has(ModItems.PRIMER.get() as ItemLike))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.SHOTGUN_AMMO.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.SNIPER_AMMO.get() as ItemLike, 16)
            .pattern(" a ")
            .pattern("bcb")
            .pattern(" d ")
            .define('a', this.INGOTS_TUNGSTEN)
            .define('b', this.PLATES_COPPER)
            .define('c', Items.GUNPOWDER as ItemLike)
            .define('d', ModItems.PRIMER.get() as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(ModItems.PRIMER.get() as ItemLike), RecipeProvider.has(ModItems.PRIMER.get() as ItemLike))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.SNIPER_AMMO.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.SMALL_SHELL_AP.get() as ItemLike, 8)
            .pattern(" a ")
            .pattern("bcb")
            .pattern(" d ")
            .define('a', ModItems.TUNGSTEN_ROD.get() as ItemLike)
            .define('b', net.neoforged.neoforge.common.Tags.Items.INGOTS_COPPER)
            .define('c', Items.GUNPOWDER as ItemLike)
            .define('d', ModItems.PRIMER.get() as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(ModItems.PRIMER.get() as ItemLike), RecipeProvider.has(ModItems.PRIMER.get() as ItemLike))
            .unlockedBy(RecipeProvider.getHasName(ModItems.TUNGSTEN_ROD.get() as ItemLike), RecipeProvider.has(ModItems.TUNGSTEN_ROD.get() as ItemLike))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.SMALL_SHELL_AP.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.SMALL_SHELL_HE.get() as ItemLike, 8)
            .pattern(" a ")
            .pattern("bcb")
            .pattern(" d ")
            .define('a', this.INGOTS_STEEL)
            .define('b', net.neoforged.neoforge.common.Tags.Items.INGOTS_COPPER)
            .define('c', ModItems.HIGH_ENERGY_EXPLOSIVES.get() as ItemLike)
            .define('d', ModItems.PRIMER.get() as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(ModItems.PRIMER.get() as ItemLike), RecipeProvider.has(ModItems.PRIMER.get() as ItemLike))
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.HIGH_ENERGY_EXPLOSIVES.get() as ItemLike),
               RecipeProvider.has(ModItems.HIGH_ENERGY_EXPLOSIVES.get() as ItemLike)
            )
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.SMALL_SHELL_HE.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.SMALL_SHELL_GS.get() as ItemLike, 12)
            .pattern(" a ")
            .pattern("bcb")
            .pattern(" d ")
            .define('a', this.INGOTS_LEAD)
            .define('b', net.neoforged.neoforge.common.Tags.Items.INGOTS_COPPER)
            .define('c', Items.GUNPOWDER as ItemLike)
            .define('d', ModItems.PRIMER.get() as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(ModItems.PRIMER.get() as ItemLike), RecipeProvider.has(ModItems.PRIMER.get() as ItemLike))
            .unlockedBy(RecipeProvider.getHasName(ModItems.LEAD_INGOT.get() as ItemLike), RecipeProvider.has(ModItems.LEAD_INGOT.get() as ItemLike))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.SMALL_SHELL_GS.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.SMALL_SHELL_AA.get() as ItemLike, 16)
            .pattern(" a ")
            .pattern("bcb")
            .pattern(" d ")
            .define('a', Items.IRON_INGOT as ItemLike)
            .define('b', net.neoforged.neoforge.common.Tags.Items.INGOTS_COPPER)
            .define('c', Items.GUNPOWDER as ItemLike)
            .define('d', ModItems.PRIMER.get() as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(ModItems.PRIMER.get() as ItemLike), RecipeProvider.has(ModItems.PRIMER.get() as ItemLike))
            .unlockedBy(RecipeProvider.getHasName(Items.IRON_INGOT as ItemLike), RecipeProvider.has(Items.IRON_INGOT as ItemLike))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.SMALL_SHELL_AA.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.MEDIUM_SHELL_AP.get() as ItemLike, 4)
            .pattern(" a ")
            .pattern("bcb")
            .pattern(" d ")
            .define('a', ModItems.TUNGSTEN_ROD.get() as ItemLike)
            .define('b', this.INGOTS_STEEL)
            .define('c', Items.GUNPOWDER as ItemLike)
            .define('d', ModItems.PRIMER.get() as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(ModItems.PRIMER.get() as ItemLike), RecipeProvider.has(ModItems.PRIMER.get() as ItemLike))
            .unlockedBy(RecipeProvider.getHasName(ModItems.TUNGSTEN_ROD.get() as ItemLike), RecipeProvider.has(ModItems.TUNGSTEN_ROD.get() as ItemLike))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.MEDIUM_SHELL_AP.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.MEDIUM_SHELL_HE.get() as ItemLike, 4)
            .pattern(" a ")
            .pattern("aca")
            .pattern(" d ")
            .define('a', this.INGOTS_STEEL)
            .define('c', ModItems.HIGH_ENERGY_EXPLOSIVES.get() as ItemLike)
            .define('d', ModItems.PRIMER.get() as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(ModItems.PRIMER.get() as ItemLike), RecipeProvider.has(ModItems.PRIMER.get() as ItemLike))
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.HIGH_ENERGY_EXPLOSIVES.get() as ItemLike),
               RecipeProvider.has(ModItems.HIGH_ENERGY_EXPLOSIVES.get() as ItemLike)
            )
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.MEDIUM_SHELL_HE.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.MEDIUM_SHELL_GS.get() as ItemLike, 6)
            .pattern(" a ")
            .pattern("bcb")
            .pattern(" d ")
            .define('a', this.INGOTS_LEAD)
            .define('b', this.INGOTS_STEEL)
            .define('c', Items.GUNPOWDER as ItemLike)
            .define('d', ModItems.PRIMER.get() as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(ModItems.PRIMER.get() as ItemLike), RecipeProvider.has(ModItems.PRIMER.get() as ItemLike))
            .unlockedBy(RecipeProvider.getHasName(ModItems.LEAD_INGOT.get() as ItemLike), RecipeProvider.has(ModItems.LEAD_INGOT.get() as ItemLike))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.MEDIUM_SHELL_GS.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.MEDIUM_SHELL_AA.get() as ItemLike, 8)
            .pattern(" a ")
            .pattern("bcb")
            .pattern(" d ")
            .define('a', ModItems.FUSEE.get() as ItemLike)
            .define('b', net.neoforged.neoforge.common.Tags.Items.INGOTS_COPPER)
            .define('c', Items.GUNPOWDER as ItemLike)
            .define('d', ModItems.PRIMER.get() as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(ModItems.PRIMER.get() as ItemLike), RecipeProvider.has(ModItems.PRIMER.get() as ItemLike))
            .unlockedBy(RecipeProvider.getHasName(ModItems.FUSEE.get() as ItemLike), RecipeProvider.has(ModItems.FUSEE.get() as ItemLike))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.MEDIUM_SHELL_AA.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.SWARM_DRONE.get() as ItemLike, 4)
            .pattern(" a ")
            .pattern("bcb")
            .pattern("ded")
            .define('a', ModItems.SEEKER.get() as ItemLike)
            .define('b', ModItems.PROPELLER.get() as ItemLike)
            .define('c', ModItems.MOTOR.get() as ItemLike)
            .define('d', ModItems.HIGH_ENERGY_EXPLOSIVES.get() as ItemLike)
            .define('e', ModItems.CELL.get() as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(ModItems.PROPELLER.get() as ItemLike), RecipeProvider.has(ModItems.PROPELLER.get() as ItemLike))
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.HIGH_ENERGY_EXPLOSIVES.get() as ItemLike),
               RecipeProvider.has(ModItems.HIGH_ENERGY_EXPLOSIVES.get() as ItemLike)
            )
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.SWARM_DRONE.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.TASER_ELECTRODE.get() as ItemLike, 4)
            .pattern("a a")
            .pattern("b b")
            .pattern("b b")
            .define('a', Items.LIGHTNING_ROD as ItemLike)
            .define('b', Items.STRING as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(Items.LIGHTNING_ROD as ItemLike), RecipeProvider.has(Items.LIGHTNING_ROD as ItemLike))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.TASER_ELECTRODE.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.TM_62.get() as ItemLike, 2)
            .pattern("cac")
            .pattern("bbb")
            .pattern("bbb")
            .define('a', Items.STONE_PRESSURE_PLATE as ItemLike)
            .define('b', ModItems.HIGH_ENERGY_EXPLOSIVES.get() as ItemLike)
            .define('c', Items.GREEN_CONCRETE as ItemLike)
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.HIGH_ENERGY_EXPLOSIVES.get() as ItemLike),
               RecipeProvider.has(ModItems.HIGH_ENERGY_EXPLOSIVES.get() as ItemLike)
            )
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.TM_62.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
      }

      private fun buildMaterialRecipes(writer: RecipeOutput) {
         var var10002: ModItems.Materials = ModItems.IRON_MATERIALS
         val var10003: Item = Items.IRON_INGOT
         this.generateMaterialRecipes(writer, var10002, var10003 as ItemLike)
         var10002 = ModItems.STEEL_MATERIALS
         val var128: TagKey = this.INGOTS_STEEL
         var var10004: Item = (Item)ModItems.STEEL_INGOT.get()
         this.generateMaterialRecipes(writer, var10002, var128, var10004)
         var10002 = ModItems.CEMENTED_CARBIDE_MATERIALS
         val var129: TagKey = ModTags.Items.INGOTS_CEMENTED_CARBIDE
         var10004 = ModItems.CEMENTED_CARBIDE_INGOT.get()
         this.generateMaterialRecipes(writer, var10002, var129, var10004 as Item)
         var10002 = ModItems.CEMENTED_CARBIDE_MATERIALS
         val var130: ModItems.Materials = ModItems.NETHERITE_MATERIALS
         var10004 = Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE
         val var10005: Item = Items.NETHERITE_INGOT
         this.generateSmithingMaterialRecipe(writer, var10002, var130, var10004, var10005)

         for (`element$iv` in MapsKt.mapOf(
               arrayOf(
                  TuplesKt.to(ModItems.CRYSTAL_MATERIALS.action, ModItems.CEMENTED_CARBIDE_MATERIALS.action),
                  TuplesKt.to(ModItems.CRYSTAL_MATERIALS.barrel, ModItems.CEMENTED_CARBIDE_MATERIALS.barrel),
                  TuplesKt.to(ModItems.CRYSTAL_MATERIALS.trigger, ModItems.CEMENTED_CARBIDE_MATERIALS.trigger),
                  TuplesKt.to(ModItems.CRYSTAL_MATERIALS.spring, ModItems.CEMENTED_CARBIDE_MATERIALS.spring)
               )
            )
            .entrySet()) {
            val cry: DeferredHolder = `element$iv`.getKey() as DeferredHolder
            val cem: DeferredHolder = `element$iv`.getValue() as DeferredHolder
            val var10000: ShapedRecipeBuilder = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, cry.get() as ItemLike)
               .pattern(" C ")
               .pattern("ABA")
               .pattern(" C ")
               .define('A', net.neoforged.neoforge.common.Tags.Items.GEMS_AMETHYST)
               .define('B', cem.get() as ItemLike)
               .define('C', net.neoforged.neoforge.common.Tags.Items.GEMS_DIAMOND)
               .unlockedBy(RecipeProvider.getHasName(cem.get() as ItemLike), RecipeProvider.has(cem.get() as ItemLike))
               .unlockedBy(
                  RecipeProvider.getHasName(Items.AMETHYST_SHARD as ItemLike), RecipeProvider.has(net.neoforged.neoforge.common.Tags.Items.GEMS_AMETHYST)
               )
               val var78: Mod.Companion = Mod.Companion
            val var131: java.lang.String = RecipeProvider.getItemName(cry.get() as ItemLike)
            var10000.save(writer, var78.loc(var131))
         }

         var10002 = ModItems.IRON_MATERIALS
         var var132: Any = ModItems.COMMON_MATERIAL_PACK.get()
         this.generateMaterialPackRecipe(writer, var10002, var132 as Item)
         var10002 = ModItems.STEEL_MATERIALS
         var132 = ModItems.RARE_MATERIAL_PACK.get()
         this.generateMaterialPackRecipe(writer, var10002, var132 as Item)
         var10002 = ModItems.CEMENTED_CARBIDE_MATERIALS
         var132 = ModItems.EPIC_MATERIAL_PACK.get()
         this.generateMaterialPackRecipe(writer, var10002, var132 as Item)
         var10002 = ModItems.NETHERITE_MATERIALS
         var132 = ModItems.LEGENDARY_MATERIAL_PACK.get()
         this.generateMaterialPackRecipe(writer, var10002, var132 as Item)
         var10002 = ModItems.CRYSTAL_MATERIALS
         var132 = ModItems.VIRTUAL_MATERIAL_PACK.get()
         this.generateMaterialPackRecipe(writer, var10002, var132 as Item)
         var var29: ShapedRecipeBuilder = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.SUPERB_MATERIAL_PACK.get() as ItemLike)
            .pattern(" A ")
            .pattern("BEC")
            .pattern(" D ")
            .define('A', ModItems.COMMON_MATERIAL_PACK.get() as ItemLike)
            .define('B', ModItems.RARE_MATERIAL_PACK.get() as ItemLike)
            .define('C', ModItems.EPIC_MATERIAL_PACK.get() as ItemLike)
            .define('D', ModItems.LEGENDARY_MATERIAL_PACK.get() as ItemLike)
            .define('E', Items.NETHER_STAR as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(Items.NETHER_STAR as ItemLike), RecipeProvider.has(Items.NETHER_STAR as ItemLike))
            val var84: Mod.Companion = Mod.Companion
         var var137: java.lang.String = RecipeProvider.getItemName(ModItems.SUPERB_MATERIAL_PACK.get() as ItemLike)
         var29.save(writer, var84.loc(var137))
         var29 = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.ANCIENT_CPU.get() as ItemLike)
            .pattern("bcb")
            .pattern("cac")
            .pattern("bcb")
            .define('a', ModItems.EMPTY_PERK.get() as ItemLike)
            .define('b', net.neoforged.neoforge.common.Tags.Items.GEMS_DIAMOND)
            .define('c', net.neoforged.neoforge.common.Tags.Items.ORES_NETHERITE_SCRAP)
            .unlockedBy(RecipeProvider.getHasName(ModItems.EMPTY_PERK.get() as ItemLike), RecipeProvider.has(ModItems.EMPTY_PERK.get() as ItemLike))
            val var85: Mod.Companion = Mod.Companion
         var137 = RecipeProvider.getItemName(ModItems.ANCIENT_CPU.get() as ItemLike)
         var29.save(writer, var85.loc(var137))
         var29 = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.AP_HEAD.get() as ItemLike, 2)
            .pattern(" e ")
            .pattern("bdb")
            .pattern(" a ")
            .define('a', Items.GUNPOWDER as ItemLike)
            .define('b', this.PLATES_STEEL)
            .define('d', ModItems.TUNGSTEN_ROD.get() as ItemLike)
            .define('e', ModItems.FUSEE.get() as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(ModItems.ENGINEERING_PLASTIC.get() as ItemLike), RecipeProvider.has(this.PLATES_STEEL))
            val var86: Mod.Companion = Mod.Companion
         var137 = RecipeProvider.getItemName(ModItems.AP_HEAD.get() as ItemLike)
         var29.save(writer, var86.loc(var137))
         var29 = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.BATTERY.get() as ItemLike)
            .pattern(" b ")
            .pattern("cac")
            .pattern(" d ")
            .define('a', net.neoforged.neoforge.common.Tags.Items.DUSTS_REDSTONE)
            .define('b', this.PLATES_COPPER)
            .define('c', net.neoforged.neoforge.common.Tags.Items.GLASS_PANES)
            .define('d', net.neoforged.neoforge.common.Tags.Items.INGOTS_IRON)
            .unlockedBy(RecipeProvider.getHasName(Items.REDSTONE as ItemLike), RecipeProvider.has(Items.REDSTONE as ItemLike))
            val var87: Mod.Companion = Mod.Companion
         var137 = RecipeProvider.getItemName(ModItems.BATTERY.get() as ItemLike)
         var29.save(writer, var87.loc(var137))
         ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.BATTERY.get() as ItemLike)
            .pattern("aa")
            .pattern("aa")
            .define('a', ModItems.CELL.get() as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(ModItems.CELL.get() as ItemLike), RecipeProvider.has(ModItems.CELL.get() as ItemLike))
            .save(writer, Mod.Companion.loc("${RecipeProvider.getItemName(ModItems.BATTERY.get() as ItemLike)}_from_cell"))
            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.MEDIUM_AERIAL_BOMB.get() as ItemLike)
            .pattern("aa")
            .pattern("aa")
            .define('a', ModItems.SMALL_AERIAL_BOMB.get() as ItemLike)
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.SMALL_AERIAL_BOMB.get() as ItemLike), RecipeProvider.has(ModItems.SMALL_AERIAL_BOMB.get() as ItemLike)
            )
            .save(writer, Mod.Companion.loc("${RecipeProvider.getItemName(ModItems.MEDIUM_AERIAL_BOMB.get() as ItemLike)}_from_small_aerial_bomb"))
            ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.SMALL_AERIAL_BOMB.get() as ItemLike, 4)
            .requires(ModItems.MEDIUM_AERIAL_BOMB.get() as ItemLike)
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.MEDIUM_AERIAL_BOMB.get() as ItemLike), RecipeProvider.has(ModItems.MEDIUM_AERIAL_BOMB.get() as ItemLike)
            )
            .save(writer, Mod.Companion.loc("${RecipeProvider.getItemName(ModItems.SMALL_AERIAL_BOMB.get() as ItemLike)}_from_medium_aerial_bomb"))
            val var33: ShapelessRecipeBuilder = ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.LARGE_AERIAL_BOMB.get() as ItemLike)
            .requires(ModItems.MEDIUM_AERIAL_BOMB.get() as ItemLike, 2)
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.MEDIUM_AERIAL_BOMB.get() as ItemLike), RecipeProvider.has(ModItems.MEDIUM_AERIAL_BOMB.get() as ItemLike)
            )
            val var88: Mod.Companion = Mod.Companion
         var137 = RecipeProvider.getItemName(ModItems.LARGE_AERIAL_BOMB.get() as ItemLike)
         var33.save(writer, var88.loc(var137))
         ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.MEDIUM_AERIAL_BOMB.get() as ItemLike, 2)
            .requires(ModItems.LARGE_AERIAL_BOMB.get() as ItemLike)
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.MEDIUM_AERIAL_BOMB.get() as ItemLike), RecipeProvider.has(ModItems.MEDIUM_AERIAL_BOMB.get() as ItemLike)
            )
            .save(writer, Mod.Companion.loc("${RecipeProvider.getItemName(ModItems.MEDIUM_AERIAL_BOMB.get() as ItemLike)}_from_large_aerial_bomb"))
            var29 = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.CANNON_CORE.get() as ItemLike)
            .pattern("aaa")
            .pattern("bcd")
            .pattern("aaa")
            .define('a', this.INGOTS_STEEL)
            .define('b', Items.DISPENSER as ItemLike)
            .define('c', ModItems.CEMENTED_CARBIDE_MATERIALS.action.get() as ItemLike)
            .define('d', Items.PISTON as ItemLike)
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.CEMENTED_CARBIDE_MATERIALS.action.get() as ItemLike),
               RecipeProvider.has(ModItems.CEMENTED_CARBIDE_MATERIALS.action.get() as ItemLike)
            )
            val var89: Mod.Companion = Mod.Companion
         var137 = RecipeProvider.getItemName(ModItems.CANNON_CORE.get() as ItemLike)
         var29.save(writer, var89.loc(var137))
         var29 = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.CELL.get() as ItemLike)
            .pattern("a")
            .pattern("b")
            .pattern("c")
            .define('a', net.neoforged.neoforge.common.Tags.Items.NUGGETS_GOLD)
            .define('b', net.neoforged.neoforge.common.Tags.Items.DUSTS_REDSTONE)
            .define('c', net.neoforged.neoforge.common.Tags.Items.NUGGETS_IRON)
            .unlockedBy(RecipeProvider.getHasName(Items.GOLD_NUGGET as ItemLike), RecipeProvider.has(Items.GOLD_NUGGET as ItemLike))
            val var90: Mod.Companion = Mod.Companion
         var137 = RecipeProvider.getItemName(ModItems.CELL.get() as ItemLike)
         var29.save(writer, var90.loc(var137))
         var29 = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.LASER_UNIT.get() as ItemLike)
            .pattern("eae")
            .pattern("dbd")
            .pattern("dcd")
            .define('a', Items.AMETHYST_SHARD as ItemLike)
            .define('b', Items.DIAMOND as ItemLike)
            .define('c', Items.REDSTONE as ItemLike)
            .define('d', this.INGOTS_STEEL)
            .define('e', Items.COPPER_INGOT as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(Items.REDSTONE as ItemLike), RecipeProvider.has(Items.REDSTONE as ItemLike))
            val var91: Mod.Companion = Mod.Companion
         var137 = RecipeProvider.getItemName(ModItems.LASER_UNIT.get() as ItemLike)
         var29.save(writer, var91.loc(var137))
         SimpleCookingRecipeBuilder.generic(
               Ingredient.of(arrayOf(ModItems.RAW_CEMENTED_CARBIDE_POWDER.get())),
               RecipeCategory.MISC,
               ModItems.CEMENTED_CARBIDE_INGOT.get() as ItemLike,
               8.0F,
               200,
               RecipeSerializer.BLASTING_RECIPE,
               { group: java.lang.String, category: CookingBookCategory, ingredient: Ingredient, result: ItemStack, experience: Float, cookingTime: Int ->
                  BlastingRecipe(group, category, ingredient, result, experience, cookingTime)
               }
            )
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.RAW_CEMENTED_CARBIDE_POWDER.get() as ItemLike),
               RecipeProvider.has(ModItems.RAW_CEMENTED_CARBIDE_POWDER.get() as ItemLike)
            )
            .save(writer, Mod.Companion.loc("${RecipeProvider.getItemName(ModItems.CEMENTED_CARBIDE_INGOT.get() as ItemLike)}_blasting"))
            ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.CEMENTED_CARBIDE_INGOT.get() as ItemLike, 9)
            .requires(ModItems.CEMENTED_CARBIDE_BLOCK.get() as ItemLike)
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.CEMENTED_CARBIDE_BLOCK.get() as ItemLike),
               RecipeProvider.has(ModItems.CEMENTED_CARBIDE_BLOCK.get() as ItemLike)
            )
            .save(writer, Mod.Companion.loc("${RecipeProvider.getItemName(ModItems.CEMENTED_CARBIDE_INGOT.get() as ItemLike)}_from_block"))
            var29 = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.CM_HEAD.get() as ItemLike, 2)
            .pattern("ddd")
            .pattern("bdb")
            .pattern(" a ")
            .define('a', Items.GUNPOWDER as ItemLike)
            .define('b', this.PLATES_STEEL)
            .define('d', ModItems.GRENADE_40MM.get() as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(ModItems.GRENADE_40MM.get() as ItemLike), RecipeProvider.has(ModItems.GRENADE_40MM.get() as ItemLike))
            val var92: Mod.Companion = Mod.Companion
         var137 = RecipeProvider.getItemName(ModItems.CM_HEAD.get() as ItemLike)
         var29.save(writer, var92.loc(var137))
         val var38: ShapelessRecipeBuilder = ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.COAL_IRON_POWDER.get() as ItemLike)
            .requires(ModTags.commonItemTag("dusts/iron"))
            .requires(ModTags.commonItemTag("dusts/coal_coke"))
            .unlockedBy(RecipeProvider.getHasName(ModItems.IRON_POWDER.get() as ItemLike), RecipeProvider.has(ModItems.IRON_POWDER.get() as ItemLike))
            .unlockedBy(RecipeProvider.getHasName(ModItems.COAL_POWDER.get() as ItemLike), RecipeProvider.has(ModItems.COAL_POWDER.get() as ItemLike))
            val var93: Mod.Companion = Mod.Companion
         var137 = RecipeProvider.getItemName(ModItems.COAL_IRON_POWDER.get() as ItemLike)
         var38.save(writer, var93.loc(var137))
         val var39: ShapelessRecipeBuilder = ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.COAL_POWDER.get() as ItemLike)
            .requires(ItemTags.COALS)
            .requires(ModTags.Items.HAMMER)
            .unlockedBy(RecipeProvider.getHasName(ModItems.HAMMER.get() as ItemLike), RecipeProvider.has(ModTags.Items.HAMMER))
            val var94: Mod.Companion = Mod.Companion
         var137 = RecipeProvider.getItemName(ModItems.COAL_POWDER.get() as ItemLike)
         var39.save(writer, var94.loc(var137))
         val var40: ShapelessRecipeBuilder = ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.IRON_POWDER.get() as ItemLike)
            .requires(net.neoforged.neoforge.common.Tags.Items.INGOTS_IRON)
            .requires(ModTags.Items.HAMMER)
            .unlockedBy(RecipeProvider.getHasName(ModItems.HAMMER.get() as ItemLike), RecipeProvider.has(ModTags.Items.HAMMER))
            val var95: Mod.Companion = Mod.Companion
         var137 = RecipeProvider.getItemName(ModItems.IRON_POWDER.get() as ItemLike)
         var40.save(writer, var95.loc(var137))
         val var41: ShapelessRecipeBuilder = ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.COPPER_PLATE.get() as ItemLike)
            .requires(net.neoforged.neoforge.common.Tags.Items.INGOTS_COPPER)
            .requires(ModTags.Items.HAMMER)
            .unlockedBy(RecipeProvider.getHasName(ModItems.HAMMER.get() as ItemLike), RecipeProvider.has(ModTags.Items.HAMMER))
            val var96: Mod.Companion = Mod.Companion
         var137 = RecipeProvider.getItemName(ModItems.COPPER_PLATE.get() as ItemLike)
         var41.save(writer, var96.loc(var137))
         val var42: ShapelessRecipeBuilder = ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.STEEL_PLATE.get() as ItemLike)
            .requires(this.INGOTS_STEEL)
            .requires(ModTags.Items.HAMMER)
            .unlockedBy(RecipeProvider.getHasName(ModItems.HAMMER.get() as ItemLike), RecipeProvider.has(ModTags.Items.HAMMER))
            val var97: Mod.Companion = Mod.Companion
         var137 = RecipeProvider.getItemName(ModItems.STEEL_PLATE.get() as ItemLike)
         var42.save(writer, var97.loc(var137))
         val var43: ShapelessRecipeBuilder = ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.SLIME_COVERED_LEATHER.get() as ItemLike)
            .requires(Items.LEATHER as ItemLike)
            .requires(Items.SLIME_BALL as ItemLike)
            .requires(Items.BLAZE_POWDER as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(Items.SLIME_BALL as ItemLike), RecipeProvider.has(Items.SLIME_BALL as ItemLike))
            val var98: Mod.Companion = Mod.Companion
         var137 = RecipeProvider.getItemName(ModItems.SLIME_COVERED_LEATHER.get() as ItemLike)
         var43.save(writer, var98.loc(var137))
         val var44: SimpleCookingRecipeBuilder = SimpleCookingRecipeBuilder.generic(
               Ingredient.of(arrayOf(ModItems.SLIME_COVERED_LEATHER.get())),
               RecipeCategory.MISC,
               ModItems.ENGINEERING_PLASTIC.get() as ItemLike,
               0.3F,
               200,
               RecipeSerializer.SMELTING_RECIPE,
               Companion##Lambda_16_1118()
            )
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.SLIME_COVERED_LEATHER.get() as ItemLike),
               RecipeProvider.has(ModItems.SLIME_COVERED_LEATHER.get() as ItemLike)
            )
            val var99: Mod.Companion = Mod.Companion
         var137 = RecipeProvider.getItemName(ModItems.ENGINEERING_PLASTIC.get() as ItemLike)
         var44.save(writer, var99.loc(var137))
         var29 = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.FUSEE.get() as ItemLike, 4)
            .pattern("a")
            .pattern("b")
            .pattern("c")
            .define('a', Items.STONE_BUTTON as ItemLike)
            .define('b', net.neoforged.neoforge.common.Tags.Items.DUSTS_REDSTONE)
            .define('c', net.neoforged.neoforge.common.Tags.Items.NUGGETS_IRON)
            .unlockedBy(RecipeProvider.getHasName(Items.STONE_BUTTON as ItemLike), RecipeProvider.has(Items.STONE_BUTTON as ItemLike))
            val var100: Mod.Companion = Mod.Companion
         var137 = RecipeProvider.getItemName(ModItems.FUSEE.get() as ItemLike)
         var29.save(writer, var100.loc(var137))
         var29 = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.GRAIN.get() as ItemLike, 8)
            .pattern("aba")
            .pattern("aba")
            .pattern(" c ")
            .define('a', this.PLATES_COPPER)
            .define('b', Items.GUNPOWDER as ItemLike)
            .define('c', ModItems.PRIMER.get() as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(ModItems.PRIMER.get() as ItemLike), RecipeProvider.has(ModItems.PRIMER.get() as ItemLike))
            val var101: Mod.Companion = Mod.Companion
         var137 = RecipeProvider.getItemName(ModItems.GRAIN.get() as ItemLike)
         var29.save(writer, var101.loc(var137))
         var29 = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.GS_HEAD.get() as ItemLike, 2)
            .pattern("ddd")
            .pattern("bdb")
            .pattern(" a ")
            .define('a', Items.GUNPOWDER as ItemLike)
            .define('b', this.PLATES_STEEL)
            .define('d', this.INGOTS_LEAD)
            .unlockedBy(RecipeProvider.getHasName(Items.GUNPOWDER as ItemLike), RecipeProvider.has(Items.GUNPOWDER as ItemLike))
            val var102: Mod.Companion = Mod.Companion
         var137 = RecipeProvider.getItemName(ModItems.GS_HEAD.get() as ItemLike)
         var29.save(writer, var102.loc(var137))
         var29 = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.WP_HEAD.get() as ItemLike, 2)
            .pattern("ede")
            .pattern("bdb")
            .pattern(" a ")
            .define('a', Items.GUNPOWDER as ItemLike)
            .define('b', this.PLATES_STEEL)
            .define('d', Items.BONE_MEAL as ItemLike)
            .define('e', Items.BLAZE_POWDER as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(Items.GUNPOWDER as ItemLike), RecipeProvider.has(Items.GUNPOWDER as ItemLike))
            val var103: Mod.Companion = Mod.Companion
         var137 = RecipeProvider.getItemName(ModItems.WP_HEAD.get() as ItemLike)
         var29.save(writer, var103.loc(var137))
         var29 = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.HE_HEAD.get() as ItemLike, 2)
            .pattern(" e ")
            .pattern("bab")
            .pattern(" c ")
            .define('a', ModItems.HIGH_ENERGY_EXPLOSIVES.get() as ItemLike)
            .define('b', this.PLATES_STEEL)
            .define('c', Items.GUNPOWDER as ItemLike)
            .define('e', ModItems.FUSEE.get() as ItemLike)
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.HIGH_ENERGY_EXPLOSIVES.get() as ItemLike),
               RecipeProvider.has(ModItems.HIGH_ENERGY_EXPLOSIVES.get() as ItemLike)
            )
            val var104: Mod.Companion = Mod.Companion
         var137 = RecipeProvider.getItemName(ModItems.HE_HEAD.get() as ItemLike)
         var29.save(writer, var104.loc(var137))
         var29 = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.HEAVY_ARMAMENT_MODULE.get() as ItemLike)
            .pattern("ddd")
            .pattern("abc")
            .pattern("ddd")
            .define('a', ModItems.CANNON_CORE.get() as ItemLike)
            .define('b', ModItems.LEGENDARY_MATERIAL_PACK.get() as ItemLike)
            .define('c', ModItems.MEDIUM_ARMAMENT_MODULE.get() as ItemLike)
            .define('d', net.neoforged.neoforge.common.Tags.Items.INGOTS_NETHERITE)
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.MEDIUM_ARMAMENT_MODULE.get() as ItemLike),
               RecipeProvider.has(ModItems.MEDIUM_ARMAMENT_MODULE.get() as ItemLike)
            )
            val var105: Mod.Companion = Mod.Companion
         var137 = RecipeProvider.getItemName(ModItems.HEAVY_ARMAMENT_MODULE.get() as ItemLike)
         var29.save(writer, var105.loc(var137))
         var29 = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.HIGH_ENERGY_EXPLOSIVES.get() as ItemLike, 4)
            .pattern("aba")
            .pattern("cac")
            .pattern("aba")
            .define('a', Items.GUNPOWDER as ItemLike)
            .define('b', Items.SUGAR as ItemLike)
            .define('c', net.neoforged.neoforge.common.Tags.Items.SANDS)
            .unlockedBy(RecipeProvider.getHasName(Items.GUNPOWDER as ItemLike), RecipeProvider.has(Items.GUNPOWDER as ItemLike))
            val var106: Mod.Companion = Mod.Companion
         var137 = RecipeProvider.getItemName(ModItems.HIGH_ENERGY_EXPLOSIVES.get() as ItemLike)
         var29.save(writer, var106.loc(var137))
         SimpleCookingRecipeBuilder.generic(
               Ingredient.of(arrayOf(ModItems.IRON_POWDER.get())),
               RecipeCategory.MISC,
               Items.IRON_INGOT as ItemLike,
               0.7F,
               100,
               RecipeSerializer.BLASTING_RECIPE,
               { group: java.lang.String, category: CookingBookCategory, ingredient: Ingredient, result: ItemStack, experience: Float, cookingTime: Int ->
                  BlastingRecipe(group, category, ingredient, result, experience, cookingTime)
               }
            )
            .unlockedBy(RecipeProvider.getHasName(ModItems.IRON_POWDER.get() as ItemLike), RecipeProvider.has(ModItems.IRON_POWDER.get() as ItemLike))
            .save(writer, Mod.Companion.loc("${RecipeProvider.getItemName(Items.IRON_INGOT as ItemLike)}_blasting_from_powder"))
            SimpleCookingRecipeBuilder.generic(
               Ingredient.of(arrayOf(ModItems.IRON_POWDER.get())),
               RecipeCategory.MISC,
               Items.IRON_INGOT as ItemLike,
               0.7F,
               200,
               RecipeSerializer.SMELTING_RECIPE,
               { group: java.lang.String, category: CookingBookCategory, ingredient: Ingredient, result: ItemStack, experience: Float, cookingTime: Int ->
                  SmeltingRecipe(group, category, ingredient, result, experience, cookingTime)
               }
            )
            .unlockedBy(RecipeProvider.getHasName(ModItems.IRON_POWDER.get() as ItemLike), RecipeProvider.has(ModItems.IRON_POWDER.get() as ItemLike))
            .save(writer, Mod.Companion.loc("${RecipeProvider.getItemName(Items.IRON_INGOT as ItemLike)}_smelting_from_powder"))
            var29 = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.LARGE_BATTERY_PACK.get() as ItemLike)
            .pattern("aa")
            .pattern("aa")
            .define('a', ModItems.MEDIUM_BATTERY_PACK.get() as ItemLike)
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.MEDIUM_BATTERY_PACK.get() as ItemLike), RecipeProvider.has(ModItems.MEDIUM_BATTERY_PACK.get() as ItemLike)
            )
            val var107: Mod.Companion = Mod.Companion
         var137 = RecipeProvider.getItemName(ModItems.LARGE_BATTERY_PACK.get() as ItemLike)
         var29.save(writer, var107.loc(var137))
         var29 = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.LARGE_MOTOR.get() as ItemLike)
            .pattern(" a ")
            .pattern("bcd")
            .pattern("bcd")
            .define('a', net.neoforged.neoforge.common.Tags.Items.INGOTS_IRON)
            .define('b', net.neoforged.neoforge.common.Tags.Items.STORAGE_BLOCKS_LAPIS)
            .define('c', net.neoforged.neoforge.common.Tags.Items.STORAGE_BLOCKS_COPPER)
            .define('d', net.neoforged.neoforge.common.Tags.Items.STORAGE_BLOCKS_REDSTONE)
            .unlockedBy(
               RecipeProvider.getHasName(Items.COPPER_BLOCK as ItemLike), RecipeProvider.has(net.neoforged.neoforge.common.Tags.Items.STORAGE_BLOCKS_COPPER)
            )
            val var108: Mod.Companion = Mod.Companion
         var137 = RecipeProvider.getItemName(ModItems.LARGE_MOTOR.get() as ItemLike)
         var29.save(writer, var108.loc(var137))
         var29 = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.LARGE_PROPELLER.get() as ItemLike)
            .pattern(" a ")
            .pattern("aba")
            .pattern(" a ")
            .define('a', net.neoforged.neoforge.common.Tags.Items.INGOTS_IRON)
            .define('b', ModTags.Items.INGOTS_CEMENTED_CARBIDE)
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.CEMENTED_CARBIDE_INGOT.get() as ItemLike),
               RecipeProvider.has(ModItems.CEMENTED_CARBIDE_INGOT.get() as ItemLike)
            )
            val var109: Mod.Companion = Mod.Companion
         var137 = RecipeProvider.getItemName(ModItems.LARGE_PROPELLER.get() as ItemLike)
         var29.save(writer, var109.loc(var137))
         SimpleCookingRecipeBuilder.generic(
               Ingredient.of(arrayOf(ModItems.GALENA.get())),
               RecipeCategory.MISC,
               ModItems.LEAD_INGOT.get() as ItemLike,
               0.7F,
               100,
               RecipeSerializer.BLASTING_RECIPE,
               { group: java.lang.String, category: CookingBookCategory, ingredient: Ingredient, result: ItemStack, experience: Float, cookingTime: Int ->
                  BlastingRecipe(group, category, ingredient, result, experience, cookingTime)
               }
            )
            .unlockedBy(RecipeProvider.getHasName(ModItems.GALENA.get() as ItemLike), RecipeProvider.has(ModItems.GALENA.get() as ItemLike))
            .save(writer, Mod.Companion.loc("${RecipeProvider.getItemName(ModItems.LEAD_INGOT.get() as ItemLike)}_blasting"))
            SimpleCookingRecipeBuilder.generic(
               Ingredient.of(arrayOf(ModItems.GALENA_ORE.get(), ModItems.DEEPSLATE_GALENA_ORE.get())),
               RecipeCategory.MISC,
               ModItems.LEAD_INGOT.get() as ItemLike,
               0.7F,
               100,
               RecipeSerializer.BLASTING_RECIPE,
               { group: java.lang.String, category: CookingBookCategory, ingredient: Ingredient, result: ItemStack, experience: Float, cookingTime: Int ->
                  BlastingRecipe(group, category, ingredient, result, experience, cookingTime)
               }
            )
            .unlockedBy(RecipeProvider.getHasName(ModItems.GALENA_ORE.get() as ItemLike), RecipeProvider.has(ModTags.commonItemTag("ores/lead")))
            .save(writer, Mod.Companion.loc("${RecipeProvider.getItemName(Items.IRON_INGOT as ItemLike)}_blasting_from_ore"))
            ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.LEAD_INGOT.get() as ItemLike, 9)
            .requires(ModItems.LEAD_BLOCK.get() as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(ModItems.LEAD_BLOCK.get() as ItemLike), RecipeProvider.has(ModItems.LEAD_BLOCK.get() as ItemLike))
            .save(writer, Mod.Companion.loc("${RecipeProvider.getItemName(ModItems.LEAD_INGOT.get() as ItemLike)}_from_block"))
            SimpleCookingRecipeBuilder.generic(
               Ingredient.of(arrayOf(ModItems.GALENA.get())),
               RecipeCategory.MISC,
               ModItems.LEAD_INGOT.get() as ItemLike,
               0.7F,
               200,
               RecipeSerializer.SMELTING_RECIPE,
               { group: java.lang.String, category: CookingBookCategory, ingredient: Ingredient, result: ItemStack, experience: Float, cookingTime: Int ->
                  SmeltingRecipe(group, category, ingredient, result, experience, cookingTime)
               }
            )
            .unlockedBy(RecipeProvider.getHasName(ModItems.GALENA.get() as ItemLike), RecipeProvider.has(ModItems.GALENA.get() as ItemLike))
            .save(writer, Mod.Companion.loc("${RecipeProvider.getItemName(ModItems.LEAD_INGOT.get() as ItemLike)}_smelting"))
            SimpleCookingRecipeBuilder.generic(
               Ingredient.of(arrayOf(ModItems.GALENA_ORE.get(), ModItems.DEEPSLATE_GALENA_ORE.get())),
               RecipeCategory.MISC,
               ModItems.LEAD_INGOT.get() as ItemLike,
               0.7F,
               200,
               RecipeSerializer.SMELTING_RECIPE,
               { group: java.lang.String, category: CookingBookCategory, ingredient: Ingredient, result: ItemStack, experience: Float, cookingTime: Int ->
                  SmeltingRecipe(group, category, ingredient, result, experience, cookingTime)
               }
            )
            .unlockedBy(RecipeProvider.getHasName(ModItems.GALENA_ORE.get() as ItemLike), RecipeProvider.has(ModTags.commonItemTag("ores/lead")))
            .save(writer, Mod.Companion.loc("${RecipeProvider.getItemName(ModItems.LEAD_INGOT.get() as ItemLike)}_smelting_from_ore"))
            var29 = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.LIGHT_ARMAMENT_MODULE.get() as ItemLike)
            .pattern("ddd")
            .pattern("abc")
            .pattern("ddd")
            .define('a', ModItems.STEEL_MATERIALS.barrel.get() as ItemLike)
            .define('b', ModItems.RARE_MATERIAL_PACK.get() as ItemLike)
            .define('c', Items.DISPENSER as ItemLike)
            .define('d', this.INGOTS_STEEL)
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.RARE_MATERIAL_PACK.get() as ItemLike), RecipeProvider.has(ModItems.RARE_MATERIAL_PACK.get() as ItemLike)
            )
            val var110: Mod.Companion = Mod.Companion
         var137 = RecipeProvider.getItemName(ModItems.LIGHT_ARMAMENT_MODULE.get() as ItemLike)
         var29.save(writer, var110.loc(var137))
         var29 = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.MEDIUM_ARMAMENT_MODULE.get() as ItemLike)
            .pattern("ddd")
            .pattern("abc")
            .pattern("ddd")
            .define('a', ModItems.CEMENTED_CARBIDE_MATERIALS.barrel.get() as ItemLike)
            .define('b', ModItems.EPIC_MATERIAL_PACK.get() as ItemLike)
            .define('c', ModItems.LIGHT_ARMAMENT_MODULE.get() as ItemLike)
            .define('d', ModTags.Items.INGOTS_CEMENTED_CARBIDE)
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.EPIC_MATERIAL_PACK.get() as ItemLike), RecipeProvider.has(ModItems.EPIC_MATERIAL_PACK.get() as ItemLike)
            )
            val var111: Mod.Companion = Mod.Companion
         var137 = RecipeProvider.getItemName(ModItems.MEDIUM_ARMAMENT_MODULE.get() as ItemLike)
         var29.save(writer, var111.loc(var137))
         var29 = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.MEDIUM_BATTERY_PACK.get() as ItemLike)
            .pattern("aaa")
            .pattern("aaa")
            .pattern("aaa")
            .define('a', ModItems.SMALL_BATTERY_PACK.get() as ItemLike)
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.SMALL_BATTERY_PACK.get() as ItemLike), RecipeProvider.has(ModItems.SMALL_BATTERY_PACK.get() as ItemLike)
            )
            val var112: Mod.Companion = Mod.Companion
         var137 = RecipeProvider.getItemName(ModItems.MEDIUM_BATTERY_PACK.get() as ItemLike)
         var29.save(writer, var112.loc(var137))
         var29 = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.MISSILE_ENGINE.get() as ItemLike, 4)
            .pattern("aba")
            .pattern("cbc")
            .pattern(" d ")
            .define('a', net.neoforged.neoforge.common.Tags.Items.INGOTS_COPPER)
            .define('b', ModItems.GRAIN.get() as ItemLike)
            .define('c', net.neoforged.neoforge.common.Tags.Items.INGOTS_IRON)
            .define('d', Items.FIREWORK_ROCKET as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(ModItems.GRAIN.get() as ItemLike), RecipeProvider.has(ModItems.GRAIN.get() as ItemLike))
            val var113: Mod.Companion = Mod.Companion
         var137 = RecipeProvider.getItemName(ModItems.MISSILE_ENGINE.get() as ItemLike)
         var29.save(writer, var113.loc(var137))
         var29 = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.MORTAR_BARREL.get() as ItemLike)
            .pattern("a")
            .pattern("a")
            .pattern("a")
            .define('a', this.PLATES_STEEL)
            .unlockedBy(RecipeProvider.getHasName(ModItems.ENGINEERING_PLASTIC.get() as ItemLike), RecipeProvider.has(this.PLATES_STEEL))
            val var114: Mod.Companion = Mod.Companion
         var137 = RecipeProvider.getItemName(ModItems.MORTAR_BARREL.get() as ItemLike)
         var29.save(writer, var114.loc(var137))
         var29 = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.MORTAR_BASE_PLATE.get() as ItemLike)
            .pattern("b")
            .pattern("a")
            .define('a', this.PLATES_STEEL)
            .define('b', Items.IRON_NUGGET as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(Items.IRON_NUGGET as ItemLike), RecipeProvider.has(net.neoforged.neoforge.common.Tags.Items.NUGGETS_IRON))
            val var115: Mod.Companion = Mod.Companion
         var137 = RecipeProvider.getItemName(ModItems.MORTAR_BASE_PLATE.get() as ItemLike)
         var29.save(writer, var115.loc(var137))
         var29 = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.MORTAR_BIPOD.get() as ItemLike)
            .pattern(" a ")
            .pattern("bbb")
            .define('a', this.INGOTS_STEEL)
            .define('b', Items.IRON_BARS as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(Items.IRON_BARS as ItemLike), RecipeProvider.has(Items.IRON_BARS as ItemLike))
            val var116: Mod.Companion = Mod.Companion
         var137 = RecipeProvider.getItemName(ModItems.MORTAR_BIPOD.get() as ItemLike)
         var29.save(writer, var116.loc(var137))
         var29 = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.MOTOR.get() as ItemLike, 2)
            .pattern(" a ")
            .pattern("bcd")
            .pattern("bcd")
            .define('a', net.neoforged.neoforge.common.Tags.Items.NUGGETS_IRON)
            .define('b', net.neoforged.neoforge.common.Tags.Items.GEMS_LAPIS)
            .define('c', net.neoforged.neoforge.common.Tags.Items.INGOTS_COPPER)
            .define('d', net.neoforged.neoforge.common.Tags.Items.DUSTS_REDSTONE)
            .unlockedBy(RecipeProvider.getHasName(Items.COPPER_INGOT as ItemLike), RecipeProvider.has(net.neoforged.neoforge.common.Tags.Items.INGOTS_COPPER))
            val var117: Mod.Companion = Mod.Companion
         var137 = RecipeProvider.getItemName(ModItems.MOTOR.get() as ItemLike)
         var29.save(writer, var117.loc(var137))
         var29 = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.PRIMER.get() as ItemLike, 4)
            .pattern("a")
            .pattern("b")
            .define('a', Items.FLINT as ItemLike)
            .define('b', this.PLATES_COPPER)
            .unlockedBy(RecipeProvider.getHasName(Items.FLINT as ItemLike), RecipeProvider.has(Items.FLINT as ItemLike))
            val var118: Mod.Companion = Mod.Companion
         var137 = RecipeProvider.getItemName(ModItems.PRIMER.get() as ItemLike)
         var29.save(writer, var118.loc(var137))
         var29 = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.PROPELLER.get() as ItemLike, 2)
            .pattern(" a ")
            .pattern("aba")
            .pattern(" a ")
            .define('a', ItemTags.PLANKS)
            .define('b', net.neoforged.neoforge.common.Tags.Items.NUGGETS_IRON)
            .unlockedBy(RecipeProvider.getHasName(Items.OAK_PLANKS as ItemLike), RecipeProvider.has(ItemTags.PLANKS))
            .unlockedBy(RecipeProvider.getHasName(Items.IRON_NUGGET as ItemLike), RecipeProvider.has(net.neoforged.neoforge.common.Tags.Items.NUGGETS_IRON))
            val var119: Mod.Companion = Mod.Companion
         var137 = RecipeProvider.getItemName(ModItems.PROPELLER.get() as ItemLike)
         var29.save(writer, var119.loc(var137))
         val var67: ShapelessRecipeBuilder = ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.RAW_CEMENTED_CARBIDE_POWDER.get() as ItemLike, 8)
            .requires(
               Ingredient.fromValues(
                  CollectionsKt.listOf(arrayOf(TagValue(ModTags.commonItemTag("dusts/tungsten")), TagValue(ModTags.commonItemTag("dusts/scheelite")))).stream()
               ),
               7
            )
            .requires(ModTags.commonItemTag("dusts/iron"))
            .requires(
               Ingredient.fromValues(
                  CollectionsKt.listOf(arrayOf(TagValue(ModTags.commonItemTag("dusts/coal_coke")), TagValue(ModTags.commonItemTag("dusts/coal")))).stream()
               )
            )
            .unlockedBy(RecipeProvider.getHasName(ModItems.TUNGSTEN_POWDER.get() as ItemLike), RecipeProvider.has(ModTags.commonItemTag("dusts/tungsten")))
            val var120: Mod.Companion = Mod.Companion
         var137 = RecipeProvider.getItemName(ModItems.RAW_CEMENTED_CARBIDE_POWDER.get() as ItemLike)
         var67.save(writer, var120.loc(var137))
         var29 = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.SEEKER.get() as ItemLike, 4)
            .pattern(" a ")
            .pattern("bcb")
            .pattern("ded")
            .define('a', Items.AMETHYST_SHARD as ItemLike)
            .define('b', net.neoforged.neoforge.common.Tags.Items.INGOTS_IRON)
            .define('c', Items.COMPASS as ItemLike)
            .define('d', net.neoforged.neoforge.common.Tags.Items.GEMS_QUARTZ)
            .define('e', Items.COMPARATOR as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(Items.COMPASS as ItemLike), RecipeProvider.has(Items.COMPASS as ItemLike))
            val var121: Mod.Companion = Mod.Companion
         var137 = RecipeProvider.getItemName(ModItems.SEEKER.get() as ItemLike)
         var29.save(writer, var121.loc(var137))
         val var69: ShapelessRecipeBuilder = ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.SHORTCUT_PACK.get() as ItemLike)
            .requires(ModItems.EPIC_MATERIAL_PACK.get() as ItemLike)
            .requires(Items.NETHER_STAR as ItemLike)
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.EPIC_MATERIAL_PACK.get() as ItemLike), RecipeProvider.has(ModItems.EPIC_MATERIAL_PACK.get() as ItemLike)
            )
            .unlockedBy(RecipeProvider.getHasName(Items.NETHER_STAR as ItemLike), RecipeProvider.has(Items.NETHER_STAR as ItemLike))
            val var122: Mod.Companion = Mod.Companion
         var137 = RecipeProvider.getItemName(ModItems.SHORTCUT_PACK.get() as ItemLike)
         var69.save(writer, var122.loc(var137))
         var29 = ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.REPAIR_TOOL.get() as ItemLike)
            .pattern(" aa")
            .pattern("bcd")
            .pattern("efg")
            .define('a', Items.IRON_INGOT as ItemLike)
            .define('b', ModItems.STEEL_MATERIALS.barrel.get() as ItemLike)
            .define('c', Items.FLINT_AND_STEEL as ItemLike)
            .define('d', ModItems.MOTOR.get() as ItemLike)
            .define('e', Items.LAVA_BUCKET as ItemLike)
            .define('f', ModItems.BATTERY.get() as ItemLike)
            .define('g', ModItems.STEEL_MATERIALS.trigger.get() as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(Items.COMPASS as ItemLike), RecipeProvider.has(Items.COMPASS as ItemLike))
            val var123: Mod.Companion = Mod.Companion
         var137 = RecipeProvider.getItemName(ModItems.REPAIR_TOOL.get() as ItemLike)
         var29.save(writer, var123.loc(var137))
         SimpleCookingRecipeBuilder.generic(
               Ingredient.of(arrayOf(ModItems.RAW_SILVER.get())),
               RecipeCategory.MISC,
               ModItems.SILVER_INGOT.get() as ItemLike,
               0.7F,
               100,
               RecipeSerializer.BLASTING_RECIPE,
               { group: java.lang.String, category: CookingBookCategory, ingredient: Ingredient, result: ItemStack, experience: Float, cookingTime: Int ->
                  BlastingRecipe(group, category, ingredient, result, experience, cookingTime)
               }
            )
            .unlockedBy(RecipeProvider.getHasName(ModItems.RAW_SILVER.get() as ItemLike), RecipeProvider.has(ModItems.RAW_SILVER.get() as ItemLike))
            .save(writer, Mod.Companion.loc("${RecipeProvider.getItemName(ModItems.SILVER_INGOT.get() as ItemLike)}_blasting"))
            SimpleCookingRecipeBuilder.generic(
               Ingredient.of(arrayOf(ModItems.SILVER_ORE.get(), ModItems.DEEPSLATE_SILVER_ORE.get())),
               RecipeCategory.MISC,
               ModItems.SILVER_INGOT.get() as ItemLike,
               0.7F,
               100,
               RecipeSerializer.BLASTING_RECIPE,
               { group: java.lang.String, category: CookingBookCategory, ingredient: Ingredient, result: ItemStack, experience: Float, cookingTime: Int ->
                  BlastingRecipe(group, category, ingredient, result, experience, cookingTime)
               }
            )
            .unlockedBy(RecipeProvider.getHasName(ModItems.SILVER_ORE.get() as ItemLike), RecipeProvider.has(ModTags.commonItemTag("ores/silver")))
            .save(writer, Mod.Companion.loc("${RecipeProvider.getItemName(ModItems.SILVER_INGOT.get() as ItemLike)}_blasting_from_ore"))
            ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.SILVER_INGOT.get() as ItemLike, 9)
            .requires(ModItems.SILVER_BLOCK.get() as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(ModItems.SILVER_BLOCK.get() as ItemLike), RecipeProvider.has(ModItems.SILVER_BLOCK.get() as ItemLike))
            .save(writer, Mod.Companion.loc("${RecipeProvider.getItemName(ModItems.SILVER_INGOT.get() as ItemLike)}_from_block"))
            SimpleCookingRecipeBuilder.generic(
               Ingredient.of(arrayOf(ModItems.RAW_SILVER.get())),
               RecipeCategory.MISC,
               ModItems.SILVER_INGOT.get() as ItemLike,
               0.7F,
               200,
               RecipeSerializer.SMELTING_RECIPE,
               { group: java.lang.String, category: CookingBookCategory, ingredient: Ingredient, result: ItemStack, experience: Float, cookingTime: Int ->
                  SmeltingRecipe(group, category, ingredient, result, experience, cookingTime)
               }
            )
            .unlockedBy(RecipeProvider.getHasName(ModItems.RAW_SILVER.get() as ItemLike), RecipeProvider.has(ModItems.RAW_SILVER.get() as ItemLike))
            .save(writer, Mod.Companion.loc("${RecipeProvider.getItemName(ModItems.SILVER_INGOT.get() as ItemLike)}_smelting"))
            SimpleCookingRecipeBuilder.generic(
               Ingredient.of(arrayOf(ModItems.SILVER_ORE.get(), ModItems.DEEPSLATE_SILVER_ORE.get())),
               RecipeCategory.MISC,
               ModItems.SILVER_INGOT.get() as ItemLike,
               0.7F,
               200,
               RecipeSerializer.SMELTING_RECIPE,
               { group: java.lang.String, category: CookingBookCategory, ingredient: Ingredient, result: ItemStack, experience: Float, cookingTime: Int ->
                  SmeltingRecipe(group, category, ingredient, result, experience, cookingTime)
               }
            )
            .unlockedBy(RecipeProvider.getHasName(ModItems.GALENA_ORE.get() as ItemLike), RecipeProvider.has(ModTags.commonItemTag("ores/silver")))
            .save(writer, Mod.Companion.loc("${RecipeProvider.getItemName(ModItems.SILVER_INGOT.get() as ItemLike)}_smelting_from_ore"))
            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.SMALL_BATTERY_PACK.get() as ItemLike)
            .pattern("aa")
            .pattern("aa")
            .define('a', ModItems.BATTERY.get() as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(ModItems.BATTERY.get() as ItemLike), RecipeProvider.has(ModItems.BATTERY.get() as ItemLike))
            .save(writer, Mod.Companion.loc("${RecipeProvider.getItemName(ModItems.SMALL_BATTERY_PACK.get() as ItemLike)}_from_battery"))
            SimpleCookingRecipeBuilder.generic(
               Ingredient.of(arrayOf(ModItems.COAL_IRON_POWDER.get())),
               RecipeCategory.MISC,
               ModItems.STEEL_INGOT.get() as ItemLike,
               0.7F,
               100,
               RecipeSerializer.BLASTING_RECIPE,
               { group: java.lang.String, category: CookingBookCategory, ingredient: Ingredient, result: ItemStack, experience: Float, cookingTime: Int ->
                  BlastingRecipe(group, category, ingredient, result, experience, cookingTime)
               }
            )
            .unlockedBy(RecipeProvider.getHasName(ModItems.COAL_IRON_POWDER.get() as ItemLike), RecipeProvider.has(ModItems.COAL_IRON_POWDER.get() as ItemLike))
            .save(writer, Mod.Companion.loc("${RecipeProvider.getItemName(ModItems.STEEL_INGOT.get() as ItemLike)}_blasting"))
            ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.STEEL_INGOT.get() as ItemLike, 9)
            .requires(ModItems.STEEL_BLOCK.get() as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(ModItems.STEEL_BLOCK.get() as ItemLike), RecipeProvider.has(ModItems.STEEL_BLOCK.get() as ItemLike))
            .save(writer, Mod.Companion.loc("${RecipeProvider.getItemName(ModItems.STEEL_INGOT.get() as ItemLike)}_from_block"))
            var29 = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.TRACK.get() as ItemLike)
            .pattern("aaa")
            .pattern("b b")
            .pattern("aaa")
            .define('a', this.INGOTS_STEEL)
            .define('b', ModItems.WHEEL.get() as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(ModItems.WHEEL.get() as ItemLike), RecipeProvider.has(ModItems.WHEEL.get() as ItemLike))
            val var124: Mod.Companion = Mod.Companion
         var137 = RecipeProvider.getItemName(ModItems.TRACK.get() as ItemLike)
         var29.save(writer, var124.loc(var137))
         SimpleCookingRecipeBuilder.generic(
               Ingredient.of(arrayOf(ModItems.SCHEELITE.get())),
               RecipeCategory.MISC,
               ModItems.TUNGSTEN_INGOT.get() as ItemLike,
               4.0F,
               100,
               RecipeSerializer.BLASTING_RECIPE,
               { group: java.lang.String, category: CookingBookCategory, ingredient: Ingredient, result: ItemStack, experience: Float, cookingTime: Int ->
                  BlastingRecipe(group, category, ingredient, result, experience, cookingTime)
               }
            )
            .unlockedBy(RecipeProvider.getHasName(ModItems.SCHEELITE.get() as ItemLike), RecipeProvider.has(ModItems.SCHEELITE.get() as ItemLike))
            .save(writer, Mod.Companion.loc("${RecipeProvider.getItemName(ModItems.TUNGSTEN_INGOT.get() as ItemLike)}_blasting"))
            SimpleCookingRecipeBuilder.generic(
               Ingredient.of(arrayOf(ModItems.SCHEELITE_ORE.get(), ModItems.DEEPSLATE_SCHEELITE_ORE.get())),
               RecipeCategory.MISC,
               ModItems.TUNGSTEN_INGOT.get() as ItemLike,
               4.0F,
               100,
               RecipeSerializer.BLASTING_RECIPE,
               { group: java.lang.String, category: CookingBookCategory, ingredient: Ingredient, result: ItemStack, experience: Float, cookingTime: Int ->
                  BlastingRecipe(group, category, ingredient, result, experience, cookingTime)
               }
            )
            .unlockedBy(RecipeProvider.getHasName(ModItems.SCHEELITE_ORE.get() as ItemLike), RecipeProvider.has(ModTags.commonItemTag("ores/tungsten")))
            .save(writer, Mod.Companion.loc("${RecipeProvider.getItemName(ModItems.TUNGSTEN_INGOT.get() as ItemLike)}_blasting_from_ore"))
            SimpleCookingRecipeBuilder.generic(
               Ingredient.of(arrayOf(ModItems.TUNGSTEN_POWDER.get())),
               RecipeCategory.MISC,
               ModItems.TUNGSTEN_INGOT.get() as ItemLike,
               4.0F,
               100,
               RecipeSerializer.BLASTING_RECIPE,
               { group: java.lang.String, category: CookingBookCategory, ingredient: Ingredient, result: ItemStack, experience: Float, cookingTime: Int ->
                  BlastingRecipe(group, category, ingredient, result, experience, cookingTime)
               }
            )
            .unlockedBy(RecipeProvider.getHasName(ModItems.TUNGSTEN_POWDER.get() as ItemLike), RecipeProvider.has(ModItems.TUNGSTEN_POWDER.get() as ItemLike))
            .save(writer, Mod.Companion.loc("${RecipeProvider.getItemName(ModItems.TUNGSTEN_INGOT.get() as ItemLike)}_blasting_from_powder"))
            ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.TUNGSTEN_INGOT.get() as ItemLike, 9)
            .requires(ModItems.TUNGSTEN_BLOCK.get() as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(ModItems.TUNGSTEN_BLOCK.get() as ItemLike), RecipeProvider.has(ModItems.TUNGSTEN_BLOCK.get() as ItemLike))
            .save(writer, Mod.Companion.loc("${RecipeProvider.getItemName(ModItems.TUNGSTEN_INGOT.get() as ItemLike)}_from_block"))
            val var72: ShapelessRecipeBuilder = ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.TUNGSTEN_POWDER.get() as ItemLike)
            .requires(this.INGOTS_TUNGSTEN)
            .requires(ModTags.Items.HAMMER)
            .unlockedBy(RecipeProvider.getHasName(ModItems.HAMMER.get() as ItemLike), RecipeProvider.has(ModTags.Items.HAMMER))
            val var125: Mod.Companion = Mod.Companion
         var137 = RecipeProvider.getItemName(ModItems.TUNGSTEN_POWDER.get() as ItemLike)
         var72.save(writer, var125.loc(var137))
         var29 = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.TUNGSTEN_ROD.get() as ItemLike, 4)
            .pattern("a")
            .pattern("a")
            .define('a', this.INGOTS_TUNGSTEN)
            .unlockedBy(RecipeProvider.getHasName(ModItems.TUNGSTEN_INGOT.get() as ItemLike), RecipeProvider.has(this.INGOTS_TUNGSTEN))
            val var126: Mod.Companion = Mod.Companion
         var137 = RecipeProvider.getItemName(ModItems.TUNGSTEN_ROD.get() as ItemLike)
         var29.save(writer, var126.loc(var137))
         var29 = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.WHEEL.get() as ItemLike, 2)
            .pattern(" a ")
            .pattern("aba")
            .pattern(" a ")
            .define('a', Items.BLACK_WOOL as ItemLike)
            .define('b', net.neoforged.neoforge.common.Tags.Items.INGOTS_IRON)
            .unlockedBy(RecipeProvider.getHasName(Items.BLACK_WOOL as ItemLike), RecipeProvider.has(Items.BLACK_WOOL as ItemLike))
            val var127: Mod.Companion = Mod.Companion
         var137 = RecipeProvider.getItemName(ModItems.WHEEL.get() as ItemLike)
         var29.save(writer, var127.loc(var137))
      }

      private fun buildBlockRecipes(writer: RecipeOutput) {
         var var10000: ShapedRecipeBuilder = ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModItems.AIRCRAFT_CATAPULT.get() as ItemLike, 8)
            .pattern("aaa")
            .pattern("cbc")
            .pattern("ddd")
            .define('a', Items.POWERED_RAIL as ItemLike)
            .define('b', net.neoforged.neoforge.common.Tags.Items.STORAGE_BLOCKS_REDSTONE)
            .define('c', net.neoforged.neoforge.common.Tags.Items.INGOTS_COPPER)
            .define('d', net.neoforged.neoforge.common.Tags.Items.INGOTS_IRON)
            .unlockedBy(RecipeProvider.getHasName(Items.POWERED_RAIL as ItemLike), RecipeProvider.has(Items.POWERED_RAIL as ItemLike))
            var var10002: Mod.Companion = Mod.Companion
         var var10003: java.lang.String = RecipeProvider.getItemName(ModItems.AIRCRAFT_CATAPULT.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModItems.CATAPULT_CONTROLLER.get() as ItemLike, 1)
            .pattern("ddd")
            .pattern("cac")
            .pattern("ddd")
            .define('a', Items.COMPARATOR as ItemLike)
            .define('c', net.neoforged.neoforge.common.Tags.Items.INGOTS_COPPER)
            .define('d', net.neoforged.neoforge.common.Tags.Items.INGOTS_IRON)
            .unlockedBy(RecipeProvider.getHasName(Items.POWERED_RAIL as ItemLike), RecipeProvider.has(Items.POWERED_RAIL as ItemLike))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.CATAPULT_CONTROLLER.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModItems.SUPERB_ITEM_INTERFACE.get() as ItemLike)
            .pattern("cac")
            .pattern("aba")
            .pattern("cac")
            .define('a', Items.HOPPER as ItemLike)
            .define('b', Items.DROPPER as ItemLike)
            .define('c', this.INGOTS_STEEL)
            .unlockedBy(RecipeProvider.getHasName(Items.HOPPER as ItemLike), RecipeProvider.has(Items.DROPPER as ItemLike))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.SUPERB_ITEM_INTERFACE.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModItems.VEHICLE_ASSEMBLING_TABLE.get() as ItemLike)
            .pattern("aaa")
            .pattern("bcd")
            .pattern("eee")
            .define('a', Items.IRON_INGOT as ItemLike)
            .define('b', net.neoforged.neoforge.common.Tags.Items.STORAGE_BLOCKS_IRON)
            .define('c', Items.SMITHING_TABLE as ItemLike)
            .define('d', net.neoforged.neoforge.common.Tags.Items.GLASS_PANES)
            .define('e', this.INGOTS_STEEL)
            .unlockedBy(RecipeProvider.getHasName(Items.SMITHING_TABLE as ItemLike), RecipeProvider.has(Items.SMITHING_TABLE as ItemLike))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.VEHICLE_ASSEMBLING_TABLE.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.BARBED_WIRE.get() as ItemLike, 2)
            .pattern("aba")
            .define('a', ItemTags.PLANKS)
            .define('b', Items.IRON_BARS as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(Items.IRON_BARS as ItemLike), RecipeProvider.has(Items.IRON_BARS as ItemLike))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.BARBED_WIRE.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModItems.CEMENTED_CARBIDE_BLOCK.get() as ItemLike)
            .pattern("aaa")
            .pattern("aaa")
            .pattern("aaa")
            .define('a', ModItems.CEMENTED_CARBIDE_INGOT.get() as ItemLike)
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.CEMENTED_CARBIDE_INGOT.get() as ItemLike),
               RecipeProvider.has(ModItems.CEMENTED_CARBIDE_INGOT.get() as ItemLike)
            )
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.CEMENTED_CARBIDE_BLOCK.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.CHARGING_STATION.get() as ItemLike)
            .pattern("ada")
            .pattern("dcd")
            .pattern("aba")
            .define('a', this.PLATES_COPPER)
            .define('b', net.neoforged.neoforge.common.Tags.Items.INGOTS_IRON)
            .define('c', Items.BLAST_FURNACE as ItemLike)
            .define('d', ModItems.CELL.get() as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(ModItems.CELL.get() as ItemLike), RecipeProvider.has(ModItems.CELL.get() as ItemLike))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.CHARGING_STATION.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.DRAGON_TEETH.get() as ItemLike, 4)
            .pattern(" a ")
            .pattern("bbb")
            .pattern("bbb")
            .define('a', net.neoforged.neoforge.common.Tags.Items.NUGGETS_IRON)
            .define('b', Items.SMOOTH_STONE as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(Items.SMOOTH_STONE as ItemLike), RecipeProvider.has(Items.SMOOTH_STONE as ItemLike))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.DRAGON_TEETH.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.JUMP_PAD.get() as ItemLike)
            .pattern(" a ")
            .pattern("bcb")
            .pattern("bcb")
            .define('a', Items.STONE_PRESSURE_PLATE as ItemLike)
            .define('b', Items.LIME_CONCRETE as ItemLike)
            .define('c', Items.PISTON as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(Items.PISTON as ItemLike), RecipeProvider.has(Items.PISTON as ItemLike))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.JUMP_PAD.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModItems.LEAD_BLOCK.get() as ItemLike)
            .pattern("aaa")
            .pattern("aba")
            .pattern("aaa")
            .define('a', this.INGOTS_LEAD)
            .define('b', ModItems.LEAD_INGOT.get() as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(ModItems.LEAD_INGOT.get() as ItemLike), RecipeProvider.has(ModItems.LEAD_INGOT.get() as ItemLike))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.LEAD_BLOCK.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.REFORGING_TABLE.get() as ItemLike)
            .pattern("abc")
            .pattern("ded")
            .pattern("ddd")
            .define('a', net.neoforged.neoforge.common.Tags.Items.INGOTS_GOLD)
            .define('b', net.neoforged.neoforge.common.Tags.Items.GEMS_DIAMOND)
            .define('c', net.neoforged.neoforge.common.Tags.Items.DUSTS_REDSTONE)
            .define('d', Items.POLISHED_BASALT as ItemLike)
            .define('e', ModItems.ANCIENT_CPU.get() as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(ModItems.ANCIENT_CPU.get() as ItemLike), RecipeProvider.has(ModItems.ANCIENT_CPU.get() as ItemLike))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.REFORGING_TABLE.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModItems.SANDBAG.get() as ItemLike)
            .pattern("aba")
            .define('a', Items.PAPER as ItemLike)
            .define('b', net.neoforged.neoforge.common.Tags.Items.SANDS)
            .unlockedBy(RecipeProvider.getHasName(Items.PAPER as ItemLike), RecipeProvider.has(Items.PAPER as ItemLike))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.SANDBAG.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModItems.SILVER_BLOCK.get() as ItemLike)
            .pattern("aaa")
            .pattern("aba")
            .pattern("aaa")
            .define('a', this.INGOTS_SILVER)
            .define('b', ModItems.SILVER_INGOT.get() as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(ModItems.SILVER_INGOT.get() as ItemLike), RecipeProvider.has(ModItems.SILVER_INGOT.get() as ItemLike))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.SILVER_BLOCK.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModItems.STEEL_BLOCK.get() as ItemLike)
            .pattern("aaa")
            .pattern("aaa")
            .pattern("aaa")
            .define('a', this.INGOTS_STEEL)
            .unlockedBy(RecipeProvider.getHasName(ModItems.STEEL_INGOT.get() as ItemLike), RecipeProvider.has(this.INGOTS_STEEL))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.STEEL_BLOCK.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModItems.TUNGSTEN_BLOCK.get() as ItemLike)
            .pattern("aaa")
            .pattern("aba")
            .pattern("aaa")
            .define('a', this.INGOTS_TUNGSTEN)
            .define('b', ModItems.TUNGSTEN_INGOT.get() as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(ModItems.TUNGSTEN_INGOT.get() as ItemLike), RecipeProvider.has(ModItems.TUNGSTEN_INGOT.get() as ItemLike))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.TUNGSTEN_BLOCK.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.FUMO_25.get() as ItemLike)
            .pattern("ada")
            .pattern(" c ")
            .pattern("beb")
            .define('a', Items.IRON_BARS as ItemLike)
            .define('b', net.neoforged.neoforge.common.Tags.Items.INGOTS_IRON)
            .define('c', ModItems.MOTOR.get() as ItemLike)
            .define('d', Items.OBSERVER as ItemLike)
            .define('e', ModItems.CELL.get() as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(ModItems.MOTOR.get() as ItemLike), RecipeProvider.has(ModItems.MOTOR.get() as ItemLike))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.FUMO_25.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.BIOGAS_GENERATOR.get() as ItemLike)
            .pattern("aba")
            .pattern("cdc")
            .pattern("efe")
            .define('a', this.INGOTS_STEEL)
            .define('b', Items.HOPPER as ItemLike)
            .define('c', Items.TINTED_GLASS as ItemLike)
            .define('d', Items.CAULDRON as ItemLike)
            .define('e', ModItems.CELL.get() as ItemLike)
            .define('f', Items.BLAST_FURNACE as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(ModItems.CELL.get() as ItemLike), RecipeProvider.has(ModItems.CELL.get() as ItemLike))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.BIOGAS_GENERATOR.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModItems.BLUEPRINT_RESEARCH_TABLE.get() as ItemLike)
            .pattern("aaa")
            .pattern("dcb")
            .pattern("eee")
            .define('a', Items.IRON_INGOT as ItemLike)
            .define('b', ModItems.BATTERY.get() as ItemLike)
            .define('c', Items.CARTOGRAPHY_TABLE as ItemLike)
            .define('d', net.neoforged.neoforge.common.Tags.Items.STORAGE_BLOCKS_REDSTONE)
            .define('e', this.INGOTS_STEEL)
            .unlockedBy(RecipeProvider.getHasName(Items.CARTOGRAPHY_TABLE as ItemLike), RecipeProvider.has(Items.CARTOGRAPHY_TABLE as ItemLike))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.BLUEPRINT_RESEARCH_TABLE.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModItems.RAW_GALENA_BLOCK.get() as ItemLike)
            .pattern("aaa")
            .pattern("aaa")
            .pattern("aaa")
            .define('a', ModTags.commonItemTag("raw_materials/lead"))
            .unlockedBy(RecipeProvider.getHasName(ModItems.GALENA.get() as ItemLike), RecipeProvider.has(ModTags.commonItemTag("raw_materials/lead")))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.RAW_GALENA_BLOCK.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModItems.RAW_SCHEELITE_BLOCK.get() as ItemLike)
            .pattern("aaa")
            .pattern("aaa")
            .pattern("aaa")
            .define('a', Ingredient.of(ModTags.commonItemTag("raw_materials/tungsten")))
            .unlockedBy(RecipeProvider.getHasName(ModItems.SCHEELITE.get() as ItemLike), RecipeProvider.has(ModTags.commonItemTag("raw_materials/tungsten")))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.RAW_SCHEELITE_BLOCK.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModItems.RAW_SILVER_BLOCK.get() as ItemLike)
            .pattern("aaa")
            .pattern("aaa")
            .pattern("aaa")
            .define('a', ModTags.commonItemTag("raw_materials/silver"))
            .unlockedBy(RecipeProvider.getHasName(ModItems.RAW_SILVER.get() as ItemLike), RecipeProvider.has(ModTags.commonItemTag("raw_materials/silver")))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.RAW_SILVER_BLOCK.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
      }

      private fun buildVehicleRecipes(writer: RecipeOutput) {
         var var10000: VehicleAssemblingRecipeBuilder.Companion = VehicleAssemblingRecipeBuilder.Companion
         val var10001: Any = ModEntities.TOM_6.get()
         val var2: VehicleAssemblingRecipeBuilder = var10000.entity(var10001 as EntityType<*>, VehicleAssemblingRecipe.Category.AIRCRAFT)
         val var302: TagKey = ItemTags.PLANKS
         val var3: VehicleAssemblingRecipeBuilder = var2.require(var302, 5)
         var var303: ItemLike = (ItemLike)ModItems.BATTERY.get()
         val var4: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var3, var303, 0, 2, null)
         var303 = Items.MINECART
         val var5: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var4, var303, 0, 2, null)
         val var305: java.lang.String = RecipeProvider.getHasName(Items.MINECART as ItemLike)
         var var10002: Criterion = RecipeProvider.has(Items.MINECART as ItemLike)
         val var6: RecipeBuilder = var5.unlockedBy(var305, var10002)
         val var564: Mod.Companion = Mod.Companion
         var var10004: Any = ModEntities.TOM_6.get()
         var6.save(writer, var564.loc(this.getEntityTypeName(var10004 as EntityType<*>)))
         var10000 = VehicleAssemblingRecipeBuilder.Companion
         val var306: Any = ModEntities.ANNIHILATOR.get()
         val var8: VehicleAssemblingRecipeBuilder = var10000.entity(var306 as EntityType<*>, VehicleAssemblingRecipe.Category.DEFENSE)
            .require(this.STORAGE_BLOCK_STEEL, 24)
            var var307: ItemLike = Items.NETHERITE_BLOCK
         val var9: VehicleAssemblingRecipeBuilder = var8.require(var307, 3)
         var307 = (ItemLike)ModItems.LASER_UNIT.get()
         val var10: VehicleAssemblingRecipeBuilder = var9.require(var307, 32)
         var307 = (ItemLike)ModItems.LARGE_BATTERY_PACK.get()
         val var11: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var10, var307, 0, 2, null)
         var307 = (ItemLike)ModItems.ANNIHILATOR_BLUEPRINT.get()
         val var12: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var11, var307, 0, 2, null)
         val var311: java.lang.String = RecipeProvider.getHasName(ModItems.ANNIHILATOR_BLUEPRINT.get() as ItemLike)
         var10002 = RecipeProvider.has(ModItems.ANNIHILATOR_BLUEPRINT.get() as ItemLike)
         val var13: RecipeBuilder = var12.unlockedBy(var311, var10002)
         val var566: Mod.Companion = Mod.Companion
         var10004 = ModEntities.ANNIHILATOR.get()
         var13.save(writer, var566.loc(this.getEntityTypeName(var10004 as EntityType<*>)))
         var10000 = VehicleAssemblingRecipeBuilder.Companion
         var var312: Any = ModEntities.BL_132.get()
         val var15: VehicleAssemblingRecipeBuilder = var10000.entity(var312 as EntityType<*>, VehicleAssemblingRecipe.Category.DEFENSE)
            .require(this.STORAGE_BLOCK_STEEL, 10)
            var312 = ModItems.BL_132_BLUEPRINT.get()
         val var16: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var15, var312 as ItemLike, 0, 2, null)
         var312 = ModItems.CANNON_CORE.get()
         val var17: VehicleAssemblingRecipeBuilder = var16.require(var312 as ItemLike, 4)
         val var315: java.lang.String = RecipeProvider.getHasName(ModItems.BL_132_BLUEPRINT.get() as ItemLike)
         var10002 = RecipeProvider.has(ModItems.BL_132_BLUEPRINT.get() as ItemLike)
         val var18: RecipeBuilder = var17.unlockedBy(var315, var10002)
         val var568: Mod.Companion = Mod.Companion
         var10004 = ModEntities.BL_132.get()
         var18.save(writer, var568.loc(this.getEntityTypeName(var10004 as EntityType<*>)))
         var10000 = VehicleAssemblingRecipeBuilder.Companion
         var var316: Any = ModEntities.MLE_1934.get()
         val var20: VehicleAssemblingRecipeBuilder = var10000.entity(var316 as EntityType<*>, VehicleAssemblingRecipe.Category.DEFENSE)
            .require(this.STORAGE_BLOCK_STEEL, 8)
            var316 = ModItems.MLE_1934_BLUEPRINT.get()
         val var21: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var20, var316 as ItemLike, 0, 2, null)
         var316 = ModItems.CANNON_CORE.get()
         val var22: VehicleAssemblingRecipeBuilder = var21.require(var316 as ItemLike, 2)
         val var319: java.lang.String = RecipeProvider.getHasName(ModItems.MLE_1934_BLUEPRINT.get() as ItemLike)
         var10002 = RecipeProvider.has(ModItems.MLE_1934_BLUEPRINT.get() as ItemLike)
         val var23: RecipeBuilder = var22.unlockedBy(var319, var10002)
         val var570: Mod.Companion = Mod.Companion
         var10004 = ModEntities.MLE_1934.get()
         var23.save(writer, var570.loc(this.getEntityTypeName(var10004 as EntityType<*>)))
         var10000 = VehicleAssemblingRecipeBuilder.Companion
         var var320: Any = ModEntities.MK_42.get()
         val var25: VehicleAssemblingRecipeBuilder = var10000.entity(var320 as EntityType<*>, VehicleAssemblingRecipe.Category.DEFENSE)
            .require(this.STORAGE_BLOCK_STEEL, 6)
            var320 = ModItems.MK_42_BLUEPRINT.get()
         val var26: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var25, var320 as ItemLike, 0, 2, null)
         var320 = ModItems.CANNON_CORE.get()
         val var27: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var26, var320 as ItemLike, 0, 2, null)
         val var323: java.lang.String = RecipeProvider.getHasName(ModItems.MK_42_BLUEPRINT.get() as ItemLike)
         var10002 = RecipeProvider.has(ModItems.MK_42_BLUEPRINT.get() as ItemLike)
         val var28: RecipeBuilder = var27.unlockedBy(var323, var10002)
         val var572: Mod.Companion = Mod.Companion
         var10004 = ModEntities.MK_42.get()
         var28.save(writer, var572.loc(this.getEntityTypeName(var10004 as EntityType<*>)))
         var10000 = VehicleAssemblingRecipeBuilder.Companion
         var var324: Any = ModEntities.TYPE_63.get()
         val var30: VehicleAssemblingRecipeBuilder = var10000.entity(var324 as EntityType<*>, VehicleAssemblingRecipe.Category.DEFENSE)
            .require(this.STORAGE_BLOCK_STEEL, 1)
            var324 = ModItems.MORTAR_BARREL.get()
         val var31: VehicleAssemblingRecipeBuilder = var30.require(var324 as ItemLike, 12)
         var324 = ModItems.WHEEL.get()
         val var32: VehicleAssemblingRecipeBuilder = var31.require(var324 as ItemLike, 2)
         val var327: java.lang.String = RecipeProvider.getHasName(ModItems.MORTAR_BARREL.get() as ItemLike)
         var10002 = RecipeProvider.has(ModItems.MORTAR_BARREL.get() as ItemLike)
         val var33: RecipeBuilder = var32.unlockedBy(var327, var10002)
         val var574: Mod.Companion = Mod.Companion
         var10004 = ModEntities.TYPE_63.get()
         var33.save(writer, var574.loc(this.getEntityTypeName(var10004 as EntityType<*>)))
         var10000 = VehicleAssemblingRecipeBuilder.Companion
         var var328: Any = ModEntities.HPJ_11.get()
         val var35: VehicleAssemblingRecipeBuilder = var10000.entity(var328 as EntityType<*>, VehicleAssemblingRecipe.Category.DEFENSE)
            .require(this.STORAGE_BLOCK_STEEL, 5)
            var328 = ModItems.HPJ_11_BLUEPRINT.get()
         val var36: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var35, var328 as ItemLike, 0, 2, null)
         var328 = ModItems.CANNON_CORE.get()
         val var37: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var36, var328 as ItemLike, 0, 2, null)
         var328 = ModItems.MEDIUM_BATTERY_PACK.get()
         val var38: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var37, var328 as ItemLike, 0, 2, null)
         var328 = ModItems.LARGE_MOTOR.get()
         val var39: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var38, var328 as ItemLike, 0, 2, null)
         val var333: Item = Items.OBSERVER
         val var40: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var39, var333 as ItemLike, 0, 2, null)
         val var334: java.lang.String = RecipeProvider.getHasName(ModItems.HPJ_11_BLUEPRINT.get() as ItemLike)
         var10002 = RecipeProvider.has(ModItems.HPJ_11_BLUEPRINT.get() as ItemLike)
         val var41: RecipeBuilder = var40.unlockedBy(var334, var10002)
         val var576: Mod.Companion = Mod.Companion
         var10004 = ModEntities.HPJ_11.get()
         var41.save(writer, var576.loc(this.getEntityTypeName(var10004 as EntityType<*>)))
         var10000 = VehicleAssemblingRecipeBuilder.Companion
         var var335: Any = ModEntities.LASER_TOWER.get()
         val var43: VehicleAssemblingRecipeBuilder = var10000.entity(var335 as EntityType<*>, VehicleAssemblingRecipe.Category.DEFENSE)
            .require(this.STORAGE_BLOCK_STEEL, 1)
            var335 = ModItems.LASER_UNIT.get()
         val var44: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var43, var335 as ItemLike, 0, 2, null)
         var335 = ModItems.SMALL_BATTERY_PACK.get()
         val var45: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var44, var335 as ItemLike, 0, 2, null)
         var335 = ModItems.MOTOR.get()
         val var46: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var45, var335 as ItemLike, 0, 2, null)
         val var339: java.lang.String = RecipeProvider.getHasName(ModItems.LASER_UNIT.get() as ItemLike)
         var10002 = RecipeProvider.has(ModItems.LASER_UNIT.get() as ItemLike)
         val var47: RecipeBuilder = var46.unlockedBy(var339, var10002)
         val var578: Mod.Companion = Mod.Companion
         var10004 = ModEntities.LASER_TOWER.get()
         var47.save(writer, var578.loc(this.getEntityTypeName(var10004 as EntityType<*>)))
         var10000 = VehicleAssemblingRecipeBuilder.Companion
         val var340: Any = ModEntities.TOW.get()
         val var49: VehicleAssemblingRecipeBuilder = var10000.entity(var340 as EntityType<*>, VehicleAssemblingRecipe.Category.DEFENSE)
         var var341: ItemLike = Items.DISPENSER
         val var50: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var49, var341, 0, 2, null)
         var341 = (ItemLike)ModItems.MORTAR_BARREL.get()
         val var51: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var50, var341, 0, 2, null)
         var341 = (ItemLike)ModItems.ARTILLERY_INDICATOR.get()
         val var52: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var51, var341, 0, 2, null)
         var341 = (ItemLike)ModItems.MORTAR_BIPOD.get()
         val var53: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var52, var341, 0, 2, null)
         val var345: java.lang.String = RecipeProvider.getHasName(ModItems.ARTILLERY_INDICATOR.get() as ItemLike)
         var10002 = RecipeProvider.has(ModItems.ARTILLERY_INDICATOR.get() as ItemLike)
         val var54: RecipeBuilder = var53.unlockedBy(var345, var10002)
         val var580: Mod.Companion = Mod.Companion
         var10004 = ModEntities.TOW.get()
         var54.save(writer, var580.loc(this.getEntityTypeName(var10004 as EntityType<*>)))
         var10000 = VehicleAssemblingRecipeBuilder.Companion
         var var346: Any = ModEntities.WAVEFORCE_TOWER.get()
         val var56: VehicleAssemblingRecipeBuilder = var10000.entity(var346 as EntityType<*>, VehicleAssemblingRecipe.Category.DEFENSE)
            .require(this.STORAGE_BLOCK_STEEL, 10)
            var346 = ModItems.CEMENTED_CARBIDE_BLOCK.get()
         val var57: VehicleAssemblingRecipeBuilder = var56.require(var346 as ItemLike, 2)
         var var348: ItemLike = Items.REDSTONE_BLOCK
         val var58: VehicleAssemblingRecipeBuilder = var57.require(var348, 8)
         var348 = (ItemLike)ModItems.LASER_UNIT.get()
         val var59: VehicleAssemblingRecipeBuilder = var58.require(var348, 9)
         var348 = (ItemLike)ModItems.MEDIUM_BATTERY_PACK.get()
         val var60: VehicleAssemblingRecipeBuilder = var59.require(var348, 2)
         var348 = (ItemLike)ModItems.LARGE_MOTOR.get()
         val var61: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var60, var348, 0, 2, null)
         val var352: java.lang.String = RecipeProvider.getHasName(ModItems.LASER_UNIT.get() as ItemLike)
         var10002 = RecipeProvider.has(ModItems.LASER_UNIT.get() as ItemLike)
         val var62: RecipeBuilder = var61.unlockedBy(var352, var10002)
         val var582: Mod.Companion = Mod.Companion
         var10004 = ModEntities.WAVEFORCE_TOWER.get()
         var62.save(writer, var582.loc(this.getEntityTypeName(var10004 as EntityType<*>)))
         var10000 = VehicleAssemblingRecipeBuilder.Companion
         var var353: Any = ModEntities.WHEEL_CHAIR.get()
         val var64: VehicleAssemblingRecipeBuilder = var10000.entity(var353 as EntityType<*>, VehicleAssemblingRecipe.Category.CIVILIAN)
         var353 = ModItems.WHEEL.get()
         val var65: VehicleAssemblingRecipeBuilder = var64.require(var353 as ItemLike, 2)
         var353 = ModItems.CELL.get()
         val var66: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var65, var353 as ItemLike, 0, 2, null)
         var353 = ModItems.MOTOR.get()
         val var67: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var66, var353 as ItemLike, 0, 2, null)
         val var357: Item = Items.MINECART
         val var68: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var67, var357 as ItemLike, 0, 2, null)
         val var358: java.lang.String = RecipeProvider.getHasName(Items.MINECART as ItemLike)
         var10002 = RecipeProvider.has(Items.MINECART as ItemLike)
         val var69: RecipeBuilder = var68.unlockedBy(var358, var10002)
         val var584: Mod.Companion = Mod.Companion
         var10004 = ModEntities.WHEEL_CHAIR.get()
         var69.save(writer, var584.loc(this.getEntityTypeName(var10004 as EntityType<*>)))
         var10000 = VehicleAssemblingRecipeBuilder.Companion
         var var359: Any = ModEntities.LAV_150.get()
         val var71: VehicleAssemblingRecipeBuilder = var10000.entity(var359 as EntityType<*>, VehicleAssemblingRecipe.Category.LAND)
            .require(this.STORAGE_BLOCK_STEEL, 6)
            var359 = ModItems.LIGHT_ARMAMENT_MODULE.get()
         val var72: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var71, var359 as ItemLike, 0, 2, null)
         var359 = ModItems.MEDIUM_BATTERY_PACK.get()
         val var73: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var72, var359 as ItemLike, 0, 2, null)
         var359 = ModItems.WHEEL.get()
         val var74: VehicleAssemblingRecipeBuilder = var73.require(var359 as ItemLike, 4)
         var359 = ModItems.LARGE_MOTOR.get()
         val var75: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var74, var359 as ItemLike, 0, 2, null)
         val var364: java.lang.String = RecipeProvider.getHasName(ModItems.LARGE_MOTOR.get() as ItemLike)
         var10002 = RecipeProvider.has(ModItems.LARGE_MOTOR.get() as ItemLike)
         val var76: RecipeBuilder = var75.unlockedBy(var364, var10002)
         val var586: Mod.Companion = Mod.Companion
         var10004 = ModEntities.LAV_150.get()
         var76.save(writer, var586.loc(this.getEntityTypeName(var10004 as EntityType<*>)))
         var10000 = VehicleAssemblingRecipeBuilder.Companion
         var var365: Any = ModEntities.LAV_AD.get()
         val var78: VehicleAssemblingRecipeBuilder = var10000.entity(var365 as EntityType<*>, VehicleAssemblingRecipe.Category.LAND)
            .require(this.STORAGE_BLOCK_STEEL, 7)
            var365 = ModItems.MEDIUM_ARMAMENT_MODULE.get()
         val var79: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var78, var365 as ItemLike, 0, 2, null)
         var365 = ModItems.MEDIUM_BATTERY_PACK.get()
         val var80: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var79, var365 as ItemLike, 0, 2, null)
         var365 = ModItems.WHEEL.get()
         val var81: VehicleAssemblingRecipeBuilder = var80.require(var365 as ItemLike, 8)
         var365 = ModItems.LARGE_MOTOR.get()
         val var82: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var81, var365 as ItemLike, 0, 2, null)
         val var370: java.lang.String = RecipeProvider.getHasName(ModItems.LARGE_MOTOR.get() as ItemLike)
         var10002 = RecipeProvider.has(ModItems.LARGE_MOTOR.get() as ItemLike)
         val var83: RecipeBuilder = var82.unlockedBy(var370, var10002)
         val var588: Mod.Companion = Mod.Companion
         var10004 = ModEntities.LAV_AD.get()
         var83.save(writer, var588.loc(this.getEntityTypeName(var10004 as EntityType<*>)))
         var10000 = VehicleAssemblingRecipeBuilder.Companion
         var var371: Any = ModEntities.LAV_25.get()
         val var85: VehicleAssemblingRecipeBuilder = var10000.entity(var371 as EntityType<*>, VehicleAssemblingRecipe.Category.LAND)
            .require(this.STORAGE_BLOCK_STEEL, 7)
            var371 = ModItems.MEDIUM_ARMAMENT_MODULE.get()
         val var86: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var85, var371 as ItemLike, 0, 2, null)
         var371 = ModItems.MEDIUM_BATTERY_PACK.get()
         val var87: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var86, var371 as ItemLike, 0, 2, null)
         var371 = ModItems.WHEEL.get()
         val var88: VehicleAssemblingRecipeBuilder = var87.require(var371 as ItemLike, 8)
         var371 = ModItems.LARGE_MOTOR.get()
         val var89: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var88, var371 as ItemLike, 0, 2, null)
         val var376: java.lang.String = RecipeProvider.getHasName(ModItems.LARGE_MOTOR.get() as ItemLike)
         var10002 = RecipeProvider.has(ModItems.LARGE_MOTOR.get() as ItemLike)
         val var90: RecipeBuilder = var89.unlockedBy(var376, var10002)
         val var590: Mod.Companion = Mod.Companion
         var10004 = ModEntities.LAV_25.get()
         var90.save(writer, var590.loc(this.getEntityTypeName(var10004 as EntityType<*>)))
         var10000 = VehicleAssemblingRecipeBuilder.Companion
         var var377: Any = ModEntities.BMP_2.get()
         val var92: VehicleAssemblingRecipeBuilder = var10000.entity(var377 as EntityType<*>, VehicleAssemblingRecipe.Category.LAND)
            .require(this.STORAGE_BLOCK_STEEL, 8)
            var377 = ModItems.MEDIUM_ARMAMENT_MODULE.get()
         val var93: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var92, var377 as ItemLike, 0, 2, null)
         var377 = ModItems.MEDIUM_BATTERY_PACK.get()
         val var94: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var93, var377 as ItemLike, 0, 2, null)
         var377 = ModItems.TRACK.get()
         val var95: VehicleAssemblingRecipeBuilder = var94.require(var377 as ItemLike, 2)
         var377 = ModItems.LARGE_MOTOR.get()
         val var96: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var95, var377 as ItemLike, 0, 2, null)
         val var382: java.lang.String = RecipeProvider.getHasName(ModItems.LARGE_MOTOR.get() as ItemLike)
         var10002 = RecipeProvider.has(ModItems.LARGE_MOTOR.get() as ItemLike)
         val var97: RecipeBuilder = var96.unlockedBy(var382, var10002)
         val var592: Mod.Companion = Mod.Companion
         var10004 = ModEntities.BMP_2.get()
         var97.save(writer, var592.loc(this.getEntityTypeName(var10004 as EntityType<*>)))
         var10000 = VehicleAssemblingRecipeBuilder.Companion
         var var383: Any = ModEntities.BRADLEY.get()
         val var99: VehicleAssemblingRecipeBuilder = var10000.entity(var383 as EntityType<*>, VehicleAssemblingRecipe.Category.LAND)
            .require(this.STORAGE_BLOCK_STEEL, 8)
            var383 = ModItems.MEDIUM_ARMAMENT_MODULE.get()
         val var100: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var99, var383 as ItemLike, 0, 2, null)
         var383 = ModItems.MEDIUM_BATTERY_PACK.get()
         val var101: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var100, var383 as ItemLike, 0, 2, null)
         var383 = ModItems.TRACK.get()
         val var102: VehicleAssemblingRecipeBuilder = var101.require(var383 as ItemLike, 2)
         var383 = ModItems.LARGE_MOTOR.get()
         val var103: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var102, var383 as ItemLike, 0, 2, null)
         val var388: java.lang.String = RecipeProvider.getHasName(ModItems.LARGE_MOTOR.get() as ItemLike)
         var10002 = RecipeProvider.has(ModItems.LARGE_MOTOR.get() as ItemLike)
         val var104: RecipeBuilder = var103.unlockedBy(var388, var10002)
         val var594: Mod.Companion = Mod.Companion
         var10004 = ModEntities.BRADLEY.get()
         var104.save(writer, var594.loc(this.getEntityTypeName(var10004 as EntityType<*>)))
         var10000 = VehicleAssemblingRecipeBuilder.Companion
         var var389: Any = ModEntities.PRISM_TANK.get()
         val var106: VehicleAssemblingRecipeBuilder = var10000.entity(var389 as EntityType<*>, VehicleAssemblingRecipe.Category.LAND)
            .require(this.STORAGE_BLOCK_STEEL, 9)
            var389 = ModItems.LASER_UNIT.get()
         val var107: VehicleAssemblingRecipeBuilder = var106.require(var389 as ItemLike, 16)
         var389 = ModItems.LARGE_BATTERY_PACK.get()
         val var108: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var107, var389 as ItemLike, 0, 2, null)
         var389 = ModItems.TRACK.get()
         val var109: VehicleAssemblingRecipeBuilder = var108.require(var389 as ItemLike, 2)
         var389 = ModItems.LARGE_MOTOR.get()
         val var110: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var109, var389 as ItemLike, 0, 2, null)
         val var394: java.lang.String = RecipeProvider.getHasName(ModItems.LARGE_MOTOR.get() as ItemLike)
         var10002 = RecipeProvider.has(ModItems.LARGE_MOTOR.get() as ItemLike)
         val var111: RecipeBuilder = var110.unlockedBy(var394, var10002)
         val var596: Mod.Companion = Mod.Companion
         var10004 = ModEntities.PRISM_TANK.get()
         var111.save(writer, var596.loc(this.getEntityTypeName(var10004 as EntityType<*>)))
         var10000 = VehicleAssemblingRecipeBuilder.Companion
         var var395: Any = ModEntities.T_90A.get()
         val var113: VehicleAssemblingRecipeBuilder = var10000.entity(var395 as EntityType<*>, VehicleAssemblingRecipe.Category.LAND)
            .require(this.STORAGE_BLOCK_STEEL, 10)
            var395 = ModItems.HEAVY_ARMAMENT_MODULE.get()
         val var114: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var113, var395 as ItemLike, 0, 2, null)
         var395 = ModItems.MEDIUM_BATTERY_PACK.get()
         val var115: VehicleAssemblingRecipeBuilder = var114.require(var395 as ItemLike, 2)
         var395 = ModItems.TRACK.get()
         val var116: VehicleAssemblingRecipeBuilder = var115.require(var395 as ItemLike, 2)
         var395 = ModItems.LARGE_MOTOR.get()
         val var117: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var116, var395 as ItemLike, 0, 2, null)
         val var400: Item = Items.GREEN_DYE
         val var118: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var117, var400 as ItemLike, 0, 2, null)
         val var401: java.lang.String = RecipeProvider.getHasName(ModItems.LARGE_MOTOR.get() as ItemLike)
         var10002 = RecipeProvider.has(ModItems.LARGE_MOTOR.get() as ItemLike)
         val var119: RecipeBuilder = var118.unlockedBy(var401, var10002)
         val var598: Mod.Companion = Mod.Companion
         var10004 = ModEntities.T_90A.get()
         var119.save(writer, var598.loc(this.getEntityTypeName(var10004 as EntityType<*>)))
         var10000 = VehicleAssemblingRecipeBuilder.Companion
         var var402: Any = ModEntities.ZTZ_99A.get()
         val var121: VehicleAssemblingRecipeBuilder = var10000.entity(var402 as EntityType<*>, VehicleAssemblingRecipe.Category.LAND)
            .require(this.STORAGE_BLOCK_STEEL, 10)
            var402 = ModItems.HEAVY_ARMAMENT_MODULE.get()
         val var122: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var121, var402 as ItemLike, 0, 2, null)
         var402 = ModItems.MEDIUM_BATTERY_PACK.get()
         val var123: VehicleAssemblingRecipeBuilder = var122.require(var402 as ItemLike, 2)
         var402 = ModItems.TRACK.get()
         val var124: VehicleAssemblingRecipeBuilder = var123.require(var402 as ItemLike, 2)
         var402 = ModItems.LARGE_MOTOR.get()
         val var125: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var124, var402 as ItemLike, 0, 2, null)
         val var407: Item = Items.RED_DYE
         val var126: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var125, var407 as ItemLike, 0, 2, null)
         val var408: java.lang.String = RecipeProvider.getHasName(ModItems.LARGE_MOTOR.get() as ItemLike)
         var10002 = RecipeProvider.has(ModItems.LARGE_MOTOR.get() as ItemLike)
         val var127: RecipeBuilder = var126.unlockedBy(var408, var10002)
         val var600: Mod.Companion = Mod.Companion
         var10004 = ModEntities.ZTZ_99A.get()
         var127.save(writer, var600.loc(this.getEntityTypeName(var10004 as EntityType<*>)))
         var10000 = VehicleAssemblingRecipeBuilder.Companion
         var var409: Any = ModEntities.M_1A_2.get()
         val var129: VehicleAssemblingRecipeBuilder = var10000.entity(var409 as EntityType<*>, VehicleAssemblingRecipe.Category.LAND)
            .require(this.STORAGE_BLOCK_STEEL, 10)
            var409 = ModItems.HEAVY_ARMAMENT_MODULE.get()
         val var130: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var129, var409 as ItemLike, 0, 2, null)
         var409 = ModItems.MEDIUM_BATTERY_PACK.get()
         val var131: VehicleAssemblingRecipeBuilder = var130.require(var409 as ItemLike, 2)
         var409 = ModItems.TRACK.get()
         val var132: VehicleAssemblingRecipeBuilder = var131.require(var409 as ItemLike, 2)
         var409 = ModItems.LARGE_MOTOR.get()
         val var133: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var132, var409 as ItemLike, 0, 2, null)
         val var414: Item = Items.SAND
         val var134: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var133, var414 as ItemLike, 0, 2, null)
         val var415: java.lang.String = RecipeProvider.getHasName(ModItems.LARGE_MOTOR.get() as ItemLike)
         var10002 = RecipeProvider.has(ModItems.LARGE_MOTOR.get() as ItemLike)
         val var135: RecipeBuilder = var134.unlockedBy(var415, var10002)
         val var602: Mod.Companion = Mod.Companion
         var10004 = ModEntities.M_1A_2.get()
         var135.save(writer, var602.loc(this.getEntityTypeName(var10004 as EntityType<*>)))
         var10000 = VehicleAssemblingRecipeBuilder.Companion
         var var416: Any = ModEntities.YX_100.get()
         val var137: VehicleAssemblingRecipeBuilder = var10000.entity(var416 as EntityType<*>, VehicleAssemblingRecipe.Category.LAND)
            .require(this.STORAGE_BLOCK_STEEL, 8)
            var416 = ModItems.CEMENTED_CARBIDE_BLOCK.get()
         val var138: VehicleAssemblingRecipeBuilder = var137.require(var416 as ItemLike, 24)
         var416 = ModItems.HEAVY_ARMAMENT_MODULE.get()
         val var139: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var138, var416 as ItemLike, 0, 2, null)
         var416 = ModItems.MEDIUM_ARMAMENT_MODULE.get()
         val var140: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var139, var416 as ItemLike, 0, 2, null)
         var416 = ModItems.LARGE_BATTERY_PACK.get()
         val var141: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var140, var416 as ItemLike, 0, 2, null)
         var416 = ModItems.TRACK.get()
         val var142: VehicleAssemblingRecipeBuilder = var141.require(var416 as ItemLike, 2)
         var416 = ModItems.LARGE_MOTOR.get()
         val var143: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var142, var416 as ItemLike, 0, 2, null)
         val var423: java.lang.String = RecipeProvider.getHasName(ModItems.LARGE_MOTOR.get() as ItemLike)
         var10002 = RecipeProvider.has(ModItems.LARGE_MOTOR.get() as ItemLike)
         val var144: RecipeBuilder = var143.unlockedBy(var423, var10002)
         val var604: Mod.Companion = Mod.Companion
         var10004 = ModEntities.YX_100.get()
         var144.save(writer, var604.loc(this.getEntityTypeName(var10004 as EntityType<*>)))
         var10000 = VehicleAssemblingRecipeBuilder.Companion
         var var424: Any = ModEntities.PLZ_05.get()
         val var146: VehicleAssemblingRecipeBuilder = var10000.entity(var424 as EntityType<*>, VehicleAssemblingRecipe.Category.LAND)
            .require(this.STORAGE_BLOCK_STEEL, 10)
            var424 = ModItems.CANNON_CORE.get()
         val var147: VehicleAssemblingRecipeBuilder = var146.require(var424 as ItemLike, 1)
         var424 = ModItems.HEAVY_ARMAMENT_MODULE.get()
         val var148: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var147, var424 as ItemLike, 0, 2, null)
         var424 = ModItems.MEDIUM_BATTERY_PACK.get()
         val var149: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var148, var424 as ItemLike, 0, 2, null)
         var424 = ModItems.TRACK.get()
         val var150: VehicleAssemblingRecipeBuilder = var149.require(var424 as ItemLike, 2)
         var424 = ModItems.LARGE_MOTOR.get()
         val var151: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var150, var424 as ItemLike, 0, 2, null)
         val var430: java.lang.String = RecipeProvider.getHasName(ModItems.LARGE_MOTOR.get() as ItemLike)
         var10002 = RecipeProvider.has(ModItems.LARGE_MOTOR.get() as ItemLike)
         val var152: RecipeBuilder = var151.unlockedBy(var430, var10002)
         val var606: Mod.Companion = Mod.Companion
         var10004 = ModEntities.PLZ_05.get()
         var152.save(writer, var606.loc(this.getEntityTypeName(var10004 as EntityType<*>)))
         var10000 = VehicleAssemblingRecipeBuilder.Companion
         var var431: Any = ModEntities.FH_77BW.get()
         val var154: VehicleAssemblingRecipeBuilder = var10000.entity(var431 as EntityType<*>, VehicleAssemblingRecipe.Category.LAND)
            .require(this.STORAGE_BLOCK_STEEL, 12)
            var431 = ModItems.CANNON_CORE.get()
         val var155: VehicleAssemblingRecipeBuilder = var154.require(var431 as ItemLike, 1)
         var431 = ModItems.HEAVY_ARMAMENT_MODULE.get()
         val var156: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var155, var431 as ItemLike, 0, 2, null)
         var431 = ModItems.MEDIUM_BATTERY_PACK.get()
         val var157: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var156, var431 as ItemLike, 0, 2, null)
         var431 = ModItems.WHEEL.get()
         val var158: VehicleAssemblingRecipeBuilder = var157.require(var431 as ItemLike, 6)
         var431 = ModItems.LARGE_MOTOR.get()
         val var159: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var158, var431 as ItemLike, 0, 2, null)
         val var437: java.lang.String = RecipeProvider.getHasName(ModItems.LARGE_MOTOR.get() as ItemLike)
         var10002 = RecipeProvider.has(ModItems.LARGE_MOTOR.get() as ItemLike)
         val var160: RecipeBuilder = var159.unlockedBy(var437, var10002)
         val var608: Mod.Companion = Mod.Companion
         var10004 = ModEntities.FH_77BW.get()
         var160.save(writer, var608.loc(this.getEntityTypeName(var10004 as EntityType<*>)))
         var10000 = VehicleAssemblingRecipeBuilder.Companion
         val var438: Any = ModEntities.SPEEDBOAT.get()
         val var162: VehicleAssemblingRecipeBuilder = var10000.entity(var438 as EntityType<*>, VehicleAssemblingRecipe.Category.WATER)
            .require(this.STORAGE_BLOCK_STEEL, 2)
            val var439: TagKey = ItemTags.BOATS
         val var163: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var162, var439, 0, 2, null)
         var var440: Any = ModItems.LIGHT_ARMAMENT_MODULE.get()
         val var164: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var163, var440 as ItemLike, 0, 2, null)
         var440 = ModItems.SMALL_BATTERY_PACK.get()
         val var165: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var164, var440 as ItemLike, 0, 2, null)
         var440 = ModItems.LARGE_PROPELLER.get()
         val var166: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var165, var440 as ItemLike, 0, 2, null)
         var440 = ModItems.LARGE_MOTOR.get()
         val var167: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var166, var440 as ItemLike, 0, 2, null)
         val var444: java.lang.String = RecipeProvider.getHasName(ModItems.LIGHT_ARMAMENT_MODULE.get() as ItemLike)
         var10002 = RecipeProvider.has(ModItems.LIGHT_ARMAMENT_MODULE.get() as ItemLike)
         val var168: RecipeBuilder = var167.unlockedBy(var444, var10002)
         val var610: Mod.Companion = Mod.Companion
         var10004 = ModEntities.SPEEDBOAT.get()
         var168.save(writer, var610.loc(this.getEntityTypeName(var10004 as EntityType<*>)))
         var10000 = VehicleAssemblingRecipeBuilder.Companion
         val var445: Any = ModEntities.TINY_SPEEDBOAT.get()
         val var170: VehicleAssemblingRecipeBuilder = var10000.entity(var445 as EntityType<*>, VehicleAssemblingRecipe.Category.WATER)
         var var446: ItemLike = Items.IRON_INGOT
         val var171: VehicleAssemblingRecipeBuilder = var170.require(var446, 5)
         val var447: TagKey = ItemTags.BOATS
         val var172: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var171, var447, 0, 2, null)
         var446 = (ItemLike)ModItems.BATTERY.get()
         val var173: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var172, var446, 0, 2, null)
         var446 = (ItemLike)ModItems.PROPELLER.get()
         val var174: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var173, var446, 0, 2, null)
         var446 = (ItemLike)ModItems.MOTOR.get()
         val var175: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var174, var446, 0, 2, null)
         val var451: java.lang.String = RecipeProvider.getHasName(ModItems.MOTOR.get() as ItemLike)
         var10002 = RecipeProvider.has(ModItems.MOTOR.get() as ItemLike)
         val var176: RecipeBuilder = var175.unlockedBy(var451, var10002)
         val var612: Mod.Companion = Mod.Companion
         var10004 = ModEntities.TINY_SPEEDBOAT.get()
         var176.save(writer, var612.loc(this.getEntityTypeName(var10004 as EntityType<*>)))
         var10000 = VehicleAssemblingRecipeBuilder.Companion
         var var452: Any = ModEntities.AH_6.get()
         val var178: VehicleAssemblingRecipeBuilder = var10000.entity(var452 as EntityType<*>, VehicleAssemblingRecipe.Category.AIRCRAFT)
            .require(this.STORAGE_BLOCK_STEEL, 3)
            var452 = ModItems.LIGHT_ARMAMENT_MODULE.get()
         val var179: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var178, var452 as ItemLike, 0, 2, null)
         var452 = ModItems.MEDIUM_BATTERY_PACK.get()
         val var180: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var179, var452 as ItemLike, 0, 2, null)
         var452 = ModItems.LARGE_PROPELLER.get()
         val var181: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var180, var452 as ItemLike, 0, 2, null)
         var452 = ModItems.PROPELLER.get()
         val var182: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var181, var452 as ItemLike, 0, 2, null)
         var452 = ModItems.LARGE_MOTOR.get()
         val var183: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var182, var452 as ItemLike, 0, 2, null)
         val var458: java.lang.String = RecipeProvider.getHasName(ModItems.LARGE_PROPELLER.get() as ItemLike)
         var10002 = RecipeProvider.has(ModItems.LARGE_PROPELLER.get() as ItemLike)
         val var184: RecipeBuilder = var183.unlockedBy(var458, var10002)
         val var614: Mod.Companion = Mod.Companion
         var10004 = ModEntities.AH_6.get()
         var184.save(writer, var614.loc(this.getEntityTypeName(var10004 as EntityType<*>)))
         var10000 = VehicleAssemblingRecipeBuilder.Companion
         val var459: Any = ModEntities.KV_16.get()
         val var186: VehicleAssemblingRecipeBuilder = var10000.entity(var459 as EntityType<*>, VehicleAssemblingRecipe.Category.AIRCRAFT)
         var var460: ItemLike = Items.BUCKET
         val var187: VehicleAssemblingRecipeBuilder = var186.require(var460, 2).require(this.STORAGE_BLOCK_STEEL, 1)
         val var461: TagKey = ItemTags.PLANKS
         val var188: VehicleAssemblingRecipeBuilder = var187.require(var461, 2)
         var460 = (ItemLike)ModItems.LIGHT_ARMAMENT_MODULE.get()
         val var189: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var188, var460, 0, 2, null)
         var460 = (ItemLike)ModItems.SMALL_BATTERY_PACK.get()
         val var190: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var189, var460, 0, 2, null)
         var460 = (ItemLike)ModItems.PROPELLER.get()
         val var191: VehicleAssemblingRecipeBuilder = var190.require(var460, 1)
         var460 = (ItemLike)ModItems.LARGE_MOTOR.get()
         val var192: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var191, var460, 0, 2, null)
         val var466: java.lang.String = RecipeProvider.getHasName(ModItems.LARGE_PROPELLER.get() as ItemLike)
         var10002 = RecipeProvider.has(ModItems.LARGE_PROPELLER.get() as ItemLike)
         val var193: RecipeBuilder = var192.unlockedBy(var466, var10002)
         val var616: Mod.Companion = Mod.Companion
         var10004 = ModEntities.KV_16.get()
         var193.save(writer, var616.loc(this.getEntityTypeName(var10004 as EntityType<*>)))
         var10000 = VehicleAssemblingRecipeBuilder.Companion
         var var467: Any = ModEntities.JU_87.get()
         val var195: VehicleAssemblingRecipeBuilder = var10000.entity(var467 as EntityType<*>, VehicleAssemblingRecipe.Category.AIRCRAFT)
            .require(this.STORAGE_BLOCK_STEEL, 3)
            var467 = ModItems.MEDIUM_ARMAMENT_MODULE.get()
         val var196: VehicleAssemblingRecipeBuilder = var195.require(var467 as ItemLike, 1)
         var var469: ItemLike = Items.GOAT_HORN
         val var197: VehicleAssemblingRecipeBuilder = var196.require(var469, 1)
         var469 = (ItemLike)ModItems.MEDIUM_BATTERY_PACK.get()
         val var198: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var197, var469, 0, 2, null)
         var469 = (ItemLike)ModItems.LARGE_PROPELLER.get()
         val var199: VehicleAssemblingRecipeBuilder = var198.require(var469, 1)
         var469 = (ItemLike)ModItems.PROPELLER.get()
         val var200: VehicleAssemblingRecipeBuilder = var199.require(var469, 2)
         var469 = (ItemLike)ModItems.LARGE_MOTOR.get()
         val var201: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var200, var469, 0, 2, null)
         val var474: java.lang.String = RecipeProvider.getHasName(ModItems.LARGE_PROPELLER.get() as ItemLike)
         var10002 = RecipeProvider.has(ModItems.LARGE_PROPELLER.get() as ItemLike)
         val var202: RecipeBuilder = var201.unlockedBy(var474, var10002)
         val var618: Mod.Companion = Mod.Companion
         var10004 = ModEntities.JU_87.get()
         var202.save(writer, var618.loc(this.getEntityTypeName(var10004 as EntityType<*>)))
         var10000 = VehicleAssemblingRecipeBuilder.Companion
         var var475: Any = ModEntities.A_10A.get()
         val var204: VehicleAssemblingRecipeBuilder = var10000.entity(var475 as EntityType<*>, VehicleAssemblingRecipe.Category.AIRCRAFT)
            .require(this.STORAGE_BLOCK_STEEL, 6)
            var475 = ModItems.HEAVY_ARMAMENT_MODULE.get()
         val var205: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var204, var475 as ItemLike, 0, 2, null)
         var475 = ModItems.LARGE_BATTERY_PACK.get()
         val var206: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var205, var475 as ItemLike, 0, 2, null)
         var475 = ModItems.LARGE_PROPELLER.get()
         val var207: VehicleAssemblingRecipeBuilder = var206.require(var475 as ItemLike, 2)
         var475 = ModItems.LARGE_MOTOR.get()
         val var208: VehicleAssemblingRecipeBuilder = var207.require(var475 as ItemLike, 2)
         var475 = ModItems.WHEEL.get()
         val var209: VehicleAssemblingRecipeBuilder = var208.require(var475 as ItemLike, 3)
         val var481: java.lang.String = RecipeProvider.getHasName(ModItems.LARGE_PROPELLER.get() as ItemLike)
         var10002 = RecipeProvider.has(ModItems.LARGE_PROPELLER.get() as ItemLike)
         val var210: RecipeBuilder = var209.unlockedBy(var481, var10002)
         val var620: Mod.Companion = Mod.Companion
         var10004 = ModEntities.A_10A.get()
         var210.save(writer, var620.loc(this.getEntityTypeName(var10004 as EntityType<*>)))
         var10000 = VehicleAssemblingRecipeBuilder.Companion
         val var482: Any = ModEntities.TRUCK.get()
         val var212: VehicleAssemblingRecipeBuilder = var10000.entity(var482 as EntityType<*>, VehicleAssemblingRecipe.Category.CIVILIAN)
            .require(this.STORAGE_BLOCK_STEEL, 8)
            var var483: ItemLike = Items.CHEST
         val var213: VehicleAssemblingRecipeBuilder = var212.require(var483, 4)
         var483 = (ItemLike)ModItems.MEDIUM_BATTERY_PACK.get()
         val var214: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var213, var483, 0, 2, null)
         var483 = (ItemLike)ModItems.WHEEL.get()
         val var215: VehicleAssemblingRecipeBuilder = var214.require(var483, 6)
         var483 = (ItemLike)ModItems.LARGE_MOTOR.get()
         val var216: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var215, var483, 0, 2, null)
         val var487: java.lang.String = RecipeProvider.getHasName(ModItems.LARGE_MOTOR.get() as ItemLike)
         var10002 = RecipeProvider.has(ModItems.LARGE_MOTOR.get() as ItemLike)
         val var217: RecipeBuilder = var216.unlockedBy(var487, var10002)
         val var622: Mod.Companion = Mod.Companion
         var10004 = ModEntities.TRUCK.get()
         var217.save(writer, var622.loc(this.getEntityTypeName(var10004 as EntityType<*>)))
         var10000 = VehicleAssemblingRecipeBuilder.Companion
         val var488: Any = ModEntities.SODAYO_PICK_UP.get()
         val var219: VehicleAssemblingRecipeBuilder = var10000.entity(var488 as EntityType<*>, VehicleAssemblingRecipe.Category.CIVILIAN)
            .require(this.STORAGE_BLOCK_STEEL, 2)
            var var489: ItemLike = Items.CHEST
         val var220: VehicleAssemblingRecipeBuilder = var219.require(var489, 1)
         var489 = (ItemLike)ModItems.MEDIUM_BATTERY_PACK.get()
         val var221: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var220, var489, 0, 2, null)
         var489 = (ItemLike)ModItems.WHEEL.get()
         val var222: VehicleAssemblingRecipeBuilder = var221.require(var489, 4)
         var489 = (ItemLike)ModItems.LARGE_MOTOR.get()
         val var223: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var222, var489, 0, 2, null)
         val var493: java.lang.String = RecipeProvider.getHasName(ModItems.LARGE_MOTOR.get() as ItemLike)
         var10002 = RecipeProvider.has(ModItems.LARGE_MOTOR.get() as ItemLike)
         val var224: RecipeBuilder = var223.unlockedBy(var493, var10002)
         val var624: Mod.Companion = Mod.Companion
         var10004 = ModEntities.SODAYO_PICK_UP.get()
         var224.save(writer, var624.loc(this.getEntityTypeName(var10004 as EntityType<*>)))
         var10000 = VehicleAssemblingRecipeBuilder.Companion
         var var494: Any = ModEntities.SODAYO_PICK_UP_HMG.get()
         val var226: VehicleAssemblingRecipeBuilder = var10000.entity(var494 as EntityType<*>, VehicleAssemblingRecipe.Category.CIVILIAN)
            .require(this.STORAGE_BLOCK_STEEL, 2)
            var494 = ModItems.MEDIUM_BATTERY_PACK.get()
         val var227: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var226, var494 as ItemLike, 0, 2, null)
         var494 = ModItems.WHEEL.get()
         val var228: VehicleAssemblingRecipeBuilder = var227.require(var494 as ItemLike, 4)
         var494 = ModItems.LARGE_MOTOR.get()
         val var229: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var228, var494 as ItemLike, 0, 2, null)
         var494 = ModItems.LIGHT_ARMAMENT_MODULE.get()
         val var230: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var229, var494 as ItemLike, 0, 2, null)
         val var499: java.lang.String = RecipeProvider.getHasName(ModItems.LARGE_MOTOR.get() as ItemLike)
         var10002 = RecipeProvider.has(ModItems.LARGE_MOTOR.get() as ItemLike)
         val var231: RecipeBuilder = var230.unlockedBy(var499, var10002)
         val var626: Mod.Companion = Mod.Companion
         var10004 = ModEntities.SODAYO_PICK_UP_HMG.get()
         var231.save(writer, var626.loc(this.getEntityTypeName(var10004 as EntityType<*>)))
         var10000 = VehicleAssemblingRecipeBuilder.Companion
         var var500: Any = ModEntities.SODAYO_PICK_UP_ROCKET.get()
         val var233: VehicleAssemblingRecipeBuilder = var10000.entity(var500 as EntityType<*>, VehicleAssemblingRecipe.Category.CIVILIAN)
            .require(this.STORAGE_BLOCK_STEEL, 3)
            var500 = ModItems.MEDIUM_BATTERY_PACK.get()
         val var234: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var233, var500 as ItemLike, 0, 2, null)
         var500 = ModItems.WHEEL.get()
         val var235: VehicleAssemblingRecipeBuilder = var234.require(var500 as ItemLike, 4)
         var500 = ModItems.LARGE_MOTOR.get()
         val var236: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var235, var500 as ItemLike, 0, 2, null)
         var500 = ModItems.MORTAR_BARREL.get()
         val var237: VehicleAssemblingRecipeBuilder = var236.require(var500 as ItemLike, 12)
         val var505: java.lang.String = RecipeProvider.getHasName(ModItems.LARGE_MOTOR.get() as ItemLike)
         var10002 = RecipeProvider.has(ModItems.LARGE_MOTOR.get() as ItemLike)
         val var238: RecipeBuilder = var237.unlockedBy(var505, var10002)
         val var628: Mod.Companion = Mod.Companion
         var10004 = ModEntities.SODAYO_PICK_UP_ROCKET.get()
         var238.save(writer, var628.loc(this.getEntityTypeName(var10004 as EntityType<*>)))
         var10000 = VehicleAssemblingRecipeBuilder.Companion
         var var506: Any = ModEntities.SODAYO_PICK_UP_TOW.get()
         val var240: VehicleAssemblingRecipeBuilder = var10000.entity(var506 as EntityType<*>, VehicleAssemblingRecipe.Category.CIVILIAN)
            .require(this.STORAGE_BLOCK_STEEL, 3)
            var506 = ModItems.MEDIUM_BATTERY_PACK.get()
         val var241: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var240, var506 as ItemLike, 0, 2, null)
         var506 = ModItems.WHEEL.get()
         val var242: VehicleAssemblingRecipeBuilder = var241.require(var506 as ItemLike, 4)
         var506 = ModItems.LARGE_MOTOR.get()
         val var243: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var242, var506 as ItemLike, 0, 2, null)
         var var510: ItemLike = Items.DISPENSER
         val var244: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var243, var510, 0, 2, null)
         var510 = (ItemLike)ModItems.MORTAR_BARREL.get()
         val var245: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var244, var510, 0, 2, null)
         var510 = (ItemLike)ModItems.ARTILLERY_INDICATOR.get()
         val var246: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var245, var510, 0, 2, null)
         var510 = (ItemLike)ModItems.MORTAR_BIPOD.get()
         val var247: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var246, var510, 0, 2, null)
         val var514: java.lang.String = RecipeProvider.getHasName(ModItems.LARGE_MOTOR.get() as ItemLike)
         var10002 = RecipeProvider.has(ModItems.LARGE_MOTOR.get() as ItemLike)
         val var248: RecipeBuilder = var247.unlockedBy(var514, var10002)
         val var630: Mod.Companion = Mod.Companion
         var10004 = ModEntities.SODAYO_PICK_UP_TOW.get()
         var248.save(writer, var630.loc(this.getEntityTypeName(var10004 as EntityType<*>)))
         var10000 = VehicleAssemblingRecipeBuilder.Companion
         var var515: Any = ModEntities.MI_28.get()
         val var250: VehicleAssemblingRecipeBuilder = var10000.entity(var515 as EntityType<*>, VehicleAssemblingRecipe.Category.AIRCRAFT)
            .require(this.STORAGE_BLOCK_STEEL, 5)
            var515 = ModItems.HEAVY_ARMAMENT_MODULE.get()
         val var251: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var250, var515 as ItemLike, 0, 2, null)
         var515 = ModItems.MEDIUM_BATTERY_PACK.get()
         val var252: VehicleAssemblingRecipeBuilder = var251.require(var515 as ItemLike, 2)
         var515 = ModItems.WHEEL.get()
         val var253: VehicleAssemblingRecipeBuilder = var252.require(var515 as ItemLike, 3)
         var515 = ModItems.LARGE_PROPELLER.get()
         val var254: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var253, var515 as ItemLike, 0, 2, null)
         var515 = ModItems.PROPELLER.get()
         val var255: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var254, var515 as ItemLike, 0, 2, null)
         var515 = ModItems.LARGE_MOTOR.get()
         val var256: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var255, var515 as ItemLike, 0, 2, null)
         val var522: java.lang.String = RecipeProvider.getHasName(ModItems.HEAVY_ARMAMENT_MODULE.get() as ItemLike)
         var10002 = RecipeProvider.has(ModItems.HEAVY_ARMAMENT_MODULE.get() as ItemLike)
         val var257: RecipeBuilder = var256.unlockedBy(var522, var10002)
         val var632: Mod.Companion = Mod.Companion
         var10004 = ModEntities.MI_28.get()
         var257.save(writer, var632.loc(this.getEntityTypeName(var10004 as EntityType<*>)))
         var10000 = VehicleAssemblingRecipeBuilder.Companion
         var var523: Any = ModEntities.KIROV.get()
         val var259: VehicleAssemblingRecipeBuilder = var10000.entity(var523 as EntityType<*>, VehicleAssemblingRecipe.Category.AIRCRAFT)
         var523 = ModItems.LARGE_BATTERY_PACK.get()
         val var260: VehicleAssemblingRecipeBuilder = var259.require(var523 as ItemLike, 2).require(this.STORAGE_BLOCK_STEEL, 24)
         var523 = ModItems.HEAVY_ARMAMENT_MODULE.get()
         val var261: VehicleAssemblingRecipeBuilder = var260.require(var523 as ItemLike, 3)
         val var526: TagKey = ItemTags.WOOL
         val var262: VehicleAssemblingRecipeBuilder = var261.require(var526, 640)
         var var527: ItemLike = (ItemLike)ModItems.LARGE_MOTOR.get()
         val var263: VehicleAssemblingRecipeBuilder = var262.require(var527, 5)
         var527 = ModItems.LARGE_PROPELLER.get()
         val var264: VehicleAssemblingRecipeBuilder = var263.require(var527 as ItemLike, 5)
         var527 = Items.FLOWER_POT
         val var265: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var264, var527, 0, 2, null)
         val var530: Item = Items.WHITE_TULIP
         val var266: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var265, var530 as ItemLike, 0, 2, null)
         val var531: java.lang.String = RecipeProvider.getHasName(ModItems.LARGE_PROPELLER.get() as ItemLike)
         var10002 = RecipeProvider.has(ModItems.LARGE_PROPELLER.get() as ItemLike)
         val var267: RecipeBuilder = var266.unlockedBy(var531, var10002)
         val var634: Mod.Companion = Mod.Companion
         var10004 = ModEntities.KIROV.get()
         var267.save(writer, var634.loc(this.getEntityTypeName(var10004 as EntityType<*>)))
         var10000 = VehicleAssemblingRecipeBuilder.Companion
         var var532: Any = ModEntities.AC_130H.get()
         val var269: VehicleAssemblingRecipeBuilder = var10000.entity(var532 as EntityType<*>, VehicleAssemblingRecipe.Category.AIRCRAFT)
         var532 = ModItems.LARGE_BATTERY_PACK.get()
         val var270: VehicleAssemblingRecipeBuilder = var269.require(var532 as ItemLike, 2).require(this.STORAGE_BLOCK_STEEL, 16)
         var532 = ModItems.HEAVY_ARMAMENT_MODULE.get()
         val var271: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var270, var532 as ItemLike, 0, 2, null)
         var532 = ModItems.MEDIUM_ARMAMENT_MODULE.get()
         val var272: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var271, var532 as ItemLike, 0, 2, null)
         var532 = ModItems.LIGHT_ARMAMENT_MODULE.get()
         val var273: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var272, var532 as ItemLike, 0, 2, null)
         var532 = ModItems.LARGE_MOTOR.get()
         val var274: VehicleAssemblingRecipeBuilder = var273.require(var532 as ItemLike, 4)
         var532 = ModItems.LARGE_PROPELLER.get()
         val var275: VehicleAssemblingRecipeBuilder = var274.require(var532 as ItemLike, 4)
         var532 = ModItems.WHEEL.get()
         val var276: VehicleAssemblingRecipeBuilder = var275.require(var532 as ItemLike, 10)
         val var540: java.lang.String = RecipeProvider.getHasName(ModItems.HEAVY_ARMAMENT_MODULE.get() as ItemLike)
         var10002 = RecipeProvider.has(ModItems.HEAVY_ARMAMENT_MODULE.get() as ItemLike)
         val var277: RecipeBuilder = var276.unlockedBy(var540, var10002)
         val var636: Mod.Companion = Mod.Companion
         var10004 = ModEntities.AC_130H.get()
         var277.save(writer, var636.loc(this.getEntityTypeName(var10004 as EntityType<*>)))
         var10000 = VehicleAssemblingRecipeBuilder.Companion
         val var541: Any = ModItems.SMALL_BATTERY_PACK.get()
         val var279: VehicleAssemblingRecipeBuilder = var10000.item(var541 as ItemLike, 1, VehicleAssemblingRecipe.Category.MISC)
            .require(this.PLATES_COPPER, 4)
            val var542: TagKey = net.neoforged.neoforge.common.Tags.Items.GLASS_PANES
         val var280: VehicleAssemblingRecipeBuilder = var279.require(var542, 8)
         val var543: Item = Items.REDSTONE
         val var281: VehicleAssemblingRecipeBuilder = var280.require(var543 as ItemLike, 4)
         val var544: Item = Items.IRON_INGOT
         val var282: VehicleAssemblingRecipeBuilder = var281.require(var544 as ItemLike, 4)
         val var545: java.lang.String = RecipeProvider.getHasName(ModItems.COPPER_PLATE.get() as ItemLike)
         var10002 = RecipeProvider.has(ModItems.COPPER_PLATE.get() as ItemLike)
         var282.unlockedBy(var545, var10002)
            .save(writer, Mod.Companion.loc("${RecipeProvider.getItemName(ModItems.SMALL_BATTERY_PACK.get() as ItemLike)}_assembling"))
            var10000 = VehicleAssemblingRecipeBuilder.Companion
         val var546: Any = ModItems.MEDIUM_BATTERY_PACK.get()
         val var284: VehicleAssemblingRecipeBuilder = var10000.item(var546 as ItemLike, 1, VehicleAssemblingRecipe.Category.MISC)
            .require(this.PLATES_COPPER, 36)
            val var547: TagKey = net.neoforged.neoforge.common.Tags.Items.GLASS_PANES
         val var285: VehicleAssemblingRecipeBuilder = var284.require(var547, 72)
         val var548: Item = Items.REDSTONE
         val var286: VehicleAssemblingRecipeBuilder = var285.require(var548 as ItemLike, 36)
         val var549: Item = Items.IRON_INGOT
         val var287: VehicleAssemblingRecipeBuilder = var286.require(var549 as ItemLike, 36)
         val var550: java.lang.String = RecipeProvider.getHasName(ModItems.COPPER_PLATE.get() as ItemLike)
         var10002 = RecipeProvider.has(ModItems.COPPER_PLATE.get() as ItemLike)
         var287.unlockedBy(var550, var10002)
            .save(writer, Mod.Companion.loc("${RecipeProvider.getItemName(ModItems.MEDIUM_BATTERY_PACK.get() as ItemLike)}_assembling"))
            var10000 = VehicleAssemblingRecipeBuilder.Companion
         val var551: Any = ModItems.LARGE_BATTERY_PACK.get()
         val var289: VehicleAssemblingRecipeBuilder = var10000.item(var551 as ItemLike, 1, VehicleAssemblingRecipe.Category.MISC)
            .require(this.PLATES_COPPER, 144)
            val var552: TagKey = net.neoforged.neoforge.common.Tags.Items.GLASS_PANES
         val var290: VehicleAssemblingRecipeBuilder = var289.require(var552, 288)
         val var553: Item = Items.REDSTONE
         val var291: VehicleAssemblingRecipeBuilder = var290.require(var553 as ItemLike, 144)
         val var554: Item = Items.IRON_INGOT
         val var292: VehicleAssemblingRecipeBuilder = var291.require(var554 as ItemLike, 144)
         val var555: java.lang.String = RecipeProvider.getHasName(ModItems.COPPER_PLATE.get() as ItemLike)
         var10002 = RecipeProvider.has(ModItems.COPPER_PLATE.get() as ItemLike)
         var292.unlockedBy(var555, var10002)
            .save(writer, Mod.Companion.loc("${RecipeProvider.getItemName(ModItems.LARGE_BATTERY_PACK.get() as ItemLike)}_assembling"))
            var10000 = VehicleAssemblingRecipeBuilder.Companion
         var var556: ItemLike = (ItemLike)ModItems.VEHICLE_RESET_KIT.get()
         val var294: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(
            var10000.item(var556, 1, VehicleAssemblingRecipe.Category.MISC), this.INGOTS_STEEL, 0, 2, null
         )
         var556 = Items.PAPER
         val var295: VehicleAssemblingRecipeBuilder = var294.require(var556, 4)
         val var558: java.lang.String = RecipeProvider.getHasName(Items.PAPER as ItemLike)
         var10002 = RecipeProvider.has(Items.PAPER as ItemLike)
         var295.unlockedBy(var558, var10002)
            .save(writer, Mod.Companion.loc("${RecipeProvider.getItemName(ModItems.VEHICLE_RESET_KIT.get() as ItemLike)}_assembling"))
            var10000 = VehicleAssemblingRecipeBuilder.Companion
         val var559: Any = ModEntities.AIR_SHEEP.get()
         val var297: VehicleAssemblingRecipeBuilder = var10000.entity(var559 as EntityType<*>, VehicleAssemblingRecipe.Category.AIRCRAFT)
         var var560: TagKey = ItemTags.WOOL
         val var298: VehicleAssemblingRecipeBuilder = var297.require(var560, 16)
         var560 = ItemTags.BOATS
         val var299: VehicleAssemblingRecipeBuilder = VehicleAssemblingRecipeBuilder.require$default(var298, var560, 0, 2, null)
         val var562: Item = Items.MUTTON
         val var300: VehicleAssemblingRecipeBuilder = var299.require(var562 as ItemLike, 8)
         val var563: java.lang.String = RecipeProvider.getHasName(Items.WHITE_WOOL as ItemLike)
         var10002 = RecipeProvider.has(ItemTags.WOOL)
         val var301: RecipeBuilder = var300.unlockedBy(var563, var10002)
         val var642: Mod.Companion = Mod.Companion
         var10004 = ModEntities.AIR_SHEEP.get()
         var301.save(writer, var642.loc(this.getEntityTypeName(var10004 as EntityType<*>)))
      }

      private fun buildGunRecipes(writer: RecipeOutput) {
         var var10002: ItemLike = (ItemLike)ModItems.TRACHELIUM_BLUEPRINT.get()
         var10002 = var10002
         var var10003: ModRecipeProvider.GunRarity = ModRecipeProvider.GunRarity.VIRTUAL
         var var10004: TagKey = ModTags.Items.INGOTS_CEMENTED_CARBIDE
         var var10005: Any = ModItems.TRACHELIUM.get()
         this.gunSmithing(writer, var10002, var10003, var10004, var10005 as Item)
         var10002 = (ItemLike)ModItems.GLOCK_17_BLUEPRINT.get()
         var10002 = var10002
         var10003 = ModRecipeProvider.GunRarity.COMMON
         var10004 = this.PLATES_PLASTIC
         var10005 = ModItems.GLOCK_17.get()
         this.gunSmithing(writer, var10002, var10003, var10004, var10005 as Item)
         var10002 = (ItemLike)ModItems.MP_443_BLUEPRINT.get()
         var10002 = var10002
         var10003 = ModRecipeProvider.GunRarity.COMMON
         val var126: Item = Items.IRON_INGOT
         val var127: ItemLike = var126 as ItemLike
         var10005 = ModItems.MP_443.get()
         this.gunSmithing(writer, var10002, var10003, var127, var10005 as Item)
         var10002 = (ItemLike)ModItems.GLOCK_18_BLUEPRINT.get()
         var10002 = var10002
         var10003 = ModRecipeProvider.GunRarity.RARE
         var10004 = this.PLATES_PLASTIC
         var10005 = ModItems.GLOCK_18.get()
         this.gunSmithing(writer, var10002, var10003, var10004, var10005 as Item)
         var10002 = (ItemLike)ModItems.HUNTING_RIFLE_BLUEPRINT.get()
         var10002 = var10002
         var10003 = ModRecipeProvider.GunRarity.RARE
         var10004 = ItemTags.LOGS
         var10005 = ModItems.HUNTING_RIFLE.get()
         this.gunSmithing(writer, var10002, var10003, var10004, var10005 as Item)
         var10002 = (ItemLike)ModItems.M_79_BLUEPRINT.get()
         var10002 = var10002
         var10003 = ModRecipeProvider.GunRarity.RARE
         val var130: Item = Items.DISPENSER
         val var131: ItemLike = var130 as ItemLike
         var10005 = ModItems.M_79.get()
         this.gunSmithing(writer, var10002, var10003, var131, var10005 as Item)
         var10002 = (ItemLike)ModItems.RPG_BLUEPRINT.get()
         var10002 = var10002
         var10003 = ModRecipeProvider.GunRarity.RARE
         val var132: Item = Items.DISPENSER
         val var133: ItemLike = var132 as ItemLike
         var10005 = ModItems.RPG.get()
         this.gunSmithing(writer, var10002, var10003, var133, var10005 as Item)
         var10002 = (ItemLike)ModItems.BOCEK_BLUEPRINT.get()
         var10002 = var10002
         var10003 = ModRecipeProvider.GunRarity.EPIC
         val var134: Item = Items.BOW
         val var135: ItemLike = var134 as ItemLike
         var10005 = ModItems.BOCEK.get()
         this.gunSmithing(writer, var10002, var10003, var135, var10005 as Item)
         var10002 = (ItemLike)ModItems.M_4_BLUEPRINT.get()
         var10002 = var10002
         var10003 = ModRecipeProvider.GunRarity.RARE
         var10004 = this.INGOTS_STEEL
         var10005 = ModItems.M_4.get()
         this.gunSmithing(writer, var10002, var10003, var10004, var10005 as Item)
         var10002 = (ItemLike)ModItems.AA_12_BLUEPRINT.get()
         var10002 = var10002
         var10003 = ModRecipeProvider.GunRarity.LEGENDARY
         val var137: Item = Items.NETHERITE_INGOT
         val var138: ItemLike = var137 as ItemLike
         var10005 = ModItems.AA_12.get()
         this.gunSmithing(writer, var10002, var10003, var138, var10005 as Item)
         var10002 = (ItemLike)ModItems.HK_416_BLUEPRINT.get()
         var10002 = var10002
         var10003 = ModRecipeProvider.GunRarity.RARE
         var10004 = this.INGOTS_STEEL
         var10005 = ModItems.HK_416.get()
         this.gunSmithing(writer, var10002, var10003, var10004, var10005 as Item)
         var10002 = (ItemLike)ModItems.RPK_BLUEPRINT.get()
         var10002 = var10002
         var10003 = ModRecipeProvider.GunRarity.EPIC
         var10004 = ItemTags.LOGS
         var10005 = ModItems.RPK.get()
         this.gunSmithing(writer, var10002, var10003, var10004, var10005 as Item)
         var10002 = (ItemLike)ModItems.SKS_BLUEPRINT.get()
         var10002 = var10002
         var10003 = ModRecipeProvider.GunRarity.RARE
         var10004 = ItemTags.LOGS
         var10005 = ModItems.SKS.get()
         this.gunSmithing(writer, var10002, var10003, var10004, var10005 as Item)
         var10002 = (ItemLike)ModItems.NTW_20_BLUEPRINT.get()
         var10002 = var10002
         var10003 = ModRecipeProvider.GunRarity.LEGENDARY
         val var142: Item = Items.SPYGLASS
         val var143: ItemLike = var142 as ItemLike
         var10005 = ModItems.NTW_20.get()
         this.gunSmithing(writer, var10002, var10003, var143, var10005 as Item)
         var10002 = (ItemLike)ModItems.MP_5_BLUEPRINT.get()
         var10002 = var10002
         var10003 = ModRecipeProvider.GunRarity.RARE
         val var144: Item = Items.IRON_INGOT
         val var145: ItemLike = var144 as ItemLike
         var10005 = ModItems.MP_5.get()
         this.gunSmithing(writer, var10002, var10003, var145, var10005 as Item)
         var10002 = (ItemLike)ModItems.VECTOR_BLUEPRINT.get()
         var10002 = var10002
         var10003 = ModRecipeProvider.GunRarity.EPIC
         var10004 = ModTags.Items.INGOTS_CEMENTED_CARBIDE
         var10005 = ModItems.VECTOR.get()
         this.gunSmithing(writer, var10002, var10003, var10004, var10005 as Item)
         var10002 = (ItemLike)ModItems.MINIGUN_BLUEPRINT.get()
         var10002 = var10002
         var10003 = ModRecipeProvider.GunRarity.LEGENDARY
         var var147: ItemLike = (ItemLike)ModItems.MOTOR.get()
         var147 = var147
         var10005 = ModItems.MINIGUN.get()
         this.gunSmithing(writer, var10002, var10003, var147, var10005 as Item)
         var10002 = (ItemLike)ModItems.MK_14_BLUEPRINT.get()
         var10002 = var10002
         var10003 = ModRecipeProvider.GunRarity.EPIC
         val var149: TagKey = ModTags.Items.INGOTS_CEMENTED_CARBIDE
         var10005 = ModItems.MK_14.get()
         this.gunSmithing(writer, var10002, var10003, var149, var10005 as Item)
         var10002 = (ItemLike)ModItems.SENTINEL_BLUEPRINT.get()
         var10002 = var10002
         var10003 = ModRecipeProvider.GunRarity.EPIC
         var147 = (ItemLike)ModItems.CELL.get()
         var147 = var147
         var10005 = ModItems.SENTINEL.get()
         this.gunSmithing(writer, var10002, var10003, var147, var10005 as Item)
         var10002 = (ItemLike)ModItems.M_60_BLUEPRINT.get()
         var10002 = var10002
         var10003 = ModRecipeProvider.GunRarity.EPIC
         val var152: TagKey = ModTags.Items.INGOTS_CEMENTED_CARBIDE
         var10005 = ModItems.M_60.get()
         this.gunSmithing(writer, var10002, var10003, var152, var10005 as Item)
         var10002 = (ItemLike)ModItems.SVD_BLUEPRINT.get()
         var10002 = var10002
         var10003 = ModRecipeProvider.GunRarity.EPIC
         val var153: TagKey = ModTags.Items.INGOTS_CEMENTED_CARBIDE
         var10005 = ModItems.SVD.get()
         this.gunSmithing(writer, var10002, var10003, var153, var10005 as Item)
         var10002 = (ItemLike)ModItems.MARLIN_BLUEPRINT.get()
         var10002 = var10002
         var10003 = ModRecipeProvider.GunRarity.COMMON
         val var154: TagKey = ItemTags.LOGS
         var10005 = ModItems.MARLIN.get()
         this.gunSmithing(writer, var10002, var10003, var154, var10005 as Item)
         var10002 = (ItemLike)ModItems.M_870_BLUEPRINT.get()
         var10002 = var10002
         var10003 = ModRecipeProvider.GunRarity.RARE
         val var155: TagKey = this.INGOTS_STEEL
         var10005 = ModItems.M_870.get()
         this.gunSmithing(writer, var10002, var10003, var155, var10005 as Item)
         var10002 = (ItemLike)ModItems.M_98B_BLUEPRINT.get()
         var10002 = var10002
         var10003 = ModRecipeProvider.GunRarity.EPIC
         val var156: Item = Items.SPYGLASS
         var147 = var156 as ItemLike
         var10005 = ModItems.M_98B.get()
         this.gunSmithing(writer, var10002, var10003, var147, var10005 as Item)
         var10002 = (ItemLike)ModItems.AK_47_BLUEPRINT.get()
         var10002 = var10002
         var10003 = ModRecipeProvider.GunRarity.RARE
         val var158: TagKey = ItemTags.LOGS
         var10005 = ModItems.AK_47.get()
         this.gunSmithing(writer, var10002, var10003, var158, var10005 as Item)
         var10002 = (ItemLike)ModItems.AK_12_BLUEPRINT.get()
         var10002 = var10002
         var10003 = ModRecipeProvider.GunRarity.RARE
         val var159: TagKey = this.INGOTS_STEEL
         var10005 = ModItems.AK_12.get()
         this.gunSmithing(writer, var10002, var10003, var159, var10005 as Item)
         var10002 = (ItemLike)ModItems.DEVOTION_BLUEPRINT.get()
         var10002 = var10002
         var10003 = ModRecipeProvider.GunRarity.EPIC
         val var160: TagKey = ModTags.Items.INGOTS_CEMENTED_CARBIDE
         var10005 = ModItems.DEVOTION.get()
         this.gunSmithing(writer, var10002, var10003, var160, var10005 as Item)
         var10002 = (ItemLike)ModItems.TASER_BLUEPRINT.get()
         var10002 = var10002
         var10003 = ModRecipeProvider.GunRarity.COMMON
         val var161: TagKey = this.PLATES_PLASTIC
         var10005 = ModItems.TASER.get()
         this.gunSmithing(writer, var10002, var10003, var161, var10005 as Item)
         var10002 = (ItemLike)ModItems.M_1911_BLUEPRINT.get()
         var10002 = var10002
         var10003 = ModRecipeProvider.GunRarity.COMMON
         val var162: TagKey = this.INGOTS_STEEL
         var10005 = ModItems.M_1911.get()
         this.gunSmithing(writer, var10002, var10003, var162, var10005 as Item)
         var10002 = (ItemLike)ModItems.QBZ_95_BLUEPRINT.get()
         var10002 = var10002
         var10003 = ModRecipeProvider.GunRarity.RARE
         val var163: TagKey = this.PLATES_PLASTIC
         var10005 = ModItems.QBZ_95.get()
         this.gunSmithing(writer, var10002, var10003, var163, var10005 as Item)
         var10002 = (ItemLike)ModItems.QBZ_191_BLUEPRINT.get()
         var10002 = var10002
         var10003 = ModRecipeProvider.GunRarity.EPIC
         val var164: TagKey = ModTags.Items.INGOTS_CEMENTED_CARBIDE
         var10005 = ModItems.QBZ_191.get()
         this.gunSmithing(writer, var10002, var10003, var164, var10005 as Item)
         var10002 = (ItemLike)ModItems.AWM_BLUEPRINT.get()
         var10002 = var10002
         var10003 = ModRecipeProvider.GunRarity.EPIC
         val var165: Item = Items.SPYGLASS
         var147 = var165 as ItemLike
         var10005 = ModItems.AWM.get()
         this.gunSmithing(writer, var10002, var10003, var147, var10005 as Item)
         var10002 = (ItemLike)ModItems.K_98_BLUEPRINT.get()
         var10002 = var10002
         var10003 = ModRecipeProvider.GunRarity.RARE
         val var167: TagKey = ItemTags.LOGS
         var10005 = ModItems.K_98.get()
         this.gunSmithing(writer, var10002, var10003, var167, var10005 as Item)
         var10002 = (ItemLike)ModItems.MOSIN_NAGANT_BLUEPRINT.get()
         var10002 = var10002
         var10003 = ModRecipeProvider.GunRarity.RARE
         val var168: TagKey = ItemTags.LOGS
         var10005 = ModItems.MOSIN_NAGANT.get()
         this.gunSmithing(writer, var10002, var10003, var168, var10005 as Item)
         var10002 = (ItemLike)ModItems.JAVELIN_BLUEPRINT.get()
         var10002 = var10002
         var10003 = ModRecipeProvider.GunRarity.LEGENDARY
         var147 = (ItemLike)ModItems.ANCIENT_CPU.get()
         var147 = var147
         var10005 = ModItems.JAVELIN.get()
         this.gunSmithing(writer, var10002, var10003, var147, var10005 as Item)
         var10002 = (ItemLike)ModItems.IGLA_BLUEPRINT.get()
         var10002 = var10002
         var10003 = ModRecipeProvider.GunRarity.EPIC
         var147 = (ItemLike)ModItems.ANCIENT_CPU.get()
         var147 = var147
         var10005 = ModItems.IGLA_9K38.get()
         this.gunSmithing(writer, var10002, var10003, var147, var10005 as Item)
         var10002 = (ItemLike)ModItems.M_2_HB_BLUEPRINT.get()
         var10002 = var10002
         var10003 = ModRecipeProvider.GunRarity.RARE
         val var173: TagKey = this.STORAGE_BLOCK_STEEL
         var10005 = ModItems.M_2_HB.get()
         this.gunSmithing(writer, var10002, var10003, var173, var10005 as Item)
         var10002 = (ItemLike)ModItems.SECONDARY_CATACLYSM_BLUEPRINT.get()
         var10002 = var10002
         var10003 = ModRecipeProvider.GunRarity.VIRTUAL
         var147 = (ItemLike)ModItems.KNIFE.get()
         var147 = var147
         var10005 = ModItems.SECONDARY_CATACLYSM.get()
         this.gunSmithing(writer, var10002, var10003, var147, var10005 as Item)
         var10002 = (ItemLike)ModItems.INSIDIOUS_BLUEPRINT.get()
         var10002 = var10002
         var10003 = ModRecipeProvider.GunRarity.EPIC
         val var176: TagKey = ModTags.Items.INGOTS_CEMENTED_CARBIDE
         var10005 = ModItems.INSIDIOUS.get()
         this.gunSmithing(writer, var10002, var10003, var176, var10005 as Item)
         var10002 = (ItemLike)ModItems.QL_1031_BLUEPRINT.get()
         var10002 = var10002
         var10003 = ModRecipeProvider.GunRarity.VIRTUAL
         var147 = (ItemLike)ModItems.BATTERY.get()
         var147 = var147
         var10005 = ModItems.QL_1031.get()
         this.gunSmithing(writer, var10002, var10003, var147, var10005 as Item)
         var10002 = (ItemLike)ModItems.SUPER_STAR_SHOOTER_BLUEPRINT.get()
         var10002 = var10002
         var10003 = ModRecipeProvider.GunRarity.SUPERB
         var147 = (ItemLike)ModItems.MEDIUM_ARMAMENT_MODULE.get()
         var147 = var147
         var10005 = ModItems.SUPER_STAR_SHOOTER.get()
         this.gunSmithing(writer, var10002, var10003, var147, var10005 as Item)
         val var10000: ShapedRecipeBuilder = ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.HOMEMADE_SHOTGUN.get() as ItemLike)
            .pattern("aab")
            .pattern("ccc")
            .pattern(" dc")
            .define('a', ModItems.IRON_MATERIALS.barrel.get() as ItemLike)
            .define('b', Items.FLINT_AND_STEEL as ItemLike)
            .define('c', ItemTags.PLANKS)
            .define('d', net.neoforged.neoforge.common.Tags.Items.DUSTS_REDSTONE)
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.IRON_MATERIALS.barrel.get() as ItemLike),
               RecipeProvider.has(ModItems.IRON_MATERIALS.barrel.get() as ItemLike)
            )
            val var83: Mod.Companion = Mod.Companion
         val var124: java.lang.String = RecipeProvider.getItemName(ModItems.HOMEMADE_SHOTGUN.get() as ItemLike)
         var10000.save(writer, var83.loc(var124))
      }

      private fun buildBlueprintRecipes(writer: RecipeOutput) {
         var var10002: Any = ModItems.TRACHELIUM_BLUEPRINT.get()
         this.copyBlueprint(writer, var10002 as ItemLike)
         var10002 = ModItems.GLOCK_17_BLUEPRINT.get()
         this.copyBlueprint(writer, var10002 as ItemLike)
         var10002 = ModItems.MP_443_BLUEPRINT.get()
         this.copyBlueprint(writer, var10002 as ItemLike)
         var10002 = ModItems.GLOCK_18_BLUEPRINT.get()
         this.copyBlueprint(writer, var10002 as ItemLike)
         var10002 = ModItems.HUNTING_RIFLE_BLUEPRINT.get()
         this.copyBlueprint(writer, var10002 as ItemLike)
         var10002 = ModItems.M_79_BLUEPRINT.get()
         this.copyBlueprint(writer, var10002 as ItemLike)
         var10002 = ModItems.RPG_BLUEPRINT.get()
         this.copyBlueprint(writer, var10002 as ItemLike)
         var10002 = ModItems.BOCEK_BLUEPRINT.get()
         this.copyBlueprint(writer, var10002 as ItemLike)
         var10002 = ModItems.M_4_BLUEPRINT.get()
         this.copyBlueprint(writer, var10002 as ItemLike)
         var10002 = ModItems.AA_12_BLUEPRINT.get()
         this.copyBlueprint(writer, var10002 as ItemLike)
         var10002 = ModItems.HK_416_BLUEPRINT.get()
         this.copyBlueprint(writer, var10002 as ItemLike)
         var10002 = ModItems.RPK_BLUEPRINT.get()
         this.copyBlueprint(writer, var10002 as ItemLike)
         var10002 = ModItems.SKS_BLUEPRINT.get()
         this.copyBlueprint(writer, var10002 as ItemLike)
         var10002 = ModItems.NTW_20_BLUEPRINT.get()
         this.copyBlueprint(writer, var10002 as ItemLike)
         var10002 = ModItems.MP_5_BLUEPRINT.get()
         this.copyBlueprint(writer, var10002 as ItemLike)
         var10002 = ModItems.VECTOR_BLUEPRINT.get()
         this.copyBlueprint(writer, var10002 as ItemLike)
         var10002 = ModItems.MINIGUN_BLUEPRINT.get()
         this.copyBlueprint(writer, var10002 as ItemLike)
         var10002 = ModItems.MK_14_BLUEPRINT.get()
         this.copyBlueprint(writer, var10002 as ItemLike)
         var10002 = ModItems.SENTINEL_BLUEPRINT.get()
         this.copyBlueprint(writer, var10002 as ItemLike)
         var10002 = ModItems.M_60_BLUEPRINT.get()
         this.copyBlueprint(writer, var10002 as ItemLike)
         var10002 = ModItems.SVD_BLUEPRINT.get()
         this.copyBlueprint(writer, var10002 as ItemLike)
         var10002 = ModItems.MARLIN_BLUEPRINT.get()
         this.copyBlueprint(writer, var10002 as ItemLike)
         var10002 = ModItems.M_870_BLUEPRINT.get()
         this.copyBlueprint(writer, var10002 as ItemLike)
         var10002 = ModItems.AWM_BLUEPRINT.get()
         this.copyBlueprint(writer, var10002 as ItemLike)
         var10002 = ModItems.M_98B_BLUEPRINT.get()
         this.copyBlueprint(writer, var10002 as ItemLike)
         var10002 = ModItems.AK_47_BLUEPRINT.get()
         this.copyBlueprint(writer, var10002 as ItemLike)
         var10002 = ModItems.AK_12_BLUEPRINT.get()
         this.copyBlueprint(writer, var10002 as ItemLike)
         var10002 = ModItems.DEVOTION_BLUEPRINT.get()
         this.copyBlueprint(writer, var10002 as ItemLike)
         var10002 = ModItems.TASER_BLUEPRINT.get()
         this.copyBlueprint(writer, var10002 as ItemLike)
         var10002 = ModItems.M_1911_BLUEPRINT.get()
         this.copyBlueprint(writer, var10002 as ItemLike)
         var10002 = ModItems.QBZ_95_BLUEPRINT.get()
         this.copyBlueprint(writer, var10002 as ItemLike)
         var10002 = ModItems.QBZ_191_BLUEPRINT.get()
         this.copyBlueprint(writer, var10002 as ItemLike)
         var10002 = ModItems.K_98_BLUEPRINT.get()
         this.copyBlueprint(writer, var10002 as ItemLike)
         var10002 = ModItems.MOSIN_NAGANT_BLUEPRINT.get()
         this.copyBlueprint(writer, var10002 as ItemLike)
         var10002 = ModItems.JAVELIN_BLUEPRINT.get()
         this.copyBlueprint(writer, var10002 as ItemLike)
         var10002 = ModItems.IGLA_BLUEPRINT.get()
         this.copyBlueprint(writer, var10002 as ItemLike)
         var10002 = ModItems.M_2_HB_BLUEPRINT.get()
         this.copyBlueprint(writer, var10002 as ItemLike)
         var10002 = ModItems.SECONDARY_CATACLYSM_BLUEPRINT.get()
         this.copyBlueprint(writer, var10002 as ItemLike)
         var10002 = ModItems.INSIDIOUS_BLUEPRINT.get()
         this.copyBlueprint(writer, var10002 as ItemLike)
         var10002 = ModItems.MK_42_BLUEPRINT.get()
         this.copyBlueprint(writer, var10002 as ItemLike)
         var10002 = ModItems.MLE_1934_BLUEPRINT.get()
         this.copyBlueprint(writer, var10002 as ItemLike)
         var10002 = ModItems.BL_132_BLUEPRINT.get()
         this.copyBlueprint(writer, var10002 as ItemLike)
         var10002 = ModItems.HPJ_11_BLUEPRINT.get()
         this.copyBlueprint(writer, var10002 as ItemLike)
         var10002 = ModItems.ANNIHILATOR_BLUEPRINT.get()
         this.copyBlueprint(writer, var10002 as ItemLike)
         var10002 = ModItems.QL_1031_BLUEPRINT.get()
         this.copyBlueprint(writer, var10002 as ItemLike)
         var10002 = ModItems.SUPER_STAR_SHOOTER_BLUEPRINT.get()
         this.copyBlueprint(writer, var10002 as ItemLike)
      }

      private fun buildPerkRecipes(writer: RecipeOutput) {
         var var10000: ShapedRecipeBuilder = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.EMPTY_PERK.get() as ItemLike)
            .pattern("cbc")
            .pattern("bab")
            .pattern("cbc")
            .define('a', Items.PAPER as ItemLike)
            .define('b', Items.LAPIS_LAZULI as ItemLike)
            .define('c', net.neoforged.neoforge.common.Tags.Items.INGOTS_IRON)
            .unlockedBy(RecipeProvider.getHasName(Items.PAPER as ItemLike), RecipeProvider.has(Items.PAPER as ItemLike))
            val var10002: Mod.Companion = Mod.Companion
         val var10003: java.lang.String = RecipeProvider.getItemName(ModItems.EMPTY_PERK.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         val var3: RecipeCategory = RecipeCategory.MISC
         var var10001: Any = ModItems.PERK_ITEMS.get(ModPerks.INSTANCE.AP_BULLET)
         ShapedRecipeBuilder.shaped(var3, (var10001 as DeferredHolder).get() as ItemLike)
            .pattern("cbc")
            .pattern("bab")
            .pattern("cbc")
            .define('a', ModItems.EMPTY_PERK.get() as ItemLike)
            .define('b', ModTags.commonItemTag("storage_blocks/tungsten"))
            .define('c', this.INGOTS_TUNGSTEN)
            .unlockedBy(RecipeProvider.getHasName(ModItems.EMPTY_PERK.get() as ItemLike), RecipeProvider.has(ModItems.EMPTY_PERK.get() as ItemLike))
            .save(writer, this.perkLoc(ModPerks.INSTANCE.AP_BULLET))
            val var4: RecipeCategory = RecipeCategory.MISC
         var10001 = ModItems.PERK_ITEMS.get(ModPerks.INSTANCE.CUPID_ARROW)
         var10000 = ShapedRecipeBuilder.shaped(var4, (var10001 as DeferredHolder).get() as ItemLike)
            .pattern("cbc")
            .pattern("dad")
            .pattern("cbc")
            .define('a', ModItems.EMPTY_PERK.get() as ItemLike)
            .define('b', Items.BOW as ItemLike)
            .define('c', ItemTags.ARROWS)
            val var29: Character = 'd'
         val var55: Holder = Potions.HEALING
         var10000.define(var29, this.getPotionIngredient(var55))
            .unlockedBy(RecipeProvider.getHasName(ModItems.EMPTY_PERK.get() as ItemLike), RecipeProvider.has(ModItems.EMPTY_PERK.get() as ItemLike))
            .save(writer, this.perkLoc(ModPerks.INSTANCE.CUPID_ARROW))
            val var6: RecipeCategory = RecipeCategory.MISC
         var var30: Any = ModItems.PERK_ITEMS.get(ModPerks.INSTANCE.FIREFLY)
         ShapedRecipeBuilder.shaped(var6, (var30 as DeferredHolder).get() as ItemLike)
            .pattern("cbc")
            .pattern("bab")
            .pattern("cbc")
            .define('a', ModItems.EMPTY_PERK.get() as ItemLike)
            .define('b', Ingredient.of(arrayOf(Items.OCHRE_FROGLIGHT, Items.VERDANT_FROGLIGHT, Items.PEARLESCENT_FROGLIGHT)))
            .define('c', ModItems.HIGH_ENERGY_EXPLOSIVES.get() as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(ModItems.EMPTY_PERK.get() as ItemLike), RecipeProvider.has(ModItems.EMPTY_PERK.get() as ItemLike))
            .save(writer, this.perkLoc(ModPerks.INSTANCE.FIREFLY))
            val var8: RecipeCategory = RecipeCategory.MISC
         var30 = ModItems.PERK_ITEMS.get(ModPerks.INSTANCE.HE_BULLET)
         ShapedRecipeBuilder.shaped(var8, (var30 as DeferredHolder).get() as ItemLike)
            .pattern("cbc")
            .pattern("bab")
            .pattern("cbc")
            .define('a', ModItems.EMPTY_PERK.get() as ItemLike)
            .define('b', Items.TNT as ItemLike)
            .define('c', ModItems.HIGH_ENERGY_EXPLOSIVES.get() as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(ModItems.EMPTY_PERK.get() as ItemLike), RecipeProvider.has(ModItems.EMPTY_PERK.get() as ItemLike))
            .save(writer, this.perkLoc(ModPerks.INSTANCE.HE_BULLET))
            val var9: RecipeCategory = RecipeCategory.MISC
         var30 = ModItems.PERK_ITEMS.get(ModPerks.INSTANCE.INCENDIARY_BULLET)
         ShapedRecipeBuilder.shaped(var9, (var30 as DeferredHolder).get() as ItemLike)
            .pattern("bbb")
            .pattern("cac")
            .pattern("bbb")
            .define('a', ModItems.EMPTY_PERK.get() as ItemLike)
            .define('b', Items.BLAZE_POWDER as ItemLike)
            .define('c', Items.DRAGON_BREATH as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(ModItems.EMPTY_PERK.get() as ItemLike), RecipeProvider.has(ModItems.EMPTY_PERK.get() as ItemLike))
            .save(writer, this.perkLoc(ModPerks.INSTANCE.INCENDIARY_BULLET))
            val var10: RecipeCategory = RecipeCategory.MISC
         var30 = ModItems.PERK_ITEMS.get(ModPerks.INSTANCE.INTELLIGENT_CHIP)
         ShapedRecipeBuilder.shaped(var10, (var30 as DeferredHolder).get() as ItemLike)
            .pattern("bbb")
            .pattern("bab")
            .pattern("bbb")
            .define('a', ModItems.EMPTY_PERK.get() as ItemLike)
            .define('b', ModItems.ANCIENT_CPU.get() as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(ModItems.EMPTY_PERK.get() as ItemLike), RecipeProvider.has(ModItems.EMPTY_PERK.get() as ItemLike))
            .save(writer, this.perkLoc(ModPerks.INSTANCE.INTELLIGENT_CHIP))
            val var11: RecipeCategory = RecipeCategory.MISC
         var30 = ModItems.PERK_ITEMS.get(ModPerks.INSTANCE.JHP_BULLET)
         ShapedRecipeBuilder.shaped(var11, (var30 as DeferredHolder).get() as ItemLike)
            .pattern("cbc")
            .pattern("bab")
            .pattern("cbc")
            .define('a', ModItems.EMPTY_PERK.get() as ItemLike)
            .define('b', net.neoforged.neoforge.common.Tags.Items.STORAGE_BLOCKS_COPPER)
            .define('c', net.neoforged.neoforge.common.Tags.Items.INGOTS_COPPER)
            .unlockedBy(RecipeProvider.getHasName(ModItems.EMPTY_PERK.get() as ItemLike), RecipeProvider.has(ModItems.EMPTY_PERK.get() as ItemLike))
            .save(writer, this.perkLoc(ModPerks.INSTANCE.JHP_BULLET))
            val var12: RecipeCategory = RecipeCategory.MISC
         var30 = ModItems.PERK_ITEMS.get(ModPerks.INSTANCE.LONGER_WIRE)
         ShapedRecipeBuilder.shaped(var12, (var30 as DeferredHolder).get() as ItemLike)
            .pattern("bbb")
            .pattern("bab")
            .pattern("bbb")
            .define('a', ModItems.EMPTY_PERK.get() as ItemLike)
            .define('b', Items.STRING as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(ModItems.EMPTY_PERK.get() as ItemLike), RecipeProvider.has(ModItems.EMPTY_PERK.get() as ItemLike))
            .save(writer, this.perkLoc(ModPerks.INSTANCE.LONGER_WIRE))
            val var13: RecipeCategory = RecipeCategory.MISC
         var30 = ModItems.PERK_ITEMS.get(ModPerks.INSTANCE.MICRO_MISSILE)
         ShapedRecipeBuilder.shaped(var13, (var30 as DeferredHolder).get() as ItemLike)
            .pattern("cbc")
            .pattern("bab")
            .pattern("cbc")
            .define('a', ModItems.EMPTY_PERK.get() as ItemLike)
            .define('b', ModItems.GRAIN.get() as ItemLike)
            .define('c', Items.FIREWORK_ROCKET as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(ModItems.EMPTY_PERK.get() as ItemLike), RecipeProvider.has(ModItems.EMPTY_PERK.get() as ItemLike))
            .save(writer, this.perkLoc(ModPerks.INSTANCE.MICRO_MISSILE))
            val var14: RecipeCategory = RecipeCategory.MISC
         var30 = ModItems.PERK_ITEMS.get(ModPerks.INSTANCE.PHASE_PENETRATING_BULLET)
         ShapedRecipeBuilder.shaped(var14, (var30 as DeferredHolder).get() as ItemLike)
            .pattern("cbc")
            .pattern("bab")
            .pattern("cbc")
            .define('a', ModItems.EMPTY_PERK.get() as ItemLike)
            .define('b', net.neoforged.neoforge.common.Tags.Items.INGOTS_NETHERITE)
            .define('c', ModItems.AP_HEAD.get() as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(ModItems.EMPTY_PERK.get() as ItemLike), RecipeProvider.has(ModItems.EMPTY_PERK.get() as ItemLike))
            .save(writer, this.perkLoc(ModPerks.INSTANCE.PHASE_PENETRATING_BULLET))
            val var15: RecipeCategory = RecipeCategory.MISC
         var30 = ModItems.PERK_ITEMS.get(ModPerks.INSTANCE.POISONOUS_BULLET)
         ShapedRecipeBuilder.shaped(var15, (var30 as DeferredHolder).get() as ItemLike)
            .pattern("cbc")
            .pattern("bab")
            .pattern("cbc")
            .define('a', ModItems.EMPTY_PERK.get() as ItemLike)
            .define('b', ModTags.commonItemTag("storage_blocks/lead"))
            .define('c', Items.SPIDER_EYE as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(ModItems.EMPTY_PERK.get() as ItemLike), RecipeProvider.has(ModItems.EMPTY_PERK.get() as ItemLike))
            .save(writer, this.perkLoc(ModPerks.INSTANCE.POISONOUS_BULLET))
            val var16: RecipeCategory = RecipeCategory.MISC
         var30 = ModItems.PERK_ITEMS.get(ModPerks.INSTANCE.POWERFUL_ATTRACTION)
         ShapedRecipeBuilder.shaped(var16, (var30 as DeferredHolder).get() as ItemLike)
            .pattern("dbe")
            .pattern("cac")
            .pattern(" c ")
            .define('a', ModItems.EMPTY_PERK.get() as ItemLike)
            .define('b', net.neoforged.neoforge.common.Tags.Items.ENDER_PEARLS)
            .define('c', net.neoforged.neoforge.common.Tags.Items.INGOTS_IRON)
            .define('d', net.neoforged.neoforge.common.Tags.Items.DUSTS_REDSTONE)
            .define('e', net.neoforged.neoforge.common.Tags.Items.GEMS_LAPIS)
            .unlockedBy(RecipeProvider.getHasName(ModItems.EMPTY_PERK.get() as ItemLike), RecipeProvider.has(ModItems.EMPTY_PERK.get() as ItemLike))
            .save(writer, this.perkLoc(ModPerks.INSTANCE.POWERFUL_ATTRACTION))
            val var17: RecipeCategory = RecipeCategory.MISC
         var30 = ModItems.PERK_ITEMS.get(ModPerks.INSTANCE.REGENERATION)
         ShapedRecipeBuilder.shaped(var17, (var30 as DeferredHolder).get() as ItemLike)
            .pattern("ccc")
            .pattern("bab")
            .pattern("ddd")
            .define('a', ModItems.EMPTY_PERK.get() as ItemLike)
            .define('b', ModItems.CELL.get() as ItemLike)
            .define('c', Items.DAYLIGHT_DETECTOR as ItemLike)
            .define('d', net.neoforged.neoforge.common.Tags.Items.INGOTS_GOLD)
            .unlockedBy(RecipeProvider.getHasName(ModItems.EMPTY_PERK.get() as ItemLike), RecipeProvider.has(ModItems.EMPTY_PERK.get() as ItemLike))
            .save(writer, this.perkLoc(ModPerks.INSTANCE.REGENERATION))
            val var18: RecipeCategory = RecipeCategory.MISC
         var30 = ModItems.PERK_ITEMS.get(ModPerks.INSTANCE.RIOT_BULLET)
         ShapedRecipeBuilder.shaped(var18, (var30 as DeferredHolder).get() as ItemLike)
            .pattern("cbc")
            .pattern("bab")
            .pattern("cbc")
            .define('a', ModItems.EMPTY_PERK.get() as ItemLike)
            .define('b', Items.SLIME_BLOCK as ItemLike)
            .define('c', Items.COBWEB as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(ModItems.EMPTY_PERK.get() as ItemLike), RecipeProvider.has(ModItems.EMPTY_PERK.get() as ItemLike))
            .save(writer, this.perkLoc(ModPerks.INSTANCE.RIOT_BULLET))
            val var19: RecipeCategory = RecipeCategory.MISC
         var30 = ModItems.PERK_ITEMS.get(ModPerks.INSTANCE.SILVER_BULLET)
         ShapedRecipeBuilder.shaped(var19, (var30 as DeferredHolder).get() as ItemLike)
            .pattern("cbc")
            .pattern("bab")
            .pattern("cbc")
            .define('a', ModItems.EMPTY_PERK.get() as ItemLike)
            .define('b', ModTags.commonItemTag("storage_blocks/silver"))
            .define('c', this.INGOTS_SILVER)
            .unlockedBy(RecipeProvider.getHasName(ModItems.EMPTY_PERK.get() as ItemLike), RecipeProvider.has(ModItems.EMPTY_PERK.get() as ItemLike))
            .save(writer, this.perkLoc(ModPerks.INSTANCE.SILVER_BULLET))
            val var20: RecipeCategory = RecipeCategory.MISC
         var30 = ModItems.PERK_ITEMS.get(ModPerks.INSTANCE.TURBO_CHARGER)
         ShapedRecipeBuilder.shaped(var20, (var30 as DeferredHolder).get() as ItemLike)
            .pattern("cbc")
            .pattern("bab")
            .pattern("cbc")
            .define('a', ModItems.EMPTY_PERK.get() as ItemLike)
            .define('b', Items.PISTON as ItemLike)
            .define('c', this.INGOTS_STEEL)
            .unlockedBy(RecipeProvider.getHasName(ModItems.EMPTY_PERK.get() as ItemLike), RecipeProvider.has(ModItems.EMPTY_PERK.get() as ItemLike))
            .save(writer, this.perkLoc(ModPerks.INSTANCE.TURBO_CHARGER))
            val var21: RecipeCategory = RecipeCategory.MISC
         var30 = ModItems.PERK_ITEMS.get(ModPerks.INSTANCE.VOLT_OVERLOAD)
         ShapedRecipeBuilder.shaped(var21, (var30 as DeferredHolder).get() as ItemLike)
            .pattern("cec")
            .pattern("bab")
            .pattern("bdb")
            .define('a', ModItems.EMPTY_PERK.get() as ItemLike)
            .define('b', ModItems.CELL.get() as ItemLike)
            .define('c', Items.LIGHTNING_ROD as ItemLike)
            .define('d', ModTags.commonItemTag("dusts/coal_coke"))
            .define('e', net.neoforged.neoforge.common.Tags.Items.INGOTS_IRON)
            .unlockedBy(RecipeProvider.getHasName(ModItems.EMPTY_PERK.get() as ItemLike), RecipeProvider.has(ModItems.EMPTY_PERK.get() as ItemLike))
            .save(writer, this.perkLoc(ModPerks.INSTANCE.VOLT_OVERLOAD))
            val var22: RecipeCategory = RecipeCategory.MISC
         var30 = ModItems.PERK_ITEMS.get(ModPerks.INSTANCE.BACKPACK_LINKED_MAGAZINE)
         var10000 = ShapedRecipeBuilder.shaped(var22, (var30 as DeferredHolder).get() as ItemLike).pattern("cbc").pattern("bab").pattern("cbc")
         val var47: Character = 'a'
         var var53: Any = ModItems.PERK_ITEMS.get(ModPerks.INSTANCE.SUBSISTENCE)
         var10000 = var10000.define(var47, (var53 as DeferredHolder).get() as ItemLike)
            .define('b', net.neoforged.neoforge.common.Tags.Items.CHESTS_ENDER)
            .define('c', net.neoforged.neoforge.common.Tags.Items.CHESTS_WOODEN)
            val var48: Any = ModItems.PERK_ITEMS.get(ModPerks.INSTANCE.SUBSISTENCE)
         val var49: java.lang.String = RecipeProvider.getHasName((var48 as DeferredHolder).get() as ItemLike)
         var53 = ModItems.PERK_ITEMS.get(ModPerks.INSTANCE.SUBSISTENCE)
         var10000.unlockedBy(var49, RecipeProvider.has((var53 as DeferredHolder).get() as ItemLike))
            .save(writer, this.perkLoc(ModPerks.INSTANCE.BACKPACK_LINKED_MAGAZINE))
            val var25: RecipeCategory = RecipeCategory.MISC
         var var50: Any = ModItems.PERK_ITEMS.get(ModPerks.INSTANCE.POWERFUL_COOLER)
         ShapedRecipeBuilder.shaped(var25, (var50 as DeferredHolder).get() as ItemLike)
            .pattern("cdc")
            .pattern("bab")
            .pattern("cdc")
            .define('a', ModItems.EMPTY_PERK.get() as ItemLike)
            .define('b', Items.POWDER_SNOW_BUCKET as ItemLike)
            .define('c', Items.BLUE_ICE as ItemLike)
            .define('d', ModTags.commonItemTag("storage_blocks/silver"))
            .unlockedBy(RecipeProvider.getHasName(ModItems.EMPTY_PERK.get() as ItemLike), RecipeProvider.has(ModItems.EMPTY_PERK.get() as ItemLike))
            .unlockedBy(RecipeProvider.getHasName(Items.POWDER_SNOW_BUCKET as ItemLike), RecipeProvider.has(Items.POWDER_SNOW_BUCKET as ItemLike))
            .save(writer, this.perkLoc(ModPerks.INSTANCE.POWERFUL_COOLER))
            val var26: RecipeCategory = RecipeCategory.MISC
         var50 = ModItems.PERK_ITEMS.get(ModPerks.INSTANCE.BLADE_BULLET)
         ShapedRecipeBuilder.shaped(var26, (var50 as DeferredHolder).get() as ItemLike)
            .pattern("dbd")
            .pattern("cac")
            .pattern("ebe")
            .define('a', ModItems.EMPTY_PERK.get() as ItemLike)
            .define('b', this.STORAGE_BLOCK_STEEL)
            .define('c', ModItems.BARBED_WIRE.get() as ItemLike)
            .define('d', ModItems.KNIFE.get() as ItemLike)
            .define('e', ModItems.CLAYMORE_MINE.get() as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(ModItems.EMPTY_PERK.get() as ItemLike), RecipeProvider.has(ModItems.EMPTY_PERK.get() as ItemLike))
            .unlockedBy(RecipeProvider.getHasName(ModItems.CLAYMORE_MINE.get() as ItemLike), RecipeProvider.has(ModItems.CLAYMORE_MINE.get() as ItemLike))
            .save(writer, this.perkLoc(ModPerks.INSTANCE.BLADE_BULLET))
            val var27: RecipeCategory = RecipeCategory.MISC
         var50 = ModItems.PERK_ITEMS.get(ModPerks.INSTANCE.AQUA_BULLET)
         ShapedRecipeBuilder.shaped(var27, (var50 as DeferredHolder).get() as ItemLike)
            .pattern("dbd")
            .pattern("cac")
            .pattern("dcd")
            .define('a', ModItems.EMPTY_PERK.get() as ItemLike)
            .define('b', Items.TRIDENT as ItemLike)
            .define('c', Items.PRISMARINE_SHARD as ItemLike)
            .define('d', ItemTags.FISHES)
            .unlockedBy(RecipeProvider.getHasName(ModItems.EMPTY_PERK.get() as ItemLike), RecipeProvider.has(ModItems.EMPTY_PERK.get() as ItemLike))
            .unlockedBy(RecipeProvider.getHasName(Items.TRIDENT as ItemLike), RecipeProvider.has(Items.TRIDENT as ItemLike))
            .save(writer, this.perkLoc(ModPerks.INSTANCE.AQUA_BULLET))
         }

      private fun buildMiscRecipes(writer: RecipeOutput) {
         var var10000: ShapedRecipeBuilder = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.DOG_TAG.get() as ItemLike)
            .pattern("a")
            .pattern("b")
            .define('a', Items.CHAIN as ItemLike)
            .define('b', Items.NAME_TAG as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(Items.NAME_TAG as ItemLike), RecipeProvider.has(Items.NAME_TAG as ItemLike))
            var var10002: Mod.Companion = Mod.Companion
         var var10003: java.lang.String = RecipeProvider.getItemName(ModItems.DOG_TAG.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.DRONE.get() as ItemLike, 4)
            .pattern("a a")
            .pattern("bcb")
            .pattern(" e ")
            .define('a', ModItems.PROPELLER.get() as ItemLike)
            .define('b', ModItems.MOTOR.get() as ItemLike)
            .define('c', this.PLATES_PLASTIC)
            .define('e', ModItems.CELL.get() as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(ModItems.PROPELLER.get() as ItemLike), RecipeProvider.has(ModItems.PROPELLER.get() as ItemLike))
            .unlockedBy(RecipeProvider.getHasName(ModItems.MOTOR.get() as ItemLike), RecipeProvider.has(ModItems.MOTOR.get() as ItemLike))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.DRONE.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.FIRING_PARAMETERS.get() as ItemLike)
            .pattern("a")
            .pattern("b")
            .pattern("c")
            .define('a', Items.TARGET as ItemLike)
            .define('b', Items.PAPER as ItemLike)
            .define('c', ItemTags.PLANKS)
            .unlockedBy(RecipeProvider.getHasName(Items.TARGET as ItemLike), RecipeProvider.has(Items.TARGET as ItemLike))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.FIRING_PARAMETERS.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.IFF.get() as ItemLike)
            .pattern("ab")
            .pattern("c ")
            .define('a', net.neoforged.neoforge.common.Tags.Items.DUSTS_REDSTONE)
            .define('b', net.neoforged.neoforge.common.Tags.Items.GEMS_LAPIS)
            .define('c', this.PLATES_COPPER)
            .unlockedBy(RecipeProvider.getHasName(Items.LAPIS_LAZULI as ItemLike), RecipeProvider.has(Items.LAPIS_LAZULI as ItemLike))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.IFF.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.THERMAL_IMAGING_GOGGLES.get() as ItemLike)
            .pattern("aba")
            .pattern("cfc")
            .pattern("ede")
            .define('a', Items.EMERALD as ItemLike)
            .define('b', net.neoforged.neoforge.common.Tags.Items.GLASS_PANES)
            .define('c', Items.SPIDER_EYE as ItemLike)
            .define('d', ModItems.CELL.get() as ItemLike)
            .define('e', Items.OBSERVER as ItemLike)
            .define('f', Items.DAYLIGHT_DETECTOR as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(Items.SPIDER_EYE as ItemLike), RecipeProvider.has(Items.SPIDER_EYE as ItemLike))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.THERMAL_IMAGING_GOGGLES.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.PARACHUTE.get() as ItemLike)
            .pattern("aaa")
            .pattern("b b")
            .pattern("bcb")
            .define('a', Items.PHANTOM_MEMBRANE as ItemLike)
            .define('b', Items.STRING as ItemLike)
            .define('c', Items.LEATHER as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(Items.PHANTOM_MEMBRANE as ItemLike), RecipeProvider.has(Items.PHANTOM_MEMBRANE as ItemLike))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.PARACHUTE.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.TRANSCRIPT.get() as ItemLike)
            .pattern("a")
            .pattern("b")
            .pattern("c")
            .define('a', net.neoforged.neoforge.common.Tags.Items.NUGGETS_IRON)
            .define('b', Items.PAPER as ItemLike)
            .define('c', ItemTags.PLANKS)
            .unlockedBy(RecipeProvider.getHasName(Items.PAPER as ItemLike), RecipeProvider.has(Items.PAPER as ItemLike))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.TRANSCRIPT.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.DATA_CHIP_SUBSTRATE.get() as ItemLike, 4)
            .pattern("dad")
            .pattern("aba")
            .pattern("dad")
            .define('a', this.PLATES_COPPER)
            .define('b', Items.AMETHYST_SHARD as ItemLike)
            .define('d', Items.IRON_INGOT as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(Items.IRON_INGOT as ItemLike), RecipeProvider.has(Items.IRON_INGOT as ItemLike))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.DATA_CHIP_SUBSTRATE.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.COMMON_BLUEPRINT_DATA_CHIP.get() as ItemLike)
            .pattern(" a ")
            .pattern("cbc")
            .pattern(" d ")
            .define('a', net.neoforged.neoforge.common.Tags.Items.GLASS_BLOCKS)
            .define('b', ModItems.DATA_CHIP_SUBSTRATE.get() as ItemLike)
            .define('c', Items.IRON_INGOT as ItemLike)
            .define('d', net.neoforged.neoforge.common.Tags.Items.NUGGETS_GOLD)
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.DATA_CHIP_SUBSTRATE.get() as ItemLike), RecipeProvider.has(ModItems.DATA_CHIP_SUBSTRATE.get() as ItemLike)
            )
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.COMMON_BLUEPRINT_DATA_CHIP.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.RARE_BLUEPRINT_DATA_CHIP.get() as ItemLike)
            .pattern(" a ")
            .pattern("cbc")
            .pattern(" d ")
            .define('a', net.neoforged.neoforge.common.Tags.Items.GLASS_BLOCKS)
            .define('b', ModItems.DATA_CHIP_SUBSTRATE.get() as ItemLike)
            .define('c', this.INGOTS_STEEL)
            .define('d', net.neoforged.neoforge.common.Tags.Items.NUGGETS_GOLD)
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.DATA_CHIP_SUBSTRATE.get() as ItemLike), RecipeProvider.has(ModItems.DATA_CHIP_SUBSTRATE.get() as ItemLike)
            )
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.RARE_BLUEPRINT_DATA_CHIP.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.EPIC_BLUEPRINT_DATA_CHIP.get() as ItemLike)
            .pattern(" a ")
            .pattern("cbc")
            .pattern(" d ")
            .define('a', net.neoforged.neoforge.common.Tags.Items.GLASS_BLOCKS)
            .define('b', ModItems.DATA_CHIP_SUBSTRATE.get() as ItemLike)
            .define('c', ModTags.Items.INGOTS_CEMENTED_CARBIDE)
            .define('d', net.neoforged.neoforge.common.Tags.Items.NUGGETS_GOLD)
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.DATA_CHIP_SUBSTRATE.get() as ItemLike), RecipeProvider.has(ModItems.DATA_CHIP_SUBSTRATE.get() as ItemLike)
            )
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.EPIC_BLUEPRINT_DATA_CHIP.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.LEGENDARY_BLUEPRINT_DATA_CHIP.get() as ItemLike)
            .pattern(" a ")
            .pattern("cbc")
            .pattern(" d ")
            .define('a', net.neoforged.neoforge.common.Tags.Items.GLASS_BLOCKS)
            .define('b', ModItems.DATA_CHIP_SUBSTRATE.get() as ItemLike)
            .define('c', Items.NETHERITE_SCRAP as ItemLike)
            .define('d', net.neoforged.neoforge.common.Tags.Items.NUGGETS_GOLD)
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.DATA_CHIP_SUBSTRATE.get() as ItemLike), RecipeProvider.has(ModItems.DATA_CHIP_SUBSTRATE.get() as ItemLike)
            )
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.LEGENDARY_BLUEPRINT_DATA_CHIP.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.VIRTUAL_BLUEPRINT_DATA_CHIP.get() as ItemLike)
            .pattern("eae")
            .pattern("cbc")
            .pattern("fdf")
            .define('a', net.neoforged.neoforge.common.Tags.Items.GLASS_BLOCKS)
            .define('b', ModItems.DATA_CHIP_SUBSTRATE.get() as ItemLike)
            .define('c', ModTags.Items.INGOTS_CEMENTED_CARBIDE)
            .define('d', net.neoforged.neoforge.common.Tags.Items.NUGGETS_GOLD)
            .define('e', net.neoforged.neoforge.common.Tags.Items.GEMS_AMETHYST)
            .define('f', net.neoforged.neoforge.common.Tags.Items.GEMS_DIAMOND)
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.DATA_CHIP_SUBSTRATE.get() as ItemLike), RecipeProvider.has(ModItems.DATA_CHIP_SUBSTRATE.get() as ItemLike)
            )
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.VIRTUAL_BLUEPRINT_DATA_CHIP.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.BOOST_RESEARCH_MODULE.get() as ItemLike)
            .pattern("ada")
            .pattern("bcb")
            .pattern("ada")
            .define('a', ModTags.Items.INGOTS_CEMENTED_CARBIDE)
            .define('b', net.neoforged.neoforge.common.Tags.Items.INGOTS_GOLD)
            .define('c', ModItems.DATA_CHIP_SUBSTRATE.get() as ItemLike)
            .define('d', net.neoforged.neoforge.common.Tags.Items.GEMS_EMERALD)
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.DATA_CHIP_SUBSTRATE.get() as ItemLike), RecipeProvider.has(ModItems.DATA_CHIP_SUBSTRATE.get() as ItemLike)
            )
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.BOOST_RESEARCH_MODULE.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.EFFECTIVE_RESEARCH_MODULE.get() as ItemLike)
            .pattern("ada")
            .pattern("bcb")
            .pattern("ada")
            .define('a', ModTags.Items.INGOTS_CEMENTED_CARBIDE)
            .define('b', net.neoforged.neoforge.common.Tags.Items.INGOTS_GOLD)
            .define('c', ModItems.DATA_CHIP_SUBSTRATE.get() as ItemLike)
            .define('d', net.neoforged.neoforge.common.Tags.Items.STORAGE_BLOCKS_REDSTONE)
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.DATA_CHIP_SUBSTRATE.get() as ItemLike), RecipeProvider.has(ModItems.DATA_CHIP_SUBSTRATE.get() as ItemLike)
            )
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.EFFECTIVE_RESEARCH_MODULE.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.DIRECTIONAL_RESEARCH_MODULE.get() as ItemLike)
            .pattern("ada")
            .pattern("bcb")
            .pattern("ada")
            .define('a', ModTags.Items.INGOTS_CEMENTED_CARBIDE)
            .define('b', net.neoforged.neoforge.common.Tags.Items.INGOTS_GOLD)
            .define('c', ModItems.ANCIENT_CPU.get() as ItemLike)
            .define('d', net.neoforged.neoforge.common.Tags.Items.GEMS_DIAMOND)
            .unlockedBy(RecipeProvider.getHasName(ModItems.ANCIENT_CPU.get() as ItemLike), RecipeProvider.has(ModItems.ANCIENT_CPU.get() as ItemLike))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.DIRECTIONAL_RESEARCH_MODULE.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.ENLARGEMENT_RESEARCH_MODULE.get() as ItemLike)
            .pattern("ada")
            .pattern("bcb")
            .pattern("ada")
            .define('a', ModTags.Items.INGOTS_CEMENTED_CARBIDE)
            .define('b', net.neoforged.neoforge.common.Tags.Items.INGOTS_GOLD)
            .define('c', ModItems.ANCIENT_CPU.get() as ItemLike)
            .define('d', net.neoforged.neoforge.common.Tags.Items.STORAGE_BLOCKS_IRON)
            .unlockedBy(RecipeProvider.getHasName(ModItems.ANCIENT_CPU.get() as ItemLike), RecipeProvider.has(ModItems.ANCIENT_CPU.get() as ItemLike))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.ENLARGEMENT_RESEARCH_MODULE.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.AMMO_PERK_DATA_CHIP.get() as ItemLike)
            .pattern(" a ")
            .pattern("cbc")
            .pattern(" d ")
            .define('a', net.neoforged.neoforge.common.Tags.Items.GLASS_BLOCKS)
            .define('b', ModItems.DATA_CHIP_SUBSTRATE.get() as ItemLike)
            .define('c', this.INGOTS_LEAD)
            .define('d', net.neoforged.neoforge.common.Tags.Items.NUGGETS_GOLD)
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.DATA_CHIP_SUBSTRATE.get() as ItemLike), RecipeProvider.has(ModItems.DATA_CHIP_SUBSTRATE.get() as ItemLike)
            )
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.AMMO_PERK_DATA_CHIP.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.FUNCTIONAL_PERK_DATA_CHIP.get() as ItemLike)
            .pattern(" a ")
            .pattern("cbc")
            .pattern(" d ")
            .define('a', net.neoforged.neoforge.common.Tags.Items.GLASS_BLOCKS)
            .define('b', ModItems.DATA_CHIP_SUBSTRATE.get() as ItemLike)
            .define('c', this.INGOTS_SILVER)
            .define('d', net.neoforged.neoforge.common.Tags.Items.NUGGETS_GOLD)
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.DATA_CHIP_SUBSTRATE.get() as ItemLike), RecipeProvider.has(ModItems.DATA_CHIP_SUBSTRATE.get() as ItemLike)
            )
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.FUNCTIONAL_PERK_DATA_CHIP.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.DAMAGE_PERK_DATA_CHIP.get() as ItemLike)
            .pattern(" a ")
            .pattern("cbc")
            .pattern(" d ")
            .define('a', net.neoforged.neoforge.common.Tags.Items.GLASS_BLOCKS)
            .define('b', ModItems.DATA_CHIP_SUBSTRATE.get() as ItemLike)
            .define('c', this.INGOTS_TUNGSTEN)
            .define('d', net.neoforged.neoforge.common.Tags.Items.NUGGETS_GOLD)
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.DATA_CHIP_SUBSTRATE.get() as ItemLike), RecipeProvider.has(ModItems.DATA_CHIP_SUBSTRATE.get() as ItemLike)
            )
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.DAMAGE_PERK_DATA_CHIP.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.SKIN_SPRAY.get() as ItemLike)
            .pattern(" ab")
            .pattern("cdc")
            .pattern(" c ")
            .define('a', Items.IRON_NUGGET as ItemLike)
            .define('b', Items.TRIPWIRE_HOOK as ItemLike)
            .define('c', this.PLATES_STEEL)
            .define('d', net.neoforged.neoforge.common.Tags.Items.DYES)
            .unlockedBy(RecipeProvider.getHasName(Items.TRIPWIRE_HOOK as ItemLike), RecipeProvider.has(Items.TRIPWIRE_HOOK as ItemLike))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(ModItems.SKIN_SPRAY.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.GALENA.get() as ItemLike, 9)
            .requires(ModTags.commonItemTag("storage_blocks/raw_lead"))
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.RAW_GALENA_BLOCK.get() as ItemLike), RecipeProvider.has(ModTags.commonItemTag("storage_blocks/raw_lead"))
            )
            .save(writer, Mod.Companion.loc("${RecipeProvider.getItemName(ModItems.GALENA.get() as ItemLike)}_from_raw_block"))
            ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.SCHEELITE.get() as ItemLike, 9)
            .requires(ModTags.commonItemTag("storage_blocks/raw_tungsten"))
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.RAW_SCHEELITE_BLOCK.get() as ItemLike),
               RecipeProvider.has(ModTags.commonItemTag("storage_blocks/raw_tungsten"))
            )
            .save(writer, Mod.Companion.loc("${RecipeProvider.getItemName(ModItems.SCHEELITE.get() as ItemLike)}_from_raw_block"))
            ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.RAW_SILVER.get() as ItemLike, 9)
            .requires(ModTags.commonItemTag("storage_blocks/raw_silver"))
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.RAW_SILVER_BLOCK.get() as ItemLike), RecipeProvider.has(ModTags.commonItemTag("storage_blocks/raw_silver"))
            )
            .save(writer, Mod.Companion.loc("${RecipeProvider.getItemName(ModItems.RAW_SILVER.get() as ItemLike)}_from_raw_block"))
            val var22: VehicleAssemblingRecipeBuilder.Companion = VehicleAssemblingRecipeBuilder.Companion
         val var10001: Any = ModItems.VEHICLE_KEY.get()
         val var23: VehicleAssemblingRecipeBuilder = var22.item(var10001 as ItemLike, 1, VehicleAssemblingRecipe.Category.MISC).require(this.INGOTS_STEEL, 1)
         var var26: TagKey = net.neoforged.neoforge.common.Tags.Items.INGOTS_IRON
         val var24: VehicleAssemblingRecipeBuilder = var23.require(var26, 2)
         var26 = net.neoforged.neoforge.common.Tags.Items.INGOTS_COPPER
         val var25: VehicleAssemblingRecipeBuilder = var24.require(var26, 2)
         val var28: java.lang.String = RecipeProvider.getHasName(ModItems.STEEL_INGOT.get() as ItemLike)
         val var49: Criterion = RecipeProvider.has(this.INGOTS_STEEL)
         var25.unlockedBy(var28, var49).save(writer, Mod.Companion.loc("${RecipeProvider.getItemName(ModItems.VEHICLE_KEY.get() as ItemLike)}_assembling"))
         ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.VEHICLE_KEY.get() as ItemLike, 1)
            .requires(ModItems.VEHICLE_KEY.get() as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(ModItems.VEHICLE_KEY.get() as ItemLike), RecipeProvider.has(ModItems.VEHICLE_KEY.get() as ItemLike))
            .save(writer, Mod.Companion.loc("${RecipeProvider.getItemName(ModItems.VEHICLE_KEY.get() as ItemLike)}_reset"))
            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.TOWLINE.get() as ItemLike, 1)
            .pattern(" a ")
            .pattern("cbc")
            .pattern(" a ")
            .define('a', Items.CHAIN as ItemLike)
            .define('b', Items.LEAD as ItemLike)
            .define('c', this.INGOTS_STEEL)
            .unlockedBy(RecipeProvider.getHasName(Items.LEAD as ItemLike), RecipeProvider.has(Items.LEAD as ItemLike))
            .save(writer, Mod.Companion.loc(java.lang.String.valueOf(RecipeProvider.getItemName(ModItems.TOWLINE.get() as ItemLike))))
            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.TOW_BAR.get() as ItemLike, 1)
            .pattern("a")
            .pattern("b")
            .pattern("a")
            .define('a', Items.TRIPWIRE_HOOK as ItemLike)
            .define('b', this.INGOTS_STEEL)
            .unlockedBy(RecipeProvider.getHasName(Items.TRIPWIRE_HOOK as ItemLike), RecipeProvider.has(Items.TRIPWIRE_HOOK as ItemLike))
            .save(writer, Mod.Companion.loc(java.lang.String.valueOf(RecipeProvider.getItemName(ModItems.TOW_BAR.get() as ItemLike))))
            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.CATAPULT_SHUTTLE.get() as ItemLike, 1)
            .pattern("ba ")
            .pattern("bbb")
            .pattern("dcd")
            .define('a', Items.TRIPWIRE_HOOK as ItemLike)
            .define('b', this.INGOTS_STEEL)
            .define('c', Items.COPPER_INGOT as ItemLike)
            .define('d', Items.REDSTONE as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(Items.TRIPWIRE_HOOK as ItemLike), RecipeProvider.has(Items.TRIPWIRE_HOOK as ItemLike))
            .save(writer, Mod.Companion.loc(java.lang.String.valueOf(RecipeProvider.getItemName(ModItems.CATAPULT_SHUTTLE.get() as ItemLike))))
         }

      private fun buildSpecialRecipes(writer: RecipeOutput) {
         SpecialRecipeBuilder.special(Companion##Lambda_39_2377()).save(writer, "superbwarfare:potion_mortar_shell")
         SpecialRecipeBuilder.special(Companion##Lambda_40_2377()).save(writer, "superbwarfare:smoke_dye")
         SpecialRecipeBuilder.special(Companion##Lambda_41_2377()).save(writer, "superbwarfare:vehicle_reset")
      }

      private fun buildResearchRecipes(writer: RecipeOutput) {
         this.generateBlueprintResearchingRecipe(writer, Rarity.COMMON)
         this.generateBlueprintResearchingRecipe(writer, Rarity.RARE)
         this.generateBlueprintResearchingRecipe(writer, Rarity.EPIC)
         this.generateBlueprintResearchingRecipe(writer, ModRarities.LEGENDARY)
         this.generateBlueprintResearchingRecipe(writer, ModRarities.SUPERB)
         this.generateBlueprintResearchingRecipe(writer, ModRarities.VIRTUAL)

         for (`element$iv` in Perk.Type.getEntries() as java.lang.Iterable) {
            ModRecipeProvider.Companion.generatePerkResearchingRecipe(writer, `element$iv` as Perk.Type)
         }
      }

      public fun copyBlueprint(writer: RecipeOutput, result: ItemLike) {
         ShapedRecipeBuilder.shaped(RecipeCategory.MISC, result, 2)
            .pattern("ABA")
            .pattern("ACA")
            .pattern("AAA")
            .define('A', Items.LAPIS_LAZULI as ItemLike)
            .define('B', Items.PAPER as ItemLike)
            .define('C', result)
            .unlockedBy(RecipeProvider.getHasName(result), RecipeProvider.has(result))
            .save(writer, Mod.Companion.loc("${RecipeProvider.getItemName(result)}_copy"))
            val var10000: ResearchingRecipeBuilder.Companion = ResearchingRecipeBuilder.Companion
         var var10001: Item = result.asItem()
         val var3: ResearchingRecipeBuilder = var10000.item(var10001, 2, result)
         var10001 = Items.PAPER
         val var4: ResearchingRecipeBuilder = var3.base(var10001 as ItemLike)
         var10001 = Items.LAPIS_LAZULI
         val var5: ResearchingRecipeBuilder = var4.addition(var10001 as ItemLike).time(600)
         val var8: java.lang.String = RecipeProvider.getHasName(result)
         val var10002: Criterion = RecipeProvider.has(result)
         var5.unlockedBy(var8, var10002).save(writer, Mod.Companion.loc("${RecipeProvider.getItemName(result)}_copy_researching"))
      }

      public fun gunSmithing(
         writer: RecipeOutput,
         blueprint: ItemLike,
         rarity: com.atsuishio.superbwarfare.datagen.ModRecipeProvider.GunRarity,
         tagKey: TagKey<Item>,
         pResultItem: Item
      ) {
         val var10004: Ingredient = Ingredient.of(tagKey)
         this.gunSmithing(writer, blueprint, rarity, var10004, pResultItem)
      }

      public fun gunSmithing(
         writer: RecipeOutput,
         blueprint: ItemLike,
         rarity: com.atsuishio.superbwarfare.datagen.ModRecipeProvider.GunRarity,
         ingredient: ItemLike,
         pResultItem: Item
      ) {
         val var10004: Ingredient = Ingredient.of(arrayOf(ingredient))
         this.gunSmithing(writer, blueprint, rarity, var10004, pResultItem)
      }

      public fun gunSmithing(
         writer: RecipeOutput,
         blueprint: ItemLike,
         rarity: com.atsuishio.superbwarfare.datagen.ModRecipeProvider.GunRarity,
         ingredient: Ingredient,
         pResultItem: Item
      ) {
         var var9: ItemLike
         when (ModRecipeProvider.Companion.WhenMappings.$EnumSwitchMapping$0[rarity.ordinal()]) {
            1 -> {
               var9 = (ItemLike)ModItems.COMMON_MATERIAL_PACK.get()
               var9 = var9
            }
            2 -> {
               var9 = (ItemLike)ModItems.RARE_MATERIAL_PACK.get()
               var9 = var9
            }
            3 -> {
               var9 = (ItemLike)ModItems.EPIC_MATERIAL_PACK.get()
               var9 = var9
            }
            4 -> {
               var9 = (ItemLike)ModItems.LEGENDARY_MATERIAL_PACK.get()
               var9 = var9
            }
            5 -> {
               var9 = (ItemLike)ModItems.SUPERB_MATERIAL_PACK.get()
               var9 = var9
            }
            6 -> {
               var9 = (ItemLike)ModItems.VIRTUAL_MATERIAL_PACK.get()
               var9 = var9
            }
            else -> throw NoWhenBranchMatchedException()
         }

         SmithingTransformRecipeBuilder.smithing(
               Ingredient.of(arrayOf(blueprint)), Ingredient.of(arrayOf(var9)), ingredient, RecipeCategory.COMBAT, pResultItem
            )
            .unlocks(RecipeProvider.getHasName(blueprint), RecipeProvider.has(blueprint))
            .save(writer, Mod.Companion.loc("${RecipeProvider.getItemName(pResultItem as ItemLike)}_smithing"))
         }

      public fun perkLoc(perk: DeferredHolder<Perk, out Perk>): ResourceLocation {
         val var10000: Mod.Companion = Mod.Companion
         val var10001: Any = ModItems.PERK_ITEMS.get(perk)
         return var10000.loc("perk/${RecipeProvider.getItemName((var10001 as DeferredHolder).get() as ItemLike)}")
      }

      public fun getEntityTypeName(entityType: EntityType<*>): String {
         val var10000: java.lang.String = BuiltInRegistries.ENTITY_TYPE.getKey(entityType).getPath()
         return var10000
      }

      public fun generateMaterialRecipes(writer: RecipeOutput, material: Materials, ingredient: ItemLike) {
         var var10000: ShapedRecipeBuilder = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, material.barrel.get() as ItemLike)
            .pattern("AAA")
            .define('A', ingredient)
            .unlockedBy(RecipeProvider.getHasName(ingredient), RecipeProvider.has(ingredient))
            var var10002: Mod.Companion = Mod.Companion
         var var10003: java.lang.String = RecipeProvider.getItemName(material.barrel.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, material.action.get() as ItemLike)
            .pattern("AAA")
            .pattern("  A")
            .define('A', ingredient)
            .unlockedBy(RecipeProvider.getHasName(ingredient), RecipeProvider.has(ingredient))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(material.action.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, material.spring.get() as ItemLike)
            .pattern("A")
            .pattern("A")
            .pattern("A")
            .define('A', ingredient)
            .unlockedBy(RecipeProvider.getHasName(ingredient), RecipeProvider.has(ingredient))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(material.spring.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, material.trigger.get() as ItemLike)
            .pattern("BA")
            .pattern(" A")
            .define('A', ingredient)
            .define('B', Items.TRIPWIRE_HOOK as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(ingredient), RecipeProvider.has(ingredient))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(material.trigger.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
      }

      public fun generateMaterialRecipes(writer: RecipeOutput, material: Materials, tagKey: TagKey<Item>, name: Item) {
         var var10000: ShapedRecipeBuilder = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, material.barrel.get() as ItemLike)
            .pattern("AAA")
            .define('A', tagKey)
            .unlockedBy(RecipeProvider.getHasName(name as ItemLike), RecipeProvider.has(tagKey))
            var var10002: Mod.Companion = Mod.Companion
         var var10003: java.lang.String = RecipeProvider.getItemName(material.barrel.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, material.action.get() as ItemLike)
            .pattern("AAA")
            .pattern("  A")
            .define('A', tagKey)
            .unlockedBy(RecipeProvider.getHasName(name as ItemLike), RecipeProvider.has(tagKey))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(material.action.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, material.spring.get() as ItemLike)
            .pattern("A")
            .pattern("A")
            .pattern("A")
            .define('A', tagKey)
            .unlockedBy(RecipeProvider.getHasName(name as ItemLike), RecipeProvider.has(tagKey))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(material.spring.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
         var10000 = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, material.trigger.get() as ItemLike)
            .pattern("BA")
            .pattern(" A")
            .define('A', tagKey)
            .define('B', Items.TRIPWIRE_HOOK as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(name as ItemLike), RecipeProvider.has(tagKey))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(material.trigger.get() as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
      }

      public fun generateSmithingMaterialRecipe(writer: RecipeOutput, material: Materials, result: Materials, template: Item, ingredient: Item) {
         var var18: SmithingTransformRecipeBuilder = SmithingTransformRecipeBuilder.smithing(
               Ingredient.of(arrayOf(template)),
               Ingredient.of(arrayOf(material.barrel.get())),
               Ingredient.of(arrayOf(ingredient)),
               RecipeCategory.MISC,
               result.barrel.get() as Item
            )
            .unlocks(RecipeProvider.getHasName(template as ItemLike), RecipeProvider.has(template as ItemLike))
            .unlocks(RecipeProvider.getHasName(material.barrel.get() as ItemLike), RecipeProvider.has(material.barrel.get() as ItemLike))
            var var10002: Mod.Companion = Mod.Companion
         var var10003: java.lang.String = RecipeProvider.getItemName(result.barrel.get() as ItemLike)
         var18.save(writer, var10002.loc(var10003))
         var18 = SmithingTransformRecipeBuilder.smithing(
               Ingredient.of(arrayOf(template)),
               Ingredient.of(arrayOf(material.action.get())),
               Ingredient.of(arrayOf(ingredient)),
               RecipeCategory.MISC,
               result.action.get() as Item
            )
            .unlocks(RecipeProvider.getHasName(template as ItemLike), RecipeProvider.has(template as ItemLike))
            .unlocks(RecipeProvider.getHasName(material.action.get() as ItemLike), RecipeProvider.has(material.action.get() as ItemLike))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(result.action.get() as ItemLike)
         var18.save(writer, var10002.loc(var10003))
         var18 = SmithingTransformRecipeBuilder.smithing(
               Ingredient.of(arrayOf(template)),
               Ingredient.of(arrayOf(material.spring.get())),
               Ingredient.of(arrayOf(ingredient)),
               RecipeCategory.MISC,
               result.spring.get() as Item
            )
            .unlocks(RecipeProvider.getHasName(template as ItemLike), RecipeProvider.has(template as ItemLike))
            .unlocks(RecipeProvider.getHasName(material.spring.get() as ItemLike), RecipeProvider.has(material.spring.get() as ItemLike))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(result.spring.get() as ItemLike)
         var18.save(writer, var10002.loc(var10003))
         var18 = SmithingTransformRecipeBuilder.smithing(
               Ingredient.of(arrayOf(template)),
               Ingredient.of(arrayOf(material.trigger.get())),
               Ingredient.of(arrayOf(ingredient)),
               RecipeCategory.MISC,
               result.trigger.get() as Item
            )
            .unlocks(RecipeProvider.getHasName(template as ItemLike), RecipeProvider.has(template as ItemLike))
            .unlocks(RecipeProvider.getHasName(material.trigger.get() as ItemLike), RecipeProvider.has(material.trigger.get() as ItemLike))
            var10002 = Mod.Companion
         var10003 = RecipeProvider.getItemName(result.trigger.get() as ItemLike)
         var18.save(writer, var10002.loc(var10003))
      }

      public fun generateMaterialPackRecipe(writer: RecipeOutput, material: Materials, pack: Item) {
         val var10000: ShapelessRecipeBuilder = ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, pack as ItemLike)
            .requires(material.barrel.get() as ItemLike)
            .requires(material.action.get() as ItemLike)
            .requires(material.spring.get() as ItemLike)
            .requires(material.trigger.get() as ItemLike)
            .unlockedBy(RecipeProvider.getHasName(material.barrel.get() as ItemLike), RecipeProvider.has(material.barrel.get() as ItemLike))
            .unlockedBy(RecipeProvider.getHasName(material.action.get() as ItemLike), RecipeProvider.has(material.action.get() as ItemLike))
            .unlockedBy(RecipeProvider.getHasName(material.spring.get() as ItemLike), RecipeProvider.has(material.spring.get() as ItemLike))
            .unlockedBy(RecipeProvider.getHasName(material.trigger.get() as ItemLike), RecipeProvider.has(material.trigger.get() as ItemLike))
            val var10002: Mod.Companion = Mod.Companion
         val var10003: java.lang.String = RecipeProvider.getItemName(pack as ItemLike)
         var10000.save(writer, var10002.loc(var10003))
      }

      public fun getPotionIngredient(potion: Holder<Potion>): Ingredient {
         val var10000: Ingredient = DataComponentIngredient.of(
            false, DataComponentMap.builder().set(DataComponents.POTION_CONTENTS, PotionContents(potion)).build(), arrayOf(Items.POTION)
         )
         return var10000
      }

      public fun generateBlueprintResearchingRecipe(writer: RecipeOutput, rarity: Rarity) {
         val var8: Int = ModRecipeProvider.Companion.WhenMappings.$EnumSwitchMapping$1[rarity.ordinal()]
         val var9: TagKey
         val var10: TagKey
         val var11: Item
         val var12: Short
         if (var8 == 1) {
            var9 = ModTags.Items.RARE_BLUEPRINT
            var10 = ModTags.Items.ENLARGED_RARE_BLUEPRINT
            val var10000: Any = ModItems.RARE_BLUEPRINT_DATA_CHIP.get()
            var11 = var10000 as Item
            var12 = 600
         } else if (var8 == 2) {
            var9 = ModTags.Items.EPIC_BLUEPRINT
            var10 = ModTags.Items.ENLARGED_EPIC_BLUEPRINT
            val var13: Any = ModItems.EPIC_BLUEPRINT_DATA_CHIP.get()
            var11 = var13 as Item
            var12 = 1500
         } else if (rarity === ModRarities.LEGENDARY) {
            var9 = ModTags.Items.LEGENDARY_BLUEPRINT
            var10 = ModTags.Items.ENLARGED_LEGENDARY_BLUEPRINT
            val var14: Any = ModItems.LEGENDARY_BLUEPRINT_DATA_CHIP.get()
            var11 = var14 as Item
            var12 = 3000
         } else if (rarity === ModRarities.SUPERB) {
            var9 = ModTags.Items.SUPERB_BLUEPRINT
            var10 = null
            val var15: Any = ModItems.SUPERB_BLUEPRINT_DATA_CHIP.get()
            var11 = var15 as Item
            var12 = 6000
         } else if (rarity === ModRarities.VIRTUAL) {
            var9 = ModTags.Items.VIRTUAL_BLUEPRINT
            var10 = null
            val var16: Any = ModItems.VIRTUAL_BLUEPRINT_DATA_CHIP.get()
            var11 = var16 as Item
            var12 = 2400
         } else {
            var9 = ModTags.Items.COMMON_BLUEPRINT
            var10 = ModTags.Items.ENLARGED_COMMON_BLUEPRINT
            val var17: Any = ModItems.COMMON_BLUEPRINT_DATA_CHIP.get()
            var11 = var17 as Item
            var12 = 300
         }

         var var18: ResearchingRecipeBuilder = ResearchingRecipeBuilder.Companion.tag$default(
            ResearchingRecipeBuilder.Companion, var9, 0, var11 as ItemLike, 2, null
         )
         var var10001: ItemLike = Items.PAPER
         var18 = var18.base(var10001)
         var10001 = Items.LAPIS_LAZULI
         var18 = var18.addition(var10001 as ItemLike).time(var12)
         val var45: java.lang.String = RecipeProvider.getHasName(var11 as ItemLike)
         var var10002: Criterion = RecipeProvider.has(var11 as ItemLike)
         var18.unlockedBy(var45, var10002).save(writer, Mod.Companion.loc("${RecipeProvider.getItemName(var11 as ItemLike)}_researching"))
         var18 = ResearchingRecipeBuilder.Companion.tag(var9, 2, var11 as ItemLike)
         var10001 = Items.PAPER
         var18 = var18.base(var10001 as ItemLike)
         var10001 = Items.LAPIS_LAZULI
         var18 = var18.addition(var10001 as ItemLike)
         var10001 = (ItemLike)ModItems.BOOST_RESEARCH_MODULE.get()
         var18 = var18.special(var10001).time(var12).color(1)
         val var49: java.lang.String = RecipeProvider.getHasName(var11 as ItemLike)
         var10002 = RecipeProvider.has(var11 as ItemLike)
         var18.unlockedBy(var49, var10002)
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.BOOST_RESEARCH_MODULE.get() as ItemLike),
               RecipeProvider.has(ModItems.BOOST_RESEARCH_MODULE.get() as ItemLike)
            )
            .save(writer, Mod.Companion.loc("${RecipeProvider.getItemName(var11 as ItemLike)}_researching_boost"))
            var18 = ResearchingRecipeBuilder.Companion.tag$default(ResearchingRecipeBuilder.Companion, var9, 0, var11 as ItemLike, 2, null)
         val var50: Item = Items.PAPER
         var18 = var18.base(var50 as ItemLike)
         val var51: Item = Items.LAPIS_LAZULI
         var18 = var18.addition(var51 as ItemLike)
         var10001 = (ItemLike)ModItems.DIRECTIONAL_RESEARCH_MODULE.get()
         var18 = var18.special(var10001).time(var12).color(2).selectable()
         val var53: java.lang.String = RecipeProvider.getHasName(var11 as ItemLike)
         var10002 = RecipeProvider.has(var11 as ItemLike)
         var18.unlockedBy(var53, var10002)
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.DIRECTIONAL_RESEARCH_MODULE.get() as ItemLike),
               RecipeProvider.has(ModItems.DIRECTIONAL_RESEARCH_MODULE.get() as ItemLike)
            )
            .save(writer, Mod.Companion.loc("${RecipeProvider.getItemName(var11 as ItemLike)}_researching_directional"))
            var18 = ResearchingRecipeBuilder.Companion.tag$default(ResearchingRecipeBuilder.Companion, var9, 0, var11 as ItemLike, 2, null)
         val var54: Item = Items.PAPER
         var18 = var18.base(var54 as ItemLike)
         val var55: Item = Items.LAPIS_LAZULI
         var18 = var18.addition(var55 as ItemLike)
         var10001 = (ItemLike)ModItems.EFFECTIVE_RESEARCH_MODULE.get()
         var18 = var18.special(var10001).time(var12 / 5).color(3)
         val var57: java.lang.String = RecipeProvider.getHasName(var11 as ItemLike)
         var10002 = RecipeProvider.has(var11 as ItemLike)
         var18.unlockedBy(var57, var10002)
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.EFFECTIVE_RESEARCH_MODULE.get() as ItemLike),
               RecipeProvider.has(ModItems.EFFECTIVE_RESEARCH_MODULE.get() as ItemLike)
            )
            .save(writer, Mod.Companion.loc("${RecipeProvider.getItemName(var11 as ItemLike)}_researching_effective"))
            if (var10 != null) {
            var18 = ResearchingRecipeBuilder.Companion.tag$default(ResearchingRecipeBuilder.Companion, var10, 0, var11 as ItemLike, 2, null)
            val var58: Item = Items.PAPER
            var18 = var18.base(var58 as ItemLike)
            val var59: Item = Items.LAPIS_LAZULI
            var18 = var18.addition(var59 as ItemLike)
            var10001 = (ItemLike)ModItems.ENLARGEMENT_RESEARCH_MODULE.get()
            var18 = var18.special(var10001).time(var12 * 2).color(4)
            val var61: java.lang.String = RecipeProvider.getHasName(var11 as ItemLike)
            var10002 = RecipeProvider.has(var11 as ItemLike)
            var18.unlockedBy(var61, var10002)
               .unlockedBy(
                  RecipeProvider.getHasName(ModItems.ENLARGEMENT_RESEARCH_MODULE.get() as ItemLike),
                  RecipeProvider.has(ModItems.ENLARGEMENT_RESEARCH_MODULE.get() as ItemLike)
               )
               .save(writer, Mod.Companion.loc("${RecipeProvider.getItemName(var11 as ItemLike)}_researching_enlargement"))
            }

         var18 = ResearchingRecipeBuilder.Companion.item$default(ResearchingRecipeBuilder.Companion, var11, 0, var9, 2, null)
         var10001 = (ItemLike)ModItems.DATA_CHIP_SUBSTRATE.get()
         var18 = var18.base(var10001)
         val var63: Item = Items.AMETHYST_SHARD
         var18 = var18.addition(var63 as ItemLike).time(200)
         val var64: java.lang.String = "has_${var9.location().getPath()}"
         var10002 = RecipeProvider.has(var9)
         var18.unlockedBy(var64, var10002).save(writer, Mod.Companion.loc("${RecipeProvider.getItemName(var11 as ItemLike)}_from_blueprint"))
         var18 = ResearchingRecipeBuilder.Companion.item(var11, 2, var9)
         var10001 = (ItemLike)ModItems.DATA_CHIP_SUBSTRATE.get()
         var18 = var18.base(var10001)
         val var66: Item = Items.AMETHYST_SHARD
         var18 = var18.addition(var66 as ItemLike).time(200)
         var10001 = (ItemLike)ModItems.BOOST_RESEARCH_MODULE.get()
         var18 = var18.special(var10001).color(1)
         val var68: java.lang.String = "has_${var9.location().getPath()}"
         var10002 = RecipeProvider.has(var9)
         var18.unlockedBy(var68, var10002)
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.BOOST_RESEARCH_MODULE.get() as ItemLike),
               RecipeProvider.has(ModItems.BOOST_RESEARCH_MODULE.get() as ItemLike)
            )
            .save(writer, Mod.Companion.loc("${RecipeProvider.getItemName(var11 as ItemLike)}_from_blueprint_boost"))
         }

      public fun generatePerkResearchingRecipe(writer: RecipeOutput, type: Type) {
         var var5: Item
var var6: TagKey
         when (ModRecipeProvider.Companion.WhenMappings.$EnumSwitchMapping$2[type.ordinal()]) {
            1 -> {
               val var8: Any = ModItems.AMMO_PERK_DATA_CHIP.get()
               var5 = var8 as Item
               var6 = ModTags.Items.RESEARCHABLE_AMMO_PERK
            }
            2 -> {
               val var7: Any = ModItems.FUNCTIONAL_PERK_DATA_CHIP.get()
               var5 = var7 as Item
               var6 = ModTags.Items.RESEARCHABLE_FUNCTIONAL_PERK
            }
            3 -> {
               val var10000: Any = ModItems.DAMAGE_PERK_DATA_CHIP.get()
               var5 = var10000 as Item
               var6 = ModTags.Items.RESEARCHABLE_DAMAGE_PERK
            }
            else -> throw NoWhenBranchMatchedException()
         }

         var var9: ResearchingRecipeBuilder = ResearchingRecipeBuilder.Companion.tag(var6, 1, var5 as ItemLike)
         val var10001: Any = ModItems.EMPTY_PERK.get()
         var9 = var9.base(var10001 as ItemLike).time(600)
         val var27: java.lang.String = RecipeProvider.getHasName(var5 as ItemLike)
         var var10002: Criterion = RecipeProvider.has(var5 as ItemLike)
         var9.unlockedBy(var27, var10002).save(writer, Mod.Companion.loc("${RecipeProvider.getItemName(var5 as ItemLike)}_researching"))
         var9 = ResearchingRecipeBuilder.Companion.tag(var6, 2, var5 as ItemLike)
         var var28: Any = ModItems.EMPTY_PERK.get()
         var9 = var9.base(var28 as ItemLike)
         var28 = ModItems.BOOST_RESEARCH_MODULE.get()
         var9 = var9.special(var28 as ItemLike).time(600).color(1)
         val var30: java.lang.String = RecipeProvider.getHasName(var5 as ItemLike)
         var10002 = RecipeProvider.has(var5 as ItemLike)
         var9.unlockedBy(var30, var10002)
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.BOOST_RESEARCH_MODULE.get() as ItemLike),
               RecipeProvider.has(ModItems.BOOST_RESEARCH_MODULE.get() as ItemLike)
            )
            .save(writer, Mod.Companion.loc("${RecipeProvider.getItemName(var5 as ItemLike)}_researching_boost"))
            var9 = ResearchingRecipeBuilder.Companion.tag(var6, 1, var5 as ItemLike)
         var var31: Any = ModItems.EMPTY_PERK.get()
         var9 = var9.base(var31 as ItemLike)
         var31 = ModItems.DIRECTIONAL_RESEARCH_MODULE.get()
         var9 = var9.special(var31 as ItemLike).time(600).color(2).selectable()
         val var33: java.lang.String = RecipeProvider.getHasName(var5 as ItemLike)
         var10002 = RecipeProvider.has(var5 as ItemLike)
         var9.unlockedBy(var33, var10002)
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.DIRECTIONAL_RESEARCH_MODULE.get() as ItemLike),
               RecipeProvider.has(ModItems.DIRECTIONAL_RESEARCH_MODULE.get() as ItemLike)
            )
            .save(writer, Mod.Companion.loc("${RecipeProvider.getItemName(var5 as ItemLike)}_researching_directional"))
            var9 = ResearchingRecipeBuilder.Companion.tag(var6, 1, var5 as ItemLike)
         var var34: Any = ModItems.EMPTY_PERK.get()
         var9 = var9.base(var34 as ItemLike)
         var34 = ModItems.EFFECTIVE_RESEARCH_MODULE.get()
         var9 = var9.special(var34 as ItemLike).time(120).color(3)
         val var36: java.lang.String = RecipeProvider.getHasName(var5 as ItemLike)
         var10002 = RecipeProvider.has(var5 as ItemLike)
         var9.unlockedBy(var36, var10002)
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.EFFECTIVE_RESEARCH_MODULE.get() as ItemLike),
               RecipeProvider.has(ModItems.EFFECTIVE_RESEARCH_MODULE.get() as ItemLike)
            )
            .save(writer, Mod.Companion.loc("${RecipeProvider.getItemName(var5 as ItemLike)}_researching_effective"))
            var9 = ResearchingRecipeBuilder.Companion.item(var5, 1, var6)
         var var37: ItemLike = (ItemLike)ModItems.DATA_CHIP_SUBSTRATE.get()
         var9 = var9.base(var37)
         var37 = Items.AMETHYST_SHARD
         var9 = var9.addition(var37).time(200)
         val var39: java.lang.String = "has_${var6.location().getPath()}"
         var10002 = RecipeProvider.has(var6)
         var9.unlockedBy(var39, var10002).save(writer, Mod.Companion.loc("${RecipeProvider.getItemName(var5 as ItemLike)}_from_blueprint"))
         var9 = ResearchingRecipeBuilder.Companion.item(var5, 2, var6)
         var37 = (ItemLike)ModItems.DATA_CHIP_SUBSTRATE.get()
         var9 = var9.base(var37)
         val var41: Item = Items.AMETHYST_SHARD
         var9 = var9.addition(var41 as ItemLike).time(200)
         var37 = (ItemLike)ModItems.BOOST_RESEARCH_MODULE.get()
         var9 = var9.special(var37).color(1)
         val var43: java.lang.String = "has_${var6.location().getPath()}"
         var10002 = RecipeProvider.has(var6)
         var9.unlockedBy(var43, var10002)
            .unlockedBy(
               RecipeProvider.getHasName(ModItems.BOOST_RESEARCH_MODULE.get() as ItemLike),
               RecipeProvider.has(ModItems.BOOST_RESEARCH_MODULE.get() as ItemLike)
            )
            .save(writer, Mod.Companion.loc("${RecipeProvider.getItemName(var5 as ItemLike)}_from_blueprint_boost"))
         }
   }

   public enum class GunRarity {
      COMMON,
      RARE,
      EPIC,
      LEGENDARY,
      SUPERB,
      VIRTUAL;

      @JvmStatic
      fun getEntries(): EnumEntries<ModRecipeProvider.GunRarity> {
         $ENTRIES
      }
   }
}
