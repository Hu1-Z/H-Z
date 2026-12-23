package snownee.snow.compat.diagonalfences;

import com.google.common.collect.BiMap;
import fuzs.diagonalblocks.api.v2.DiagonalBlockType;
import fuzs.diagonalblocks.api.v2.impl.DiagonalBlockTypeImpl;
import fuzs.diagonalblocks.api.v2.impl.DiagonalFenceBlock;
import fuzs.diagonalfences.DiagonalFences;
import java.util.function.UnaryOperator;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import snownee.kiwi.AbstractModule;
import snownee.kiwi.KiwiModule;
import snownee.kiwi.loader.event.PostInitEvent;
import snownee.kiwi.util.NotNullByDefault;
import snownee.snow.CoreModule;
import snownee.snow.SnowRealMagic;
import snownee.snow.block.SnowFenceBlock;
import snownee.snow.block.SnowVariant;
import snownee.snow.convert.CoveredBlockConverter;

@KiwiModule(value = "diagonalfences", dependencies = "diagonalfences")
@NotNullByDefault
public class DiagonalFencesCompat extends AbstractModule {
   public static final String ID = "diagonalfences";
   public static final DiagonalBlockType TYPE = new DiagonalBlockTypeImpl(
      "snowfences",
      SnowFenceBlock.class,
      SnowDiagonalFenceBlock::new,
      CrossCollisionBlock.NORTH,
      CrossCollisionBlock.EAST,
      CrossCollisionBlock.WEST,
      CrossCollisionBlock.SOUTH,
      CrossCollisionBlock.WATERLOGGED,
      SnowVariant.OPTIONAL_LAYERS
   ) {
      public ResourceLocation id(String path) {
         return DiagonalFences.id(path);
      }
   };

   public static void init() {
      DiagonalBlockType.register(TYPE);
   }

   public static BiMap<Block, Block> getBlockConversions() {
      return TYPE.getBlockConversions();
   }

   protected void postInit(PostInitEvent event) {
      event.enqueueWork(
         () -> CoreModule.CONVERTERS
            .converters
            .putBefore(
               SnowRealMagic.id("fence"),
               ResourceLocation.fromNamespaceAndPath("diagonalfences", "fence"),
               new CoveredBlockConverter(DiagonalFenceBlock.class, Blocks.AIR.defaultBlockState()) {
                  @Override
                  public boolean accept(BlockState blockState) {
                     return DiagonalFencesCompat.TYPE.getBlockConversions().containsKey(this.normalFenceOf(blockState)) && super.accept(blockState);
                  }

                  @Override
                  public BlockState result(BlockState blockState) {
                     Block block = this.normalFenceOf(blockState);
                     return ((Block)DiagonalFencesCompat.TYPE.getBlockConversions().getOrDefault(block, block)).defaultBlockState();
                  }

                  private Block normalFenceOf(BlockState blockState) {
                     return blockState.getSoundType() != SoundType.WOOD && !blockState.is(BlockTags.WOODEN_FENCES)
                        ? (Block)CoreModule.FENCE2.get()
                        : (Block)CoreModule.FENCE.get();
                  }
               }
            )
      );
   }
}
