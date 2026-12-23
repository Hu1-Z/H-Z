package frontline.combat.fcp.block;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class HescoBlock extends FallingBlock {
   public static final MapCodec<HescoBlock> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(Codec.INT.fieldOf("dust_color").forGetter(block -> block.dustColor), propertiesCodec()).apply(instance, HescoBlock::new)
   );
   private final int dustColor;

   public HescoBlock(int dustColor, Properties properties) {
      super(properties);
      this.dustColor = dustColor;
   }

   protected MapCodec<? extends FallingBlock> codec() {
      return CODEC;
   }

   public int getDustColor(BlockState state, BlockGetter level, BlockPos pos) {
      return this.dustColor;
   }
}
