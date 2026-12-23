package snownee.kiwi.customization.block.loader;

import com.google.gson.JsonObject;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import snownee.kiwi.customization.block.BlockFundamentals;
import snownee.kiwi.util.resource.OneTimeLoader;

public final class SimpleBlockTemplate extends KBlockTemplate {
   private final String clazz;
   private Function<Properties, Block> constructor;

   public SimpleBlockTemplate(Optional<BlockDefinitionProperties> properties, String clazz) {
      super(properties);
      this.clazz = clazz;
   }

   public static MapCodec<SimpleBlockTemplate> directCodec(BlockFundamentals.CodecCreationContext context) {
      return RecordCodecBuilder.mapCodec(
         instance -> instance.group(
               BlockDefinitionProperties.mapCodecField(context).forGetter(KBlockTemplate::properties),
               Codec.STRING.optionalFieldOf("class", "").forGetter(SimpleBlockTemplate::clazz)
            )
            .apply(instance, SimpleBlockTemplate::new)
      );
   }

   @Override
   public KBlockTemplate.Type<?> type() {
      return KBlockTemplates.SIMPLE.getOrCreate();
   }

   @Override
   public void resolve(ResourceLocation key, OneTimeLoader.Context context) {
      if (this.clazz.isEmpty()) {
         this.constructor = BlockCodecs.SIMPLE_BLOCK_FACTORY;
      } else {
         try {
            Class<?> clazz = Class.forName(this.clazz);
            this.constructor = $ -> {
               try {
                  return (Block)clazz.getConstructor(Properties.class).newInstance($);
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
   public Block createBlock(ResourceLocation id, Properties settings, JsonObject input) {
      return this.constructor.apply(settings);
   }

   public String clazz() {
      return this.clazz;
   }

   @Override
   public String toString() {
      return "SimpleBlockTemplate[properties=" + this.properties + ", clazz=" + this.clazz + ", constructor=" + this.constructor + "]";
   }
}
