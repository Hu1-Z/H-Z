package snownee.kiwi.customization.item.loader;

import com.google.gson.JsonObject;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;
import snownee.kiwi.customization.CustomizationRegistries;
import snownee.kiwi.util.resource.OneTimeLoader;

public abstract class KItemTemplate {
   protected final Optional<ItemDefinitionProperties> properties;

   public static Codec<KItemTemplate> codec() {
      return CustomizationRegistries.ITEM_TEMPLATE.byNameCodec().dispatch("type", KItemTemplate::type, type -> (MapCodec)type.codec().get());
   }

   protected KItemTemplate(Optional<ItemDefinitionProperties> properties) {
      this.properties = properties;
   }

   public abstract KItemTemplate.Type<?> type();

   public abstract void resolve(ResourceLocation var1, OneTimeLoader.Context var2);

   abstract Item createItem(ResourceLocation var1, Properties var2, JsonObject var3);

   public final Optional<ItemDefinitionProperties> properties() {
      return this.properties;
   }

   public record Type<T extends KItemTemplate>(Supplier<MapCodec<T>> codec) {
   }
}
