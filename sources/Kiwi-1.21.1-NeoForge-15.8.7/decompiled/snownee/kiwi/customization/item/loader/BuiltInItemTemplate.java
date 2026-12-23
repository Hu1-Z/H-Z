package snownee.kiwi.customization.item.loader;

import com.google.gson.JsonObject;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.DataResult.Error;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;
import org.jetbrains.annotations.Nullable;
import snownee.kiwi.util.resource.OneTimeLoader;

public final class BuiltInItemTemplate extends KItemTemplate {
   public static final ThreadLocal<Properties> PROPERTIES_INJECTOR = new ThreadLocal<>();
   private final Optional<ResourceLocation> key;
   @Nullable
   private MapCodec<Item> codec;

   public BuiltInItemTemplate(Optional<ItemDefinitionProperties> properties, Optional<ResourceLocation> key) {
      super(properties);
      this.key = key;
   }

   public static MapCodec<BuiltInItemTemplate> directCodec() {
      return RecordCodecBuilder.mapCodec(
         instance -> instance.group(
               ItemDefinitionProperties.mapCodecField().forGetter(KItemTemplate::properties),
               ResourceLocation.CODEC.optionalFieldOf("codec").forGetter(BuiltInItemTemplate::key)
            )
            .apply(instance, BuiltInItemTemplate::new)
      );
   }

   @Override
   public KItemTemplate.Type<?> type() {
      return KItemTemplates.BUILT_IN.getOrCreate();
   }

   @Override
   public void resolve(ResourceLocation key, OneTimeLoader.Context context) {
      this.codec = ItemCodecs.get(this.key.orElse(key));
   }

   @Override
   public Item createItem(ResourceLocation id, Properties properties, JsonObject json) {
      if (!json.has("properties")) {
         json.add("properties", new JsonObject());
      }

      PROPERTIES_INJECTOR.set(properties);
      DataResult<Item> result = Objects.requireNonNull(this.codec).decode(JsonOps.INSTANCE, (MapLike)JsonOps.INSTANCE.getMap(json).result().orElseThrow());
      if (result.error().isPresent()) {
         throw new IllegalStateException(((Error)result.error().get()).message());
      } else {
         return (Item)result.result().orElseThrow();
      }
   }

   public Optional<ResourceLocation> key() {
      return this.key;
   }

   @Override
   public String toString() {
      return "BuiltInItemTemplate[properties=" + this.properties + ", key=" + this.key + ", codec=" + this.codec + "]";
   }
}
