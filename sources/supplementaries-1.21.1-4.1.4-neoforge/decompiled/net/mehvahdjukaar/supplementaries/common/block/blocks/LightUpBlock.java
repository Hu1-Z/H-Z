package net.mehvahdjukaar.supplementaries.common.block.blocks;

import net.mehvahdjukaar.moonlight.api.block.ILightable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public abstract class LightUpBlock extends Block implements ILightable {
   public static final BooleanProperty LIT = BlockStateProperties.LIT;

   protected LightUpBlock(Properties properties) {
      super(properties);
   }

   public boolean isLitUp(BlockState state, BlockGetter level, BlockPos pos) {
      return (Boolean)state.getValue(LIT);
   }

   public void setLitUp(BlockState state, LevelAccessor world, BlockPos pos, @Nullable Entity entity, boolean lit) {
      world.setBlock(pos, (BlockState)state.setValue(LIT, lit), 3);
   }

   protected ItemInteractionResult useItemOn(
      ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult
   ) {
      return this.lightableInteractWithPlayerItem(state, level, pos, player, hand, stack);
   }

   public void onProjectileHit(Level level, BlockState state, BlockHitResult pHit, Projectile projectile) {
      BlockPos pos = pHit.getBlockPos();
      this.lightableInteractWithEntity(level, state, projectile, pos);
   }

   public void entityInside(BlockState state, Level worldIn, BlockPos pos, Entity entityIn) {
      if (entityIn instanceof Projectile projectile) {
         this.lightableInteractWithEntity(worldIn, state, projectile, pos);
      }
   }

   public BlockState getStateForPlacement(BlockPlaceContext context) {
      boolean flag = context.getLevel().getFluidState(context.getClickedPos()).getType() == Fluids.WATER;
      BlockState state = this.defaultBlockState();
      return (BlockState)state.setValue(LIT, !flag);
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{LIT});
   }
}
