package snownee.kiwi.customization.item.loader;

import com.google.gson.JsonObject;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;
import snownee.kiwi.util.resource.OneTimeLoader;

public final class SimpleItemTemplate extends KItemTemplate {
   private final String clazz;
   private Function<Properties, Item> constructor;

   public SimpleItemTemplate(Optional<ItemDefinitionProperties> properties, String clazz) {
      super(properties);
      this.clazz = clazz;
   }

   public static MapCodec<SimpleItemTemplate> directCodec() {
      return RecordCodecBuilder.mapCodec(
         instance -> instance.group(
               ItemDefinitionProperties.mapCodecField().forGetter(KItemTemplate::properties),
               Codec.STRING.optionalFieldOf("class", "").forGetter(SimpleItemTemplate::clazz)
            )
            .apply(instance, SimpleItemTemplate::new)
      );
   }

   @Override
   public KItemTemplate.Type<?> type() {
      return KItemTemplates.SIMPLE.getOrCreate();
   }

   @Override
   public void resolve(ResourceLocation key, OneTimeLoader.Context context) {
      if (this.clazz.isEmpty()) {
         this.constructor = ItemCodecs.SIMPLE_ITEM_FACTORY;
      } else {
         try {
            Class<?> clazz = Class.forName(this.clazz);
            this.constructor = $ -> {
               try {
                  return (Item)clazz.getConstructor(Properties.class).newInstance($);
               } catch (Throwable ex) {
                  throw new RuntimeException(ex);
               }
            };
         } catch (Throwable e) {
            throw new IllegalStateException(e);
         }
      }
   }

   @Override
   public Item createItem(ResourceLocation id, Properties settings, JsonObject input) {
      return this.constructor.apply(settings);
   }

   public String clazz() {
      return this.clazz;
   }

   @Override
   public String toString() {
      return "SimpleItemTemplate[properties=" + this.properties + ", clazz=" + this.clazz + ", constructor=" + this.constructor + "]";
   }
}
