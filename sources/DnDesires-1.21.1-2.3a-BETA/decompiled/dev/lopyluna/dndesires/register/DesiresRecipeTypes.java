package dev.lopyluna.dndesires.register;

import com.mojang.serialization.Codec;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe.Factory;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe.Serializer;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;
import dev.lopyluna.dndesires.DnDesires;
import dev.lopyluna.dndesires.content.recipes.DragonBreathingRecipe;
import dev.lopyluna.dndesires.content.recipes.FreezingRecipe;
import dev.lopyluna.dndesires.content.recipes.HydraulicRecipe;
import dev.lopyluna.dndesires.content.recipes.SandingRecipe;
import dev.lopyluna.dndesires.content.recipes.SeethingRecipe;
import java.util.Optional;
import java.util.function.Supplier;
import net.createmod.catnip.lang.Lang;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus.Internal;

public enum DesiresRecipeTypes implements IRecipeTypeInfo, StringRepresentable {
   HYDRAULIC_COMPACTING(HydraulicRecipe::new),
   DRAGON_BREATHING(DragonBreathingRecipe::new),
   SANDING(SandingRecipe::new),
   FREEZING(FreezingRecipe::new),
   SEETHING(SeethingRecipe::new);

   public final ResourceLocation id;
   public final Supplier<RecipeSerializer<?>> serializerSupplier;
   private final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<?>> serializerObject;
   @Nullable
   private final DeferredHolder<RecipeType<?>, RecipeType<?>> typeObject;
   private final Supplier<RecipeType<?>> type;
   public static final Codec<DesiresRecipeTypes> CODEC = StringRepresentable.fromEnum(DesiresRecipeTypes::values);

   DesiresRecipeTypes(Supplier<RecipeSerializer<?>> serializerSupplier, Supplier<RecipeType<?>> typeSupplier, boolean registerType) {
      String name = Lang.asId(this.name());
      this.id = DnDesires.loc(name);
      this.serializerSupplier = serializerSupplier;
      this.serializerObject = DesiresRecipeTypes.Registers.SERIALIZER_REGISTER.register(name, serializerSupplier);
      if (registerType) {
         this.typeObject = DesiresRecipeTypes.Registers.TYPE_REGISTER.register(name, typeSupplier);
         this.type = this.typeObject;
      } else {
         this.typeObject = null;
         this.type = typeSupplier;
      }
   }

   DesiresRecipeTypes(Supplier<RecipeSerializer<?>> serializerSupplier) {
      String name = Lang.asId(this.name());
      this.id = DnDesires.loc(name);
      this.serializerSupplier = serializerSupplier;
      this.serializerObject = DesiresRecipeTypes.Registers.SERIALIZER_REGISTER.register(name, serializerSupplier);
      this.typeObject = DesiresRecipeTypes.Registers.TYPE_REGISTER.register(name, () -> RecipeType.simple(this.id));
      this.type = this.typeObject;
   }

   DesiresRecipeTypes(Factory<?> processingFactory) {
      this(() -> new Serializer(processingFactory));
   }

   @Internal
   public static void register(IEventBus modEventBus) {
      ShapedRecipePattern.setCraftingSize(9, 9);
      DesiresRecipeTypes.Registers.SERIALIZER_REGISTER.register(modEventBus);
      DesiresRecipeTypes.Registers.TYPE_REGISTER.register(modEventBus);
   }

   public ResourceLocation getId() {
      return this.id;
   }

   public <T extends RecipeSerializer<?>> T getSerializer() {
      return (T)this.serializerObject.get();
   }

   public <I extends RecipeInput, R extends Recipe<I>> RecipeType<R> getType() {
      return (RecipeType<R>)this.type.get();
   }

   public <I extends RecipeInput, R extends Recipe<I>> Optional<RecipeHolder<R>> find(I inv, Level level) {
      return level.getRecipeManager().getRecipeFor(this.getType(), inv, level);
   }

   @NotNull
   public String getSerializedName() {
      return this.id.toString();
   }

   private static class Registers {
      private static final DeferredRegister<RecipeSerializer<?>> SERIALIZER_REGISTER = DeferredRegister.create(BuiltInRegistries.RECIPE_SERIALIZER, "dndesires");
      private static final DeferredRegister<RecipeType<?>> TYPE_REGISTER = DeferredRegister.create(Registries.RECIPE_TYPE, "dndesires");
   }
}
