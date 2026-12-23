package net.geforcemods.securitycraft.blocks;

import net.geforcemods.securitycraft.misc.CustomDamageSources;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.FlowingFluid;

public class FakeWaterBlock extends LiquidBlock {
   public FakeWaterBlock(Properties properties, FlowingFluid fluid) {
      super(fluid, properties);
   }

   public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
      if (!level.isClientSide
         && !(entity instanceof ItemEntity)
         && !(entity instanceof Boat)
         && !(entity instanceof Player player && (player.isCreative() || player.getVehicle() instanceof Boat))) {
         entity.hurt(CustomDamageSources.fakeWater(level.registryAccess()), 4.0F);
      }
   }

   public BlockState getAppearance(BlockState state, BlockAndTintGetter level, BlockPos pos, Direction side, BlockState queryState, BlockPos queryPos) {
      return (BlockState)Blocks.WATER.defaultBlockState().setValue(LEVEL, (Integer)state.getValue(LEVEL));
   }
}
