package snownee.kiwi.customization.shape;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Objects;
import java.util.function.UnaryOperator;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public record MergeConfiguredShape(ConfiguringShape configuring, ResourceLocation additional) implements ConfiguringShape {
   public static Codec<MergeConfiguredShape> codec(UnbakedShapeCodec parentCodec) {
      return RecordCodecBuilder.create(
         i -> i.group(
               parentCodec.fieldOf("configuring").forGetter(MergeConfiguredShape::configuring),
               ResourceLocation.CODEC.fieldOf("additional").forGetter(MergeConfiguredShape::additional)
            )
            .apply(i, (configuring, additional) -> new MergeConfiguredShape((ConfiguringShape)configuring, additional))
      );
   }

   @Override
   public void configure(Block block, BlockShapeType type, ShapeStorage storage) {
      this.configuring.configure(block, type, storage);
      VoxelShape shape = ShapeGenerator.Unit.unboxOrThrow(Objects.requireNonNull(storage.get(this.additional)));
      this.replaceAll(block, type, original -> Shapes.or(original, shape));
   }

   @Override
   public void replaceAll(Block block, BlockShapeType type, UnaryOperator<VoxelShape> operator) {
      this.configuring.replaceAll(block, type, operator);
   }
}
