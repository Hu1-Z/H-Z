package net.mehvahdjukaar.supplementaries.common.items.crafting;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;

public class RecipeSpecialDisplayOutput<T extends Recipe<?>> {
   private final RecipeManager manager = Minecraft.getInstance().level.getRecipeManager();
   private final Consumer<List<RecipeHolder<T>>> consumer;

   private RecipeSpecialDisplayOutput(Consumer<List<RecipeHolder<T>>> consumer) {
      this.consumer = consumer;
   }

   public static <A extends Recipe<?>> RecipeSpecialDisplayOutput<A> of(Consumer<List<RecipeHolder<A>>> consumer) {
      return new RecipeSpecialDisplayOutput<>(consumer);
   }

   public boolean add(String originalJson, Supplier<List<RecipeHolder<? extends T>>> recipes) {
      ResourceLocation id = originalJson.contains(":") ? ResourceLocation.tryParse(originalJson) : Supplementaries.res(originalJson);
      if (this.manager.byKey(id).isEmpty()) {
         return false;
      }

      this.consumer.accept((List<RecipeHolder<T>>)recipes.get());
      return true;
   }
}
