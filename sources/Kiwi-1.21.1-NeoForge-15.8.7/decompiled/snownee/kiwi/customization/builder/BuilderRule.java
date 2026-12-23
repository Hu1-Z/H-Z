package snownee.kiwi.customization.builder;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import snownee.kiwi.customization.CustomizationRegistries;

public interface BuilderRule {
   Codec<BuilderRule> CODEC = Codec.lazyInitialized(
      () -> CustomizationRegistries.BUILDER_RULE.byNameCodec().dispatch(BuilderRule::type, BuilderRule.Type::codec)
   );

   BuilderRule.Type<?> type();

   Stream<Block> relatedBlocks();

   boolean matches(Player var1, ItemStack var2, BlockState var3);

   void apply(UseOnContext var1, List<BlockPos> var2);

   List<BlockPos> searchPositions(BlockState var1, UseOnContext var2);

   default void playPlaceSound(Player player, BlockState blockState) {
      SoundType soundType = blockState.getSoundType();
      player.level()
         .playSound(
            null, player.blockPosition(), soundType.getPlaceSound(), SoundSource.BLOCKS, (soundType.getVolume() + 1.0F) / 2.0F, soundType.getPitch() * 0.8F
         );
   }

   record Type<T extends BuilderRule>(MapCodec<T> codec) {
   }
}
