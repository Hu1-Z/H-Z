package snownee.kiwi.customization.item;

import com.google.common.base.Preconditions;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import snownee.kiwi.customization.item.loader.ItemCodecs;

public class MultipleBlockItem extends BlockItem {
   public static final MapCodec<MultipleBlockItem> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(Codec.compoundList(Codec.STRING, BuiltInRegistries.BLOCK.byNameCodec()).fieldOf("blocks").forGetter($ -> {
         throw new UnsupportedOperationException();
      }), ItemCodecs.propertiesCodec()).apply(instance, MultipleBlockItem::new)
   );
   private final List<Pair<String, Block>> blocks;

   public MultipleBlockItem(List<Pair<String, Block>> blocks, Properties properties) {
      super((Block)blocks.get(0).getSecond(), properties);
      this.blocks = blocks;
      Preconditions.checkArgument(blocks.size() > 1, "MultipleBlockItem must have more than one block");
      Preconditions.checkArgument(blocks.stream().<Block>map(Pair::getSecond).allMatch(block -> block != Blocks.AIR), "MultipleBlockItem cannot have AIR block");
   }

   public void registerBlocks(Map<Block, Item> pBlockToItemMap, Item pItem) {
      this.blocks.stream().<Block>map(Pair::getSecond).forEach(block -> pBlockToItemMap.put(block, pItem));
   }

   public void removeFromBlockToItemMap(Map<Block, Item> blockToItemMap, Item itemIn) {
      this.blocks.stream().<Object>map(Pair::getSecond).forEach(blockToItemMap::remove);
   }

   public Block getBlock(String name) {
      for (Pair<String, Block> pair : this.blocks) {
         if (((String)pair.getFirst()).equals(name)) {
            return (Block)pair.getSecond();
         }
      }

      return Blocks.AIR;
   }
}
