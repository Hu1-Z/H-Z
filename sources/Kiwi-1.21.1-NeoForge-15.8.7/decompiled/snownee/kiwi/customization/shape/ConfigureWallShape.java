package snownee.kiwi.customization.shape;

import com.google.common.collect.Maps;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.UnaryOperator;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

public record ConfigureWallShape(float width, float depth, float wallPostHeight, float wallMinY, float wallLowHeight, float wallTallHeight)
   implements ConfiguringShape {
   public static Codec<ConfigureWallShape> codec() {
      return RecordCodecBuilder.create(
         instance -> instance.group(
               Codec.FLOAT.fieldOf("post_width").forGetter(ConfigureWallShape::width),
               Codec.FLOAT.fieldOf("side_width").forGetter(ConfigureWallShape::depth),
               Codec.FLOAT.fieldOf("post_max_y").forGetter(ConfigureWallShape::wallPostHeight),
               Codec.FLOAT.fieldOf("side_min_y").forGetter(ConfigureWallShape::wallMinY),
               Codec.FLOAT.fieldOf("low_side_max_y").forGetter(ConfigureWallShape::wallLowHeight),
               Codec.FLOAT.fieldOf("tall_side_max_y").forGetter(ConfigureWallShape::wallTallHeight)
            )
            .apply(instance, ConfigureWallShape::new)
      );
   }

   @Override
   public void configure(Block block, BlockShapeType type, ShapeStorage storage) {
      if (block instanceof WallBlock wallBlock) {
         Map shapes = wallBlock.makeShapes(this.width / 2.0F, this.depth / 2.0F, this.wallPostHeight, this.wallMinY, this.wallLowHeight, this.wallTallHeight);
         switch (type) {
            case MAIN:
               wallBlock.shapeByIndex = shapes;
               break;
            case COLLISION:
               wallBlock.collisionShapeByIndex = shapes;
               break;
            case INTERACTION:
               throw new UnsupportedOperationException();
         }
      } else {
         throw new IllegalArgumentException("Block %s is not a WallBlock".formatted(block));
      }
   }

   @Override
   public void replaceAll(Block block, BlockShapeType type, UnaryOperator<VoxelShape> operator) {
      if (!(block instanceof WallBlock wallBlock)) {
         throw new IllegalArgumentException("Block %s is not a WallBlock".formatted(block));
      } else {
         if (type == BlockShapeType.INTERACTION) {
            throw new UnsupportedOperationException("Interaction shapes cannot be replaced for WallBlock");
         }

         Map<BlockState, VoxelShape> shapes = switch (type) {
            case MAIN -> wallBlock.shapeByIndex;
            case COLLISION -> wallBlock.collisionShapeByIndex;
            default -> throw new IllegalStateException();
         };
         Map<BlockState, VoxelShape> newShapes = Maps.newIdentityHashMap();

         for (Entry<BlockState, VoxelShape> entry : shapes.entrySet()) {
            newShapes.put(entry.getKey(), operator.apply(entry.getValue()));
         }

         switch (type) {
            case MAIN:
               wallBlock.shapeByIndex = newShapes;
               break;
            case COLLISION:
               wallBlock.collisionShapeByIndex = newShapes;
               break;
            default:
               throw new IllegalStateException();
         }
      }
   }
}
