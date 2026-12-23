package top.cnpcplus.smithing;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import top.cnpcplus.craftingview.CarpentrySerializer;

public class SmithingSerializers {
   public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, "cnpcplus");
   public static final DeferredHolder<RecipeSerializer<?>, CustomSmithingRecipe.Serializer> SMITHING_TRANSFORM = SERIALIZERS.register(
      "smithing_transform", CustomSmithingRecipe.Serializer::new
   );
   public static final DeferredHolder<RecipeSerializer<?>, CarpentrySerializer> CARPENTRY = SERIALIZERS.register("carpentry", CarpentrySerializer::new);

   public static void register(IEventBus modBus) {
      SERIALIZERS.register(modBus);
   }
}
