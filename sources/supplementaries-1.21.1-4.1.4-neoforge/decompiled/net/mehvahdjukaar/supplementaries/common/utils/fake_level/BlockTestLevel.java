package net.mehvahdjukaar.supplementaries.common.utils.fake_level;

import net.mehvahdjukaar.moonlight.api.misc.fake_level.FakeLevelManager;
import net.mehvahdjukaar.moonlight.api.misc.fake_level.FakeServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

public class BlockTestLevel extends FakeServerLevel {
   public BlockState blockState;

   public BlockTestLevel(String name, ServerLevel original) {
      super(name, original);
   }

   public static BlockTestLevel get(ServerLevel level) {
      return (BlockTestLevel)FakeLevelManager.getServer("faucet_test_level", level, BlockTestLevel::new);
   }

   public boolean setBlock(BlockPos pos, BlockState state, int flags, int recursionLeft) {
      this.blockState = state;
      return true;
   }

   public void setup() {
      this.blockState = null;
   }
}
