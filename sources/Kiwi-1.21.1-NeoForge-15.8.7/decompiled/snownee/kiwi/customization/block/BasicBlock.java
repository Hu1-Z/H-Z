package snownee.kiwi.customization.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class BasicBlock extends Block implements CheckedWaterloggedBlock, KBlockUtils {
   public static final MapCodec<Block> CODEC = simpleCodec(BasicBlock::new);

   public BasicBlock(Properties properties) {
      super(properties);
   }

   protected MapCodec<? extends Block> codec() {
      return CODEC;
   }
}
