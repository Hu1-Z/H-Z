package snownee.kiwi.customization.block.loader;

import com.google.gson.JsonObject;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.DataResult.Error;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import snownee.kiwi.customization.block.BlockFundamentals;
import snownee.kiwi.util.resource.OneTimeLoader;

public final class BuiltInBlockTemplate extends KBlockTemplate {
   public static final ThreadLocal<Properties> PROPERTIES_INJECTOR = new ThreadLocal<>();
   private final Optional<ResourceLocation> key;
   private MapCodec<Block> codec;

   public BuiltInBlockTemplate(Optional<BlockDefinitionProperties> properties, Optional<ResourceLocation> key) {
      super(properties);
      this.key = key;
   }

   public static MapCodec<BuiltInBlockTemplate> directCodec(BlockFundamentals.CodecCreationContext context) {
      return RecordCodecBuilder.mapCodec(
         instance -> instance.group(
               BlockDefinitionProperties.mapCodecField(context).forGetter(KBlockTemplate::properties),
               ResourceLocation.CODEC.optionalFieldOf("codec").forGetter(BuiltInBlockTemplate::key)
            )
            .apply(instance, BuiltInBlockTemplate::new)
      );
   }

   @Override
   public KBlockTemplate.Type<?> type() {
      return KBlockTemplates.BUILT_IN.getOrCreate();
   }

   @Override
   public void resolve(ResourceLocation key, OneTimeLoader.Context context) {
      this.codec = BlockCodecs.get(this.key.orElse(key));
   }

   @Override
   public Block createBlock(ResourceLocation id, Properties properties, JsonObject json) {
      if (!json.has("properties")) {
         json.add("properties", new JsonObject());
      }

      PROPERTIES_INJECTOR.set(properties);
      DataResult<Block> result = this.codec.decode(JsonOps.INSTANCE, (MapLike)JsonOps.INSTANCE.getMap(json).result().orElseThrow());
      if (result.error().isPresent()) {
         throw new IllegalStateException(((Error)result.error().get()).message());
      } else {
         return (Block)result.result().orElseThrow();
      }
   }

   public Optional<ResourceLocation> key() {
      return this.key;
   }

   @Override
   public String toString() {
      return "BuiltInBlockTemplate[properties=" + this.properties + ", key=" + this.key + ", codec=" + this.codec + "]";
   }
}
