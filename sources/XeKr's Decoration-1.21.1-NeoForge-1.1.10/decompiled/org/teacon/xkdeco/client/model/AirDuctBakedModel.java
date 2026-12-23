package org.teacon.xkdeco.client.model;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.google.common.collect.ImmutableList.Builder;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;
import org.apache.commons.lang3.tuple.Pair;
import org.jetbrains.annotations.Nullable;
import org.teacon.xkdeco.block.XKDStateProperties;
import snownee.kiwi.util.NotNullByDefault;

@NotNullByDefault
public class AirDuctBakedModel implements BakedModel {
   private final Cache<Pair<BlockState, Direction>, List<BakedQuad>> cache = CacheBuilder.newBuilder().expireAfterAccess(5L, TimeUnit.MINUTES).build();
   private final List<BakedModel> straight;
   private final List<BakedModel> corner;
   private final List<BakedModel> cover;
   private final BakedModel frame;

   public AirDuctBakedModel(List<BakedModel> straight, List<BakedModel> corner, List<BakedModel> cover, BakedModel frame) {
      this.straight = straight;
      this.corner = corner;
      this.cover = cover;
      this.frame = frame;
   }

   public List<BakedQuad> getQuads(@Nullable BlockState blockState, @Nullable Direction direction, RandomSource randomSource) {
      if (blockState == null) {
         return this.straight.getFirst().getQuads(null, direction, randomSource);
      }

      try {
         return (List<BakedQuad>)this.cache.get(Pair.of((BlockState)blockState.setValue(BlockStateProperties.WATERLOGGED, false), direction), () -> {
            List<Direction> trueDirections = Lists.newArrayListWithExpectedSize(6);

            for (int i = 0; i < 6; i++) {
               if ((Boolean)blockState.getValue((Property)XKDStateProperties.DIRECTION_PROPERTIES.get(i))) {
                  trueDirections.add(Direction.from3DDataValue(i));
               }
            }

            if (trueDirections.size() == 2) {
               Direction direction1 = trueDirections.get(0);
               Direction direction2 = trueDirections.get(1);
               if (direction1.getOpposite() == direction2) {
                  return this.straight.get(direction1.getAxis().ordinal()).getQuads(blockState, direction, randomSource);
               }

               int index;
               if (direction1 == Direction.DOWN) {
                  index = 4 + direction2.getCounterClockWise().get2DDataValue();
               } else if (direction1 == Direction.UP) {
                  index = 8 + direction2.getCounterClockWise().get2DDataValue();
               } else if (direction1 == Direction.SOUTH && direction2 == Direction.EAST) {
                  index = 2;
               } else if (direction1.get2DDataValue() < direction2.get2DDataValue()) {
                  index = direction1.getCounterClockWise().get2DDataValue();
               } else {
                  index = direction2.getCounterClockWise().get2DDataValue();
               }

               return this.corner.get(index).getQuads(blockState, direction, randomSource);
            } else {
               Builder<BakedQuad> quads = ImmutableList.builder();
               quads.addAll(this.frame.getQuads(blockState, direction, randomSource));

               for (int i = 0; i < 6; i++) {
                  if (!(Boolean)blockState.getValue((Property)XKDStateProperties.DIRECTION_PROPERTIES.get(i))) {
                     quads.addAll(this.cover.get(i).getQuads(blockState, direction, randomSource));
                  }
               }

               return quads.build();
            }
         });
      } catch (ExecutionException e) {
         throw new RuntimeException(e);
      }
   }

   public boolean useAmbientOcclusion() {
      return this.straight.getFirst().useAmbientOcclusion();
   }

   public boolean isGui3d() {
      return false;
   }

   public boolean usesBlockLight() {
      return this.straight.getFirst().usesBlockLight();
   }

   public boolean isCustomRenderer() {
      return false;
   }

   public TextureAtlasSprite getParticleIcon() {
      return this.straight.getFirst().getParticleIcon();
   }

   public ItemOverrides getOverrides() {
      return ItemOverrides.EMPTY;
   }
}
