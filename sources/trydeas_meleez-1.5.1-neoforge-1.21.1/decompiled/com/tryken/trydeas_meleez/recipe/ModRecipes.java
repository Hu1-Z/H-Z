package com.tryken.trydeas_meleez.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.tryken.trydeas_meleez.util.WeaponStats;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModRecipes {
   public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, "trydeas_meleez");
   public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<RefinedChromiteRecipe>> REFINED_CHROMITE_SERIALIZER = SERIALIZERS.register(
      "refined_chromite_crafting", () -> new RefinedChromiteRecipe.Serializer()
   );
   public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<SpikeBaseballBatRecipe>> SPIKE_BASEBALL_BAT_SERIALIZER = SERIALIZERS.register(
      "spike_baseball_bat_crafting",
      () -> new RecipeSerializer<SpikeBaseballBatRecipe>() {
         private final MapCodec<SpikeBaseballBatRecipe> CODEC = RecordCodecBuilder.mapCodec(
            inst -> inst.group(CraftingBookCategory.CODEC.fieldOf("category").forGetter(CustomRecipe::category)).apply(inst, SpikeBaseballBatRecipe::new)
         );
         private final StreamCodec<RegistryFriendlyByteBuf, SpikeBaseballBatRecipe> STREAM_CODEC;

         {
            this.STREAM_CODEC = StreamCodec.composite(CraftingBookCategory.STREAM_CODEC, CustomRecipe::category, SpikeBaseballBatRecipe::new);
         }

         public MapCodec<SpikeBaseballBatRecipe> codec() {
            return this.CODEC;
         }

         public StreamCodec<RegistryFriendlyByteBuf, SpikeBaseballBatRecipe> streamCodec() {
            return this.STREAM_CODEC;
         }
      }
   );
   public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<DurabilityShapedRecipe>> DURABILITY_SHAPED_SERIALIZER = SERIALIZERS.register(
      "durability_shaped", DurabilityShapedRecipe.Serializer::new
   );
   public static GuiRecipeLoader GUI_RECIPE_LOADER;

   public static void register(IEventBus eventBus) {
      SERIALIZERS.register(eventBus);
      NeoForge.EVENT_BUS.register(ModRecipes.class);
   }

   @SubscribeEvent
   public static void onAddReloadListeners(AddReloadListenerEvent event) {
      GUI_RECIPE_LOADER = new GuiRecipeLoader();
      event.addListener(GUI_RECIPE_LOADER);
      event.addListener(new WeaponStats());
   }
}
