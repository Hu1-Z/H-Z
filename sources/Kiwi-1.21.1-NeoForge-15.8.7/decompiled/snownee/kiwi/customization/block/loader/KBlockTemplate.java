package snownee.kiwi.customization.block.loader;

import com.google.gson.JsonObject;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import snownee.kiwi.customization.CustomizationRegistries;
import snownee.kiwi.customization.block.BlockFundamentals;
import snownee.kiwi.util.resource.OneTimeLoader;

public abstract class KBlockTemplate {
   protected final Optional<BlockDefinitionProperties> properties;

   public static Codec<KBlockTemplate> codec(BlockFundamentals.CodecCreationContext context) {
      return CustomizationRegistries.BLOCK_TEMPLATE.byNameCodec().dispatch("type", KBlockTemplate::type, type -> (MapCodec)type.codec().apply(context));
   }

   protected KBlockTemplate(Optional<BlockDefinitionProperties> properties) {
      this.properties = properties;
   }

   public abstract KBlockTemplate.Type<?> type();

   public abstract void resolve(ResourceLocation var1, OneTimeLoader.Context var2);

   abstract Block createBlock(ResourceLocation var1, Properties var2, JsonObject var3);

   public final Optional<BlockDefinitionProperties> properties() {
      return this.properties;
   }

   public record Type<T extends KBlockTemplate>(Function<BlockFundamentals.CodecCreationContext, MapCodec<T>> codec) {
   }
}
