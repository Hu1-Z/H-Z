package com.railwayteam.railways.content.smokestack.block;

import com.railwayteam.railways.content.buffer.BlockStateBlockItemGroup;
import com.railwayteam.railways.content.smokestack.RotationType;
import com.railwayteam.railways.content.smokestack.SmokeEmissionParams;
import com.railwayteam.railways.content.smokestack.SmokestackStyle;
import com.railwayteam.railways.util.ShapeWrapper;
import java.util.function.Supplier;
import javax.annotation.ParametersAreNonnullByDefault;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.HitResult;

@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public class StyledSmokeStackBlock extends SmokeStackBlock {
   private final Supplier<BlockStateBlockItemGroup<SmokestackStyle.Context, SmokestackStyle>> cycleGroup;

   public StyledSmokeStackBlock(
      Properties properties,
      RotationType rotationType,
      SmokeEmissionParams emissionParams,
      ShapeWrapper shape,
      boolean createsStationarySmoke,
      Supplier<BlockStateBlockItemGroup<SmokestackStyle.Context, SmokestackStyle>> cycleGroup
   ) {
      super(properties, rotationType, emissionParams, shape, createsStationarySmoke);
      this.cycleGroup = cycleGroup;
   }

   public ItemStack getCloneItemStack(BlockState state, HitResult target, LevelReader level, BlockPos pos, Player player) {
      return this.cycleGroup.get().get((SmokestackStyle)state.getValue(STYLE)).asStack();
   }
}
